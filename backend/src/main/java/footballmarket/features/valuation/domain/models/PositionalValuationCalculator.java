package footballmarket.features.valuation.domain.models;

import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.valuation.domain.enums.GeneralPosition;
import footballmarket.features.valuation.domain.records.PreparedValuationMetrics;
import footballmarket.features.valuation.infraestructure.config.ValuationProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

/** Fórmulas deterministas de rendimiento específico por posición. */
public final class PositionalValuationCalculator {

  private static final Map<GeneralPosition, Map<String, BigDecimal>> POSITIVE_WEIGHTS =
      Map.of(
          GeneralPosition.FORWARD,
          Map.of(
              "goalsPer90", new BigDecimal(".30"),
              "assistsPer90", new BigDecimal(".20"),
              "shots_per_match", new BigDecimal(".15"),
              "key_passes_per_match", new BigDecimal(".15"),
              "successful_dribbles_per_match", new BigDecimal(".10"),
              "dribbleSuccess", new BigDecimal(".10")),
          GeneralPosition.MIDFIELDER,
          Map.of(
              "pass_completion_percentage", new BigDecimal(".20"),
              "key_passes_per_match", new BigDecimal(".15"),
              "assistsPer90", new BigDecimal(".15"),
              "passes_per_match", new BigDecimal(".10"),
              "successful_long_balls_per_match", new BigDecimal(".10"),
              "successful_crosses_per_match", new BigDecimal(".05"),
              "successful_dribbles_per_match", new BigDecimal(".10"),
              "tackles_per_match", new BigDecimal(".075"),
              "interceptions_per_match", new BigDecimal(".075")),
          GeneralPosition.DEFENDER,
          Map.of(
              "tackles_per_match", new BigDecimal(".20"),
              "interceptions_per_match", new BigDecimal(".20"),
              "clearances_per_match", new BigDecimal(".15"),
              "blocksPerMatch", new BigDecimal(".15"),
              "aerialWinRate", new BigDecimal(".15"),
              "aerial_duels_won_per_match", new BigDecimal(".15")),
          GeneralPosition.GOALKEEPER,
          Map.of(
              "saves_per_match", new BigDecimal(".40"),
              "saveOutOfBox", new BigDecimal(".20"),
              "pass_completion_percentage", new BigDecimal(".20"),
              "aerialWinRate", new BigDecimal(".20")));

  private static final Map<GeneralPosition, Map<String, BigDecimal>> PENALTY_WEIGHTS =
      Map.of(
          GeneralPosition.FORWARD,
          Map.of(
              "offsides_per_match", new BigDecimal(".30"),
              "dispossessed_per_match", new BigDecimal(".40"),
              "bad_controls_per_match", new BigDecimal(".30")),
          GeneralPosition.MIDFIELDER,
          Map.of(
              "dispossessed_per_match", new BigDecimal(".55"),
              "bad_controls_per_match", new BigDecimal(".45")),
          GeneralPosition.DEFENDER,
          Map.of("dribbled_past_per_match", new BigDecimal("1.0")),
          GeneralPosition.GOALKEEPER,
          Map.of());

  private PositionalValuationCalculator() {}

  public static PositionalValuation calculate(
      Player player,
      LocalDate date,
      PreparedValuationMetrics metrics,
      ValuationProperties properties,
      Instant calculatedAt) {
    Map<String, BigDecimal> weights = POSITIVE_WEIGHTS.get(metrics.position());
    BigDecimal positive = ValuationMetricPipeline.weighted(metrics.values(), weights);
    BigDecimal disciplinePenalty = ValuationMetricPipeline.disciplinePenalty(metrics.values());
    BigDecimal disciplineAdjustment =
        ValuationMetricPipeline.adjustment(properties.disciplineMaximumImpact(), disciplinePenalty);
    BigDecimal performancePenalty = null;
    BigDecimal performanceAdjustment = null;
    BigDecimal raw;
    if (metrics.position() == GeneralPosition.GOALKEEPER) {
      raw = positive.add(disciplineAdjustment, ValuationMetricPipeline.CONTEXT);
    } else {
      performancePenalty =
          ValuationMetricPipeline.weighted(
              metrics.values(), PENALTY_WEIGHTS.get(metrics.position()));
      performanceAdjustment =
          ValuationMetricPipeline.adjustment(
              properties.performanceMaximumImpact(), performancePenalty);
      raw =
          positive
              .add(performanceAdjustment, ValuationMetricPipeline.CONTEXT)
              .add(disciplineAdjustment, ValuationMetricPipeline.CONTEXT);
    }
    BigDecimal result = ValuationMetricPipeline.applyConfidence(raw, metrics.confidence());
    return new PositionalValuation(
        player,
        date,
        metrics.position(),
        metrics.sourceSummary(),
        metrics.sourceExtractionDate(),
        positive,
        performancePenalty,
        performanceAdjustment,
        disciplinePenalty,
        disciplineAdjustment,
        raw,
        metrics.confidence(),
        result,
        metrics.imputedMetrics().toArray(String[]::new),
        calculatedAt);
  }
}
