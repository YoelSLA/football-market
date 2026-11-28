package footballmarket.features.valuation.domain.models;

import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.valuation.domain.enums.GeneralPosition;
import footballmarket.features.valuation.domain.records.PreparedValuationMetrics;
import footballmarket.features.valuation.infraestructure.config.ValuationProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

/** Fórmulas deterministas de atributos generales y GRL. */
public final class AttributeValuationCalculator {

  private static final Map<String, BigDecimal> GOALKEEPER_SAVING_WEIGHTS =
      Map.of("saves_per_match", new BigDecimal(".60"), "saveOutOfBox", new BigDecimal(".40"));

  private static final Map<String, BigDecimal> GOALKEEPER_DISTRIBUTION_WEIGHTS =
      Map.of(
          "pass_completion_percentage", new BigDecimal(".60"),
          "successful_long_balls_per_match", new BigDecimal(".25"),
          "passes_per_match", new BigDecimal(".15"));

  private static final Map<String, BigDecimal> GOALKEEPER_ACTIVITY_WEIGHTS =
      Map.of(
          "clearances_per_match", new BigDecimal(".50"),
          "aerial_duels_won_per_match", new BigDecimal(".30"),
          "passes_per_match", new BigDecimal(".20"));

  private static final BigDecimal GK_SAVING_SHARE = new BigDecimal(".55");
  private static final BigDecimal GK_DISTRIBUTION_SHARE = new BigDecimal(".30");
  private static final BigDecimal GK_ACTIVITY_SHARE = new BigDecimal(".15");

  private static final Map<String, BigDecimal> SHOOTING_WEIGHTS =
      Map.of(
          "goalsPer90", new BigDecimal(".60"),
          "shots_per_match", new BigDecimal(".25"),
          "outside_box_goals_per_match", new BigDecimal(".15"));

  private static final Map<String, BigDecimal> PASSING_WEIGHTS =
      Map.of(
          "pass_completion_percentage", new BigDecimal(".30"),
          "key_passes_per_match", new BigDecimal(".25"),
          "assistsPer90", new BigDecimal(".20"),
          "successful_long_balls_per_match", new BigDecimal(".15"),
          "passes_per_match", new BigDecimal(".10"));

  private static final Map<String, BigDecimal> DRIBBLING_POSITIVE_WEIGHTS =
      Map.of(
          "dribbleSuccess", new BigDecimal(".55"),
          "successful_dribbles_per_match", new BigDecimal(".30"));

  private static final Map<String, BigDecimal> DRIBBLING_PENALTY_WEIGHTS =
      Map.of(
          "dispossessed_per_match", new BigDecimal(".60"),
          "bad_controls_per_match", new BigDecimal(".40"));

  private static final Map<String, BigDecimal> DEFENDING_POSITIVE_WEIGHTS =
      Map.of(
          "tackles_per_match", new BigDecimal(".35"),
          "interceptions_per_match", new BigDecimal(".30"),
          "clearances_per_match", new BigDecimal(".20"),
          "blocksPerMatch", new BigDecimal(".15"));

  private static final Map<String, BigDecimal> PHYSICAL_WEIGHTS =
      Map.of(
          "aerialWinRate", new BigDecimal(".60"),
          "aerial_duels_won_per_match", new BigDecimal(".40"));

  private static final Map<GeneralPosition, Map<String, BigDecimal>> GRL_WEIGHTS =
      Map.of(
          GeneralPosition.FORWARD,
          Map.of(
              "shooting", new BigDecimal(".35"),
              "passing", new BigDecimal(".20"),
              "dribbling", new BigDecimal(".25"),
              "defending", new BigDecimal(".08"),
              "physical", new BigDecimal(".12")),
          GeneralPosition.MIDFIELDER,
          Map.of(
              "shooting", new BigDecimal(".16"),
              "passing", new BigDecimal(".30"),
              "dribbling", new BigDecimal(".22"),
              "defending", new BigDecimal(".20"),
              "physical", new BigDecimal(".12")),
          GeneralPosition.DEFENDER,
          Map.of(
              "shooting", new BigDecimal(".09"),
              "passing", new BigDecimal(".18"),
              "dribbling", new BigDecimal(".13"),
              "defending", new BigDecimal(".35"),
              "physical", new BigDecimal(".25")),
          GeneralPosition.GOALKEEPER,
          Map.of());

