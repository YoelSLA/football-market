package footballmarket.features.dashboard.domain.models;

import footballmarket.features.dashboard.domain.records.AllocationItem;
import footballmarket.features.dashboard.domain.records.DashboardAllocation;
import footballmarket.features.portfolio.domain.records.PortfolioView;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Calculador de dominio de asignación de portafolio por posición deportiva y por competición. */
public final class DashboardAllocationCalculator {

  private DashboardAllocationCalculator() {}

  /**
   * Calcula la distribución de asignación de activos agrupando posiciones abiertas por rol y liga.
   *
   * @param positions listado de posiciones del portafolio personal
   * @return estructura de asignación con porcentajes, totales y mayor tenencia
   */
  public static DashboardAllocation calculate(List<PortfolioView.PortfolioPosition> positions) {
    if (positions == null || positions.isEmpty()) {
      return DashboardAllocation.empty();
    }

    long totalPortfolioValue = 0L;
    Map<String, Long> posValues = new HashMap<>();
    Map<String, Integer> posTokens = new HashMap<>();

    Map<String, Long> leagueValues = new HashMap<>();
    Map<String, Integer> leagueTokens = new HashMap<>();

    long maxHoldingValue = 0L;
    String topHoldingName = "Ninguno";

    for (PortfolioView.PortfolioPosition pos : positions) {
      if (!"OPEN".equalsIgnoreCase(pos.status())) {
        continue;
      }
      long val = pos.currentValue() != null ? pos.currentValue() : pos.acquisitionCost();
      totalPortfolioValue += val;

      if (val > maxHoldingValue) {
        maxHoldingValue = val;
        topHoldingName = pos.playerName() != null ? pos.playerName() : "Desconocido";
      }

      String normPos = normalizePosition(pos.position());
      posValues.put(normPos, posValues.getOrDefault(normPos, 0L) + val);
      posTokens.put(normPos, posTokens.getOrDefault(normPos, 0) + pos.quantity());

      String normLeague = normalizeLeague(pos.leagueName());
      leagueValues.put(normLeague, leagueValues.getOrDefault(normLeague, 0L) + val);
      leagueTokens.put(normLeague, leagueTokens.getOrDefault(normLeague, 0) + pos.quantity());
    }

    List<AllocationItem> byPosition = new ArrayList<>();
    List<Map.Entry<String, Long>> sortedPositions =
        posValues.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .toList();
    for (Map.Entry<String, Long> entry : sortedPositions) {
      byPosition.add(
          new AllocationItem(
              entry.getKey(),
              getPositionLabel(entry.getKey()),
              entry.getValue(),
              calculatePercentage(entry.getValue(), totalPortfolioValue),
              posTokens.getOrDefault(entry.getKey(), 0)));
    }

    List<AllocationItem> byLeague = new ArrayList<>();
    List<Map.Entry<String, Long>> sortedLeagues =
        leagueValues.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .toList();
    for (Map.Entry<String, Long> entry : sortedLeagues) {
      byLeague.add(
          new AllocationItem(
              entry.getKey(),
              getLeagueLabel(entry.getKey()),
              entry.getValue(),
              calculatePercentage(entry.getValue(), totalPortfolioValue),
              leagueTokens.getOrDefault(entry.getKey(), 0)));
    }

    BigDecimal topConcentration = calculatePercentage(maxHoldingValue, totalPortfolioValue);

    return new DashboardAllocation(byPosition, byLeague, topConcentration, topHoldingName);
  }

  private static BigDecimal calculatePercentage(long part, long total) {
    if (total <= 0) {
      return BigDecimal.ZERO;
    }
    return BigDecimal.valueOf(part)
        .multiply(BigDecimal.valueOf(100))
        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
  }

  /**
   * Normaliza una denominación deportiva a las cuatro posiciones canónicas en español.
   *
   * @param pos posición deportiva en texto libre o en inglés
   * @return clave normalizada en mayúsculas
   */
  public static String normalizePosition(String pos) {
    if (pos == null) return "DELANTERO";
    String lower = pos.toLowerCase();
    if (lower.contains("delanter")
        || lower.contains("forward")
        || lower.contains("att")
        || lower.contains("st")) {
      return "DELANTERO";
    }
    if (lower.contains("medio") || lower.contains("midfield")) {
      return "MEDIOCAMPISTA";
    }
    if (lower.contains("defen")) {
      return "DEFENSOR";
    }
    if (lower.contains("arqu")
        || lower.contains("goal")
        || lower.contains("keeper")
        || lower.contains("port")) {
      return "ARQUERO";
    }
    return "DELANTERO";
  }

  /**
   * Obtiene la etiqueta amigable de visualización para una posición.
   *
   * @param key clave canónica de posición
   * @return etiqueta legible
   */
  public static String getPositionLabel(String key) {
    return switch (key) {
      case "DELANTERO" -> "Delanteros";
      case "MEDIOCAMPISTA" -> "Mediocampistas";
      case "DEFENSOR" -> "Defensores";
      case "ARQUERO" -> "Arqueros";
      default -> key;
    };
  }

  /**
   * Normaliza el nombre de una liga a su identificador categórico.
   *
   * @param league nombre de la competición
   * @return clave de liga normalizada
   */
  public static String normalizeLeague(String league) {
    if (league == null || league.isBlank()) {
      return "OTRAS_LIGAS";
    }
    String l = league.trim().toUpperCase();
    if (l.contains("BUNDESLIGA")) return "BUNDESLIGA";
    if (l.contains("PREMIER")) return "PREMIER_LEAGUE";
    if (l.contains("SERIE A") || l.contains("CALCIO")) return "SERIE_A";
    if (l.contains("LIGUE 1")) return "LIGUE_1";
    if (l.contains("PRIMERA") || l.contains("LIGA") || l.contains("SANTANDER")) return "LALIGA";
    return "OTRAS_LIGAS";
  }

  /**
   * Obtiene la etiqueta amigable de visualización para una liga.
   *
   * @param key clave canónica de liga
   * @return etiqueta legible
   */
  public static String getLeagueLabel(String key) {
    return switch (key) {
      case "PREMIER_LEAGUE" -> "Premier League";
      case "LALIGA" -> "LaLiga";
      case "SERIE_A" -> "Serie A";
      case "BUNDESLIGA" -> "Bundesliga";
      case "LIGUE_1" -> "Ligue 1";
      default -> "Otras Ligas";
    };
  }
}
