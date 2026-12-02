package footballmarket.features.images.application.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import footballmarket.features.catalog.domain.enums.ExternalProvider;
import footballmarket.features.catalog.domain.models.league.League;
import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.catalog.domain.models.player.PlayerExternalReference;
import footballmarket.features.catalog.domain.models.team.Team;
import footballmarket.features.catalog.infraestructure.PlayerExternalReferenceRepository;
import footballmarket.features.catalog.infraestructure.PlayerRepository;
import footballmarket.features.catalog.infraestructure.TeamRepository;
import footballmarket.features.images.domain.enums.PlayerImageResolutionStatus;
import footballmarket.features.images.domain.models.PlayerImageResolution;
import footballmarket.features.images.domain.models.PlayerImageSyncRun;
import footballmarket.features.images.domain.models.PlayerImageSyncRunItem;
import footballmarket.features.images.infraestructure.PlayerImageResolutionRepository;
import footballmarket.features.images.infraestructure.PlayerImageSyncRunItemRepository;
import footballmarket.features.images.infraestructure.PlayerImageSyncRunRepository;
import footballmarket.integrations.thesportsdb.TheSportsDbIntegration;
import footballmarket.integrations.thesportsdb.TheSportsDbIntegration.PlayerData;
import footballmarket.integrations.thesportsdb.TheSportsDbIntegration.TeamData;
import footballmarket.integrations.thesportsdb.TheSportsDbIntegration.TeamSearch;
import footballmarket.integrations.thesportsdb.exceptions.TheSportsDbRateLimitException;
import footballmarket.integrations.thesportsdb.exceptions.TheSportsDbUnavailableException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

@Tag("unit")
@DisplayName("Sincronización de imágenes de planteles (PlayerImageRosterSyncService)")
class PlayerImageRosterSyncServiceTest {

  private TeamRepository teams;
  private PlayerRepository players;
  private PlayerExternalReferenceRepository references;
  private PlayerImageResolutionRepository resolutions;
  private PlayerImageSyncRunRepository runs;
  private PlayerImageSyncRunItemRepository items;
  private TheSportsDbIntegration integration;
  private PlatformTransactionManager transactionManager;

  private PlayerImageRosterSyncService service;

  private League league;
  private Team team;
  private Player player;
  private PlayerImageSyncRun run;

  @BeforeEach
  void setUp() {
    teams = mock(TeamRepository.class);
    players = mock(PlayerRepository.class);
    references = mock(PlayerExternalReferenceRepository.class);
    resolutions = mock(PlayerImageResolutionRepository.class);
    runs = mock(PlayerImageSyncRunRepository.class);
    items = mock(PlayerImageSyncRunItemRepository.class);
    integration = mock(TheSportsDbIntegration.class);
    transactionManager = mock(PlatformTransactionManager.class);

    TransactionStatus status = mock(TransactionStatus.class);
    when(transactionManager.getTransaction(any())).thenReturn(status);

    league = new League("La Liga");
    team = new Team("Real Madrid CF", league, true);
    org.springframework.test.util.ReflectionTestUtils.setField(team, "id", 1L);

    player = new Player("Luka Modrić", team, "Midfielder");
    player.updateOptionalDetails(LocalDate.of(1985, 9, 9), "Croatia");
    org.springframework.test.util.ReflectionTestUtils.setField(player, "id", 100L);

    run = new PlayerImageSyncRun(false, Instant.now());
    org.springframework.test.util.ReflectionTestUtils.setField(run, "id", 10L);

    when(teams.findWithReferencesById(1L)).thenReturn(Optional.of(team));
    when(runs.findById(10L)).thenReturn(Optional.of(run));
    when(players.findByTeamIdAndActiveTrueOrderByIdAsc(1L)).thenReturn(List.of(player));

    when(resolutions.save(any(PlayerImageResolution.class))).thenAnswer(inv -> inv.getArgument(0));
    when(items.save(any(PlayerImageSyncRunItem.class))).thenAnswer(inv -> inv.getArgument(0));

    service =
        new PlayerImageRosterSyncService(
            teams, players, references, resolutions, runs, items, integration, transactionManager);
  }

  @Nested
  @DisplayName("Validación y resolución del equipo")
  class TeamResolutionTests {

    @Test
    @DisplayName("Retorna 0 si el equipo no existe")
    void returnsZeroWhenTeamNotFound() {
      when(teams.findWithReferencesById(99L)).thenReturn(Optional.empty());

      int result = service.syncTeamRoster(10L, 99L, false);

      assertThat(result).isZero();
      verifyNoInteractions(integration);
    }