  private AttributeValuationCalculator() {}

  public static AttributeValuation calculate(
      Player player,
      LocalDate date,
      PreparedValuationMetrics metrics,
      ValuationProperties properties,
      Instant calculatedAt) {
    BigDecimal disciplinePenalty = ValuationMetricPipeline.disciplinePenalty(metrics.values());
    BigDecimal disciplineAdjustment =
        ValuationMetricPipeline.adjustment(properties.disciplineMaximumImpact(), disciplinePenalty);
    BigDecimal shooting = null;
    BigDecimal passing = null;
    BigDecimal dribbling = null;
    BigDecimal defending = null;
    BigDecimal physical = null;
    BigDecimal saving = null;
    BigDecimal distribution = null;
    BigDecimal activity = null;
    BigDecimal base;

    if (metrics.position() == GeneralPosition.GOALKEEPER) {
      saving = ValuationMetricPipeline.weighted(metrics.values(), GOALKEEPER_SAVING_WEIGHTS);
      distribution =
          ValuationMetricPipeline.weighted(metrics.values(), GOALKEEPER_DISTRIBUTION_WEIGHTS);
      activity = ValuationMetricPipeline.weighted(metrics.values(), GOALKEEPER_ACTIVITY_WEIGHTS);
      base =
          saving
              .multiply(GK_SAVING_SHARE)
              .add(distribution.multiply(GK_DISTRIBUTION_SHARE))
              .add(activity.multiply(GK_ACTIVITY_SHARE));
    } else {
      shooting = ValuationMetricPipeline.weighted(metrics.values(), SHOOTING_WEIGHTS);
      passing = ValuationMetricPipeline.weighted(metrics.values(), PASSING_WEIGHTS);

      BigDecimal dribblingPositive =
          ValuationMetricPipeline.weighted(metrics.values(), DRIBBLING_POSITIVE_WEIGHTS);
      BigDecimal dribblingPenalty =
          ValuationMetricPipeline.weighted(metrics.values(), DRIBBLING_PENALTY_WEIGHTS);
      dribbling =
          ValuationMetricPipeline.clamp(
              dribblingPositive.add(
                  ValuationMetricPipeline.adjustment(
                      properties.attributePenaltyMaximumImpact(), dribblingPenalty)));

      BigDecimal defendingPositive =
          ValuationMetricPipeline.weighted(metrics.values(), DEFENDING_POSITIVE_WEIGHTS);
      BigDecimal defendingPenalty = metrics.value("dribbled_past_per_match");
      defending =
          ValuationMetricPipeline.clamp(
              defendingPositive.add(
                  ValuationMetricPipeline.adjustment(
                      properties.attributePenaltyMaximumImpact(), defendingPenalty)));

      physical = ValuationMetricPipeline.weighted(metrics.values(), PHYSICAL_WEIGHTS);

      Map<String, BigDecimal> attributes =
          Map.of(
              "shooting", shooting,
              "passing", passing,
              "dribbling", dribbling,
              "defending", defending,
              "physical", physical);
      base =
          ValuationMetricPipeline.weighted(
              attributes, GRL_WEIGHTS.getOrDefault(metrics.position(), Map.of()));
    }

    BigDecimal raw = base.add(disciplineAdjustment, ValuationMetricPipeline.CONTEXT);
    BigDecimal result = ValuationMetricPipeline.applyConfidence(raw, metrics.confidence());

    return new AttributeValuation(
        player,
        date,
        metrics.position(),
        metrics.sourceSummary(),
        metrics.sourceExtractionDate(),
        shooting,
        passing,
        dribbling,
        defending,
        physical,
        saving,
        distribution,
        activity,
        base,
        disciplineAdjustment,
        raw,
        metrics.confidence(),
        result,
        metrics.imputedMetrics().toArray(String[]::new),
        calculatedAt);
  }
}
