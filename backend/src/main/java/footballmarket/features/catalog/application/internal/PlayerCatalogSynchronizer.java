package footballmarket.features.catalog.application.internal;

import footballmarket.common.config.QueryCacheConfiguration;
import footballmarket.common.config.QueryCacheInvalidationEvent;
import footballmarket.features.catalog.application.exceptions.IncompletePhotoException;
import footballmarket.features.catalog.application.exceptions.PlayerSynchronizationPersistenceException;
import footballmarket.features.catalog.domain.models.league.League;
import footballmarket.features.catalog.domain.models.team.Team;
import footballmarket.features.catalog.domain.records.PlayerSnapshot;
import footballmarket.features.catalog.domain.records.PlayerSynchronizationResult;
import footballmarket.features.identity.domain.enums.ReviewSubjectType;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.postgresql.util.PSQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Coordinador de sincronización y persistencia atómica del catálogo de jugadores.
 *
 * <p>Aplica una foto completa al catálogo en un único commit coordinando la resolución de ligas,
 * equipos y jugadores. Mantiene la frontera transaccional por intento y resuelve conflictos de
 * unicidad excluyendo progresivamente candidatos de identidad externa en conflicto.
 */
@Component
public class PlayerCatalogSynchronizer {

  private static final Logger LOG = LoggerFactory.getLogger(PlayerCatalogSynchronizer.class);

  private final LeagueResolution leagues;
  private final TeamResolution teams;
  private final PlayerResolution playerResolution;
  private final TransactionTemplate transaction;
  private final ApplicationEventPublisher events;

  public PlayerCatalogSynchronizer(
      LeagueResolution leagues,
      TeamResolution teams,
      PlayerResolution playerResolution,
      PlatformTransactionManager manager,
      ApplicationEventPublisher events) {
    this.leagues = leagues;
    this.teams = teams;
    this.playerResolution = playerResolution;
    this.events = events;
    this.transaction = new TransactionTemplate(manager);
    this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    this.transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
  }

  /**
   * Ejecuta la sincronización transaccional de una foto completa con política de reintentos por
   * conflicto de identidad externa.
   *
   * @param snapshot foto validada de catálogo
   * @return resultado consolidado de la sincronización
   * @throws PlayerSynchronizationPersistenceException si ocurre un fallo irrecuperable
   */
  public PlayerSynchronizationResult applySynchronization(PlayerSnapshot snapshot) {
    Map<ReviewSubjectType, Set<String>> exclusions = new EnumMap<>(ReviewSubjectType.class);
    for (ReviewSubjectType type : ReviewSubjectType.values()) {
      exclusions.put(type, new LinkedHashSet<>());
    }
    int remaining =
        snapshot.players().size() + snapshot.teams().size() + snapshot.leagues().size() + 1;
    while (remaining-- > 0) {
      SynchronizationAttempt attempt = new SynchronizationAttempt();
      try {
        PlayerSynchronizationResult result =
            Objects.requireNonNull(
                this.transaction.execute(status -> this.apply(snapshot, exclusions, attempt)));
        this.events.publishEvent(
            new QueryCacheInvalidationEvent(
                Set.of(
                    QueryCacheConfiguration.PLAYER_CATALOG_FILTERS,
                    QueryCacheConfiguration.PLAYER_CATALOG,
                    QueryCacheConfiguration.PLAYER_DETAILS)));
        LOG.info(
            "Sincronización confirmada: obtenidos={}, creados={}, actualizados={}, "
                + "inactivos={}, descartados={}",
            result.obtained(),
            result.created(),
            result.updated(),
            result.markedInactive(),
            result.discardedInvalid());
        return result;
      } catch (IncompletePhotoException incomplete) {
        LOG.warn("Sincronización abstida: {}", incomplete.getMessage());
        return new PlayerSynchronizationResult(0, 0, 0, 0, 0);
      } catch (RuntimeException failure) {
        if (!this.excludeConflictedIdentity(failure, attempt, exclusions)) {
          LOG.error("Sincronización fallida: error técnico de persistencia", failure);
          throw new PlayerSynchronizationPersistenceException();
        }
      }
    }
    throw new PlayerSynchronizationPersistenceException();
  }

  private PlayerSynchronizationResult apply(
      PlayerSnapshot snapshot,
      Map<ReviewSubjectType, Set<String>> exclusions,
      SynchronizationAttempt attempt) {
    Set<Long> protectedPlayers = new HashSet<>();
    Map<String, League> resolvedLeagues =
        this.leagues.resolve(snapshot.leagues(), exclusions.get(ReviewSubjectType.LEAGUE), attempt);
    Map<String, Team> resolvedTeams =
        this.teams.resolve(
            snapshot.teams(),
            resolvedLeagues,
            exclusions.get(ReviewSubjectType.TEAM),
            exclusions.get(ReviewSubjectType.LEAGUE),
            protectedPlayers,
            attempt);
    PlayerApplication applied =
        this.playerResolution.apply(
            snapshot.players(),
            snapshot.invalidPlayers(),
            resolvedTeams,
            exclusions.get(ReviewSubjectType.PLAYER),
            protectedPlayers,
            attempt);
    return new PlayerSynchronizationResult(
        snapshot.obtained(),
        applied.created(),
        applied.updated(),
        applied.inactive(),
        snapshot.discardedInvalid() + applied.discarded());
  }

  private boolean excludeConflictedIdentity(
      Throwable failure,
      SynchronizationAttempt attempt,
      Map<ReviewSubjectType, Set<String>> exclusions) {
    if (attempt.type() == null || attempt.externalId() == null) {
      return false;
    }
    String table =
        switch (attempt.type()) {
          case PLAYER -> "player_external_references";
          case TEAM -> "team_external_references";
          case LEAGUE -> "league_external_references";
        };
    Set<Throwable> visited = new HashSet<>();
    for (Throwable cause = failure; cause != null && visited.add(cause); cause = cause.getCause()) {
      if (cause instanceof PSQLException postgres
          && "23505".equals(postgres.getSQLState())
          && postgres.getServerErrorMessage() != null
          && table.equals(postgres.getServerErrorMessage().getTable())
          && ("uk_" + table + "_provider_external_id")
              .equals(postgres.getServerErrorMessage().getConstraint())
          && exclusions.get(attempt.type()).add(attempt.externalId())) {
        LOG.warn(
            "{} descartado: conflicto de referencia FOOTBALL_DATA, externalId={}",
            subjectName(attempt.type()),
            attempt.externalId());
        return true;
      }
    }
    return false;
  }

  private static String subjectName(ReviewSubjectType type) {
    return switch (type) {
      case PLAYER -> "Jugador";
      case TEAM -> "Equipo";
      case LEAGUE -> "Liga";
    };
  }
}
