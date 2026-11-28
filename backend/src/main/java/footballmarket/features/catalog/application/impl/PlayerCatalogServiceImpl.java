package footballmarket.features.catalog.application.impl;

import footballmarket.common.config.QueryCacheConfiguration;
import footballmarket.features.catalog.application.PlayerCatalogService;
import footballmarket.features.catalog.application.exceptions.PlayerNotFoundException;
import footballmarket.features.catalog.application.internal.PlayerCatalogSynchronizer;
import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.catalog.domain.records.PlayerCatalogCriteria;
import footballmarket.features.catalog.domain.records.PlayerCatalogFilters;
import footballmarket.features.catalog.domain.records.PlayerCatalogPage;
import footballmarket.features.catalog.domain.records.PlayerCatalogStatistics;
import footballmarket.features.catalog.domain.records.PlayerSnapshot;
import footballmarket.features.catalog.domain.records.PlayerSynchronizationResult;
import footballmarket.features.catalog.infraestructure.PlayerRepository;
import footballmarket.features.statistics.domain.enums.MetricSource;
import footballmarket.features.statistics.domain.models.PlayerStatistics;
import footballmarket.features.statistics.infraestructure.PlayerStatisticsRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de catálogo de jugadores.
 *
 * <p>Expone operaciones de consulta con soporte de paginación, filtros enriquecidos y caché, y
 * delega la sincronización de proveedores externos en {@link PlayerCatalogSynchronizer}.
 */
@Service
public class PlayerCatalogServiceImpl implements PlayerCatalogService {

  private final PlayerRepository players;
  private final PlayerStatisticsRepository catalogStatistics;
  private final PlayerCatalogSynchronizer synchronizer;

  @Autowired
  public PlayerCatalogServiceImpl(
      PlayerRepository players,
      PlayerStatisticsRepository catalogStatistics,
      PlayerCatalogSynchronizer synchronizer) {
    this.players = players;
    this.catalogStatistics = catalogStatistics;
    this.synchronizer = synchronizer;
  }

  @Override
  public PlayerSynchronizationResult applySynchronization(PlayerSnapshot snapshot) {
    return this.synchronizer.applySynchronization(snapshot);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<Player> getActivePlayers(int page, int size) {
    return this.players.findByActiveTrue(
        PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id")));
  }

  @Override
  @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
  @Cacheable(cacheNames = QueryCacheConfiguration.PLAYER_CATALOG)
  public PlayerCatalogPage queryCatalog(PlayerCatalogCriteria criteria, int page, int size) {
    Sort sort =
        "id,asc".equals(criteria.sort())
            ? Sort.by("id")
            : Sort.by(
                new Sort.Order(
                        "name,desc".equals(criteria.sort())
                            ? Sort.Direction.DESC
                            : Sort.Direction.ASC,
                        "name")
                    .ignoreCase(),
                Sort.Order.asc("id"));
    Page<Player> result =
        this.players.findCatalog(
            criteria.name(),
            criteria.leagueId(),
            criteria.teamId(),
            criteria.position(),
            criteria.nationality(),
            PageRequest.of(page, size, sort));

    Map<Long, List<PlayerStatistics>> byPlayer = new HashMap<>();
    if (criteria.includeStatistics() && !result.isEmpty()) {
      this.catalogStatistics
          .findCatalogStatistics(result.getContent().stream().map(Player::getId).toList())
          .forEach(
              row ->
                  byPlayer
                      .computeIfAbsent(row.getPlayer().getId(), ignored -> new ArrayList<>())
                      .add(row));
    }
    return new PlayerCatalogPage(
        result.getContent().stream()
            .map(
                player -> {
                  PlayerCatalogStatistics statistics = null;
                  if (criteria.includeStatistics()) {
                    List<PlayerStatistics> rows = byPlayer.getOrDefault(player.getId(), List.of());
                    PlayerStatistics anchor = rows.isEmpty() ? null : rows.getFirst();
                    PlayerStatistics scraping =
                        rows.stream()
                            .filter(row -> row.getSource() == MetricSource.SCRAPING)
                            .findFirst()
                            .orElse(null);
                    statistics = PlayerCatalogStatistics.compose(player.getId(), anchor, scraping);
                  }
                  return new PlayerCatalogPage.Entry(player, statistics);
                })
            .toList(),
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages());
  }

  @Override
  @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
  @Cacheable(cacheNames = QueryCacheConfiguration.PLAYER_CATALOG_FILTERS)
  public PlayerCatalogFilters catalogFilters() {
    Comparator<String> textOrder =
        Comparator.comparing((String value) -> value.toLowerCase(Locale.ROOT))
            .thenComparing(Comparator.naturalOrder());
    return new PlayerCatalogFilters(
        this.players.findCatalogLeagues().stream()
            .map(league -> new PlayerCatalogFilters.LeagueOption(league.getId(), league.getName()))
            .sorted(
                Comparator.comparing(
                        (PlayerCatalogFilters.LeagueOption option) ->
                            option.name().toLowerCase(Locale.ROOT))
                    .thenComparingLong(PlayerCatalogFilters.LeagueOption::id))
            .toList(),
        this.players.findCatalogTeams().stream()
            .map(
                team ->
                    new PlayerCatalogFilters.TeamOption(
                        team.getId(), team.getName(), team.getLeague().getId()))
            .sorted(
                Comparator.comparing(
                        (PlayerCatalogFilters.TeamOption option) ->
                            option.name().toLowerCase(Locale.ROOT))
                    .thenComparingLong(PlayerCatalogFilters.TeamOption::id))
            .toList(),
        this.players.findCatalogPositions().stream()
            .filter(pos -> pos != null && !pos.isBlank() && !pos.strip().equalsIgnoreCase("null"))
            .sorted(textOrder)
            .toList(),
        this.players.findCatalogNationalities().stream().sorted(textOrder).toList());
  }

  @Override
  @Cacheable(cacheNames = QueryCacheConfiguration.PLAYER_DETAILS)
  public Player getVisiblePlayerById(long id) {
    return this.players
        .findVisibleById(id)
        .orElseThrow(() -> new PlayerNotFoundException("No encontramos el jugador solicitado"));
  }
}
