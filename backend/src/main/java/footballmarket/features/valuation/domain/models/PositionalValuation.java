package footballmarket.features.valuation.domain.models;

import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.valuation.domain.enums.GeneralPosition;
import footballmarket.features.valuation.domain.enums.MetricSourceSummary;
import footballmarket.features.valuation.domain.enums.ValuationStrategy;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Getter;

/** Resultado persistente de POSITIONAL_PERFORMANCE v1. */
@Entity
@Table(name = "player_positional_valuations")
@Getter
public class PositionalValuation extends BasePlayerValuation {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "positional_valuation_ids")
  @SequenceGenerator(
      name = "positional_valuation_ids",
      sequenceName = "player_positional_valuations_id_seq",
      allocationSize = 1)
  private Long id;

  @Column(name = "positive_score", nullable = false)
  private BigDecimal positiveScore;

  @Column(name = "performance_penalty")
  private BigDecimal performancePenalty;

  @Column(name = "performance_adjustment")
  private BigDecimal performanceAdjustment;

  @Column(name = "discipline_penalty", nullable = false)
  private BigDecimal disciplinePenalty;

  @Column(name = "discipline_adjustment", nullable = false)
  private BigDecimal disciplineAdjustment;

  @Column(name = "raw_score", nullable = false)
  private BigDecimal rawScore;

  @Column(name = "final_score", nullable = false)
  private BigDecimal finalScore;

  protected PositionalValuation() {}

  public PositionalValuation(
      Player player,
      LocalDate valuationDate,
      GeneralPosition generalPosition,
      MetricSourceSummary sourceSummary,
      LocalDate sourceExtractionDate,
      BigDecimal positiveScore,
      BigDecimal performancePenalty,
      BigDecimal performanceAdjustment,
      BigDecimal disciplinePenalty,
      BigDecimal disciplineAdjustment,
      BigDecimal rawScore,
      BigDecimal confidence,
      BigDecimal finalScore,
      String[] imputedMetrics,
      Instant calculatedAt) {
    super(
        player,
        valuationDate,
        ValuationStrategy.POSITIONAL_PERFORMANCE,
        "v1",
        generalPosition,
        sourceSummary,
        sourceExtractionDate,
        ValuationMetricPipeline.persisted(confidence),
        imputedMetrics,
        calculatedAt);
    this.positiveScore = ValuationMetricPipeline.persisted(positiveScore);
    this.performancePenalty =
        performancePenalty == null ? null : ValuationMetricPipeline.persisted(performancePenalty);
    this.performanceAdjustment =
        performanceAdjustment == null
            ? null
            : ValuationMetricPipeline.persisted(performanceAdjustment);
    this.disciplinePenalty = ValuationMetricPipeline.persisted(disciplinePenalty);
    this.disciplineAdjustment = ValuationMetricPipeline.persisted(disciplineAdjustment);
    this.rawScore = ValuationMetricPipeline.persisted(rawScore);
    this.finalScore = ValuationMetricPipeline.persisted(ValuationMetricPipeline.clamp(finalScore));
  }
}