    @Test
    @DisplayName("Retorna 0 si el equipo existe pero no está vigente")
    void returnsZeroWhenTeamNotCurrent() {
      Team inactiveTeam = new Team("Deportivo La Coruña", league, false);
      when(teams.findWithReferencesById(2L)).thenReturn(Optional.of(inactiveTeam));

      int result = service.syncTeamRoster(10L, 2L, false);

      assertThat(result).isZero();
      verifyNoInteractions(integration);
    }

    @Test
    @DisplayName("Reutiliza el ID externo existente de TheSportsDB")
    void reusesExistingExternalId() {
      team.addExternalReference(ExternalProvider.THE_SPORTS_DB, "133604");

      PlayerData playerData =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://cutout.png",
              "http://thumb.png");
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(playerData));

      int updated = service.syncTeamRoster(10L, 1L, false);

      assertThat(updated).isEqualTo(1);
      verify(integration, never()).searchTeams(anyString());
      verify(integration).lookupPlayersByTeam("133604");
    }

    @Test
    @DisplayName("Busca y asocia el ID externo por nombre limpio y deporte Soccer")
    void discoversAndPersistsExternalId() {
      TeamData soccerTeam = new TeamData("133604", "Real Madrid", "Soccer");
      TeamSearch search = new TeamSearch(List.of(soccerTeam), true);

      when(integration.searchTeams("Real Madrid")).thenReturn(search);
      PlayerData playerData =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://cutout.png",
              "http://thumb.png");
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(playerData));

      int updated = service.syncTeamRoster(10L, 1L, false);

      assertThat(updated).isEqualTo(1);
      verify(integration).searchTeams("Real Madrid");
      verify(teams).saveAndFlush(team);
      assertThat(team.getExternalReferences())
          .anyMatch(
              r ->
                  r.getProvider() == ExternalProvider.THE_SPORTS_DB
                      && "133604".equals(r.getExternalId()));
    }

    @Test
    @DisplayName(
        "Prueba el fallback con nombre completo si la búsqueda limpia no arroja candidatos")
    void fallsBackToFullNameSearch() {
      when(integration.searchTeams("Real Madrid"))
          .thenReturn(new TeamSearch(Collections.emptyList(), true));
      TeamData teamData = new TeamData("133604", "Real Madrid CF", "Soccer");
      when(integration.searchTeams("Real Madrid CF"))
          .thenReturn(new TeamSearch(List.of(teamData), true));

      PlayerData playerData =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid CF",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://cutout.png",
              null);
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(playerData));

      int updated = service.syncTeamRoster(10L, 1L, false);

      assertThat(updated).isEqualTo(1);
      verify(integration).searchTeams("Real Madrid");
      verify(integration).searchTeams("Real Madrid CF");
    }

    @Test
    @DisplayName("Retorna 0 si ninguna búsqueda de equipo arroja candidatos")
    void returnsZeroWhenSearchYieldsNoCandidates() {
      when(integration.searchTeams(anyString())).thenReturn(null);

      int updated = service.syncTeamRoster(10L, 1L, false);

      assertThat(updated).isZero();
      verify(integration, never()).lookupPlayersByTeam(anyString());
    }

    @Test
    @DisplayName("Captura excepciones en la búsqueda del equipo y retorna 0")
    void handlesExceptionDuringTeamSearch() {
      when(integration.searchTeams(anyString())).thenThrow(new RuntimeException("API error"));

      int updated = service.syncTeamRoster(10L, 1L, false);

      assertThat(updated).isZero();
    }
  }

  @Nested
  @DisplayName("Manejo de errores del proveedor TheSportsDB")
  class ProviderErrorHandlingTests {

    @BeforeEach
    void setUpTeamId() {
      team.addExternalReference(ExternalProvider.THE_SPORTS_DB, "133604");
    }

    @Test
    @DisplayName("Captura TheSportsDbRateLimitException y retorna 0")
    void handlesRateLimit() {
      when(integration.lookupPlayersByTeam("133604"))
          .thenThrow(new TheSportsDbRateLimitException(Instant.now().plusSeconds(60)));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
    }

    @Test
    @DisplayName("Captura TheSportsDbUnavailableException y retorna 0")
    void handlesServiceUnavailable() {
      when(integration.lookupPlayersByTeam("133604"))
          .thenThrow(new TheSportsDbUnavailableException());

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
    }

    @Test
    @DisplayName("Captura RuntimeException genérica en el lookup y retorna 0")
    void handlesGenericRuntimeException() {
      when(integration.lookupPlayersByTeam("133604"))
          .thenThrow(new RuntimeException("Unexpected error"));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
    }

    @Test
    @DisplayName("Retorna 0 si el plantel devuelto es nulo o vacío")
    void handlesNullOrEmptyRoster() {
      when(integration.lookupPlayersByTeam("133604")).thenReturn(null);
      assertThat(service.syncTeamRoster(10L, 1L, false)).isZero();

      when(integration.lookupPlayersByTeam("133604")).thenReturn(Collections.emptyList());
      assertThat(service.syncTeamRoster(10L, 1L, false)).isZero();
    }
  }

  @Nested
  @DisplayName("Aplicación del plantel a jugadores (applyRosterToPlayers)")
  class ApplyRosterTests {

    @BeforeEach
    void setUpTeamId() {
      team.addExternalReference(ExternalProvider.THE_SPORTS_DB, "133604");
    }

    @Test
    @DisplayName("Omite jugador si ya tiene imagen y force=false")
    void skipsPlayerWithImageWhenNotForced() {
      player.applyImages("http://existing.png", null);

      PlayerData playerData =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://new.png",
              null);
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(playerData));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
      assertThat(player.getImageUrl()).isEqualTo("http://existing.png");
    }

    @Test
    @DisplayName("Sobreescribe imagen existente si force=true")
    void updatesPlayerWithImageWhenForced() {
      player.applyImages("http://old.png", null);

      PlayerData playerData =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://new.png",
              null);
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(playerData));

      int result = service.syncTeamRoster(10L, 1L, true);

      assertThat(result).isEqualTo(1);
      assertThat(player.getImageUrl()).isEqualTo("http://new.png");
    }

    @Test
    @DisplayName("Omite candidato si no hay coincidencia de identidad con el jugador")
    void skipsWhenNoCandidateMatches() {
      PlayerData differentPlayer =
          new PlayerData(
              "102",
              "Kylian Mbappe",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1998, 12, 20),
              "France",
              "http://mbappe.png",
              null);
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(differentPlayer));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
      assertThat(player.getImageUrl()).isNull();
    }

    @Test
    @DisplayName("Omite candidato si hay ambigüedad (más de una coincidencia)")
    void skipsWhenMultipleMatchesAmbiguous() {
      PlayerData candidate1 =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://img1.png",
              null);
      PlayerData candidate2 =
          new PlayerData(
              "102",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://img2.png",
              null);
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(candidate1, candidate2));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
    }

    @Test
    @DisplayName("Omite si el candidato no tiene cutout ni thumbnail y el jugador no tenía imagen")
    void skipsWhenCandidateHasNoImages() {
      PlayerData candidateWithoutImages =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              null,
              null);
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(candidateWithoutImages));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
    }

    @Test
    @DisplayName("Omite si el externalId del candidato ya pertenece a otro jugador (conflicto)")
    void skipsWhenExternalIdOwnedByAnotherPlayer() {
      Player otherPlayer = mock(Player.class);
      when(otherPlayer.getId()).thenReturn(999L);
      PlayerExternalReference conflictRef = mock(PlayerExternalReference.class);
      when(conflictRef.getPlayer()).thenReturn(otherPlayer);
      when(references.findByProviderAndExternalId(ExternalProvider.THE_SPORTS_DB, "101"))
          .thenReturn(Optional.of(conflictRef));

      PlayerData candidate =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://cutout.png",
              null);
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(candidate));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isZero();
    }

    @Test
    @DisplayName("Reutiliza resolución existente y actualiza item existente en el run")
    void reusesExistingResolutionAndRunItem() {
      run.evaluate();
      PlayerImageResolution existingRes = new PlayerImageResolution(player);
      when(resolutions.findById(player.getId())).thenReturn(Optional.of(existingRes));

      PlayerImageSyncRunItem existingItem = mock(PlayerImageSyncRunItem.class);
      when(items.findByRunIdAndPlayerId(10L, player.getId())).thenReturn(Optional.of(existingItem));

      PlayerData candidate =
          new PlayerData(
              "101",
              "Luka Modric",
              null,
              "Real Madrid",
              "Soccer",
              LocalDate.of(1985, 9, 9),
              "Croatia",
              "http://cutout.png",
              "http://thumb.png");
      when(integration.lookupPlayersByTeam("133604")).thenReturn(List.of(candidate));

      int result = service.syncTeamRoster(10L, 1L, false);

      assertThat(result).isEqualTo(1);
      assertThat(existingRes.getStatus()).isEqualTo(PlayerImageResolutionStatus.FOUND);
      verify(existingItem)
          .finish(
              any(), any(), isNull(), eq(true), eq(true), eq(false), eq(false), anyString(), any());
      verify(runs).saveAndFlush(run);
    }
  }
}
