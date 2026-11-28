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

/** Resultado persistente de GENERAL_ATTRIBUTES v1. */
@Entity
@Table(name = "player_attribute_valuations")
@Getter
public class AttributeValuation extends BasePlayerValuation {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "attribute_valuation_ids")
  @SequenceGenerator(
      name = "attribute_valuation_ids",
      sequenceName = "player_attribute_valuations_id_seq",
      allocationSize = 1)
  private Long id;

  private BigDecimal shooting;
  private BigDecimal passing;
  private BigDecimal dribbling;
  private BigDecimal defending;
  private BigDecimal physical;
  private BigDecimal saving;
  private BigDecimal distribution;
  private BigDecimal activity;

  @Column(name = "base_grl", nullable = false)
  private BigDecimal baseGrl;

  @Column(name = "discipline_adjustment", nullable = false)
  private BigDecimal disciplineAdjustment;

  @Column(name = "raw_grl", nullable = false)
  private BigDecimal rawGrl;

  @Column(name = "final_grl", nullable = false)
  private BigDecimal finalGrl;

  protected AttributeValuation() {}

  public AttributeValuation(
      Player player,
      LocalDate valuationDate,
      GeneralPosition position,
      MetricSourceSummary source,
      LocalDate sourceDate,
      BigDecimal shooting,
      BigDecimal passing,
      BigDecimal dribbling,
      BigDecimal defending,
      BigDecimal physical,
      BigDecimal saving,
      BigDecimal distribution,
      BigDecimal activity,
      BigDecimal baseGrl,
      BigDecimal disciplineAdjustment,
      BigDecimal rawGrl,
      BigDecimal confidence,
      BigDecimal finalGrl,
      String[] imputedMetrics,
      Instant calculatedAt) {
    super(
        player,
        valuationDate,
        ValuationStrategy.GENERAL_ATTRIBUTES,
        "v1",
        position,
        source,
        sourceDate,
        scale(confidence),
        imputedMetrics,
        calculatedAt);
    this.shooting = scale(shooting);
    this.passing = scale(passing);
    this.dribbling = scale(dribbling);
    this.defending = scale(defending);
    this.physical = scale(physical);
    this.saving = scale(saving);
    this.distribution = scale(distribution);
    this.activity = scale(activity);
    this.baseGrl = scale(baseGrl);
    this.disciplineAdjustment = scale(disciplineAdjustment);
    this.rawGrl = scale(rawGrl);
    this.finalGrl = scale(ValuationMetricPipeline.clamp(finalGrl));
  }

  private static BigDecimal scale(BigDecimal value) {
    return value == null ? null : ValuationMetricPipeline.persisted(value);
  }
}
