package footballmarket.features.valuation.domain.models;

import footballmarket.features.catalog.domain.models.player.Player;
import footballmarket.features.valuation.domain.enums.GeneralPosition;
import footballmarket.features.valuation.domain.enums.MetricSourceSummary;
import footballmarket.features.valuation.domain.enums.ValuationStrategy;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Superclase JPA base con los campos de trazabilidad y resultado comunes de valuación. */
@MappedSuperclass
@Getter
public abstract class BasePlayerValuation {

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "player_id", nullable = false)
  private Player player;

  @Column(name = "valuation_date", nullable = false)
  private LocalDate valuationDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "strategy_name", nullable = false)
  private ValuationStrategy strategyName;

  @Column(name = "strategy_version", nullable = false)
  private String strategyVersion;

  @Enumerated(EnumType.STRING)
  @Column(name = "general_position", nullable = false)
  private GeneralPosition generalPosition;

  @Enumerated(EnumType.STRING)
  @Column(name = "source_summary", nullable = false)
  private MetricSourceSummary sourceSummary;

  @Column(name = "source_extraction_date", nullable = false)
  private LocalDate sourceExtractionDate;

  @Column(nullable = false)
  private BigDecimal confidence;

  @JdbcTypeCode(SqlTypes.ARRAY)
  @Column(name = "imputed_metrics", nullable = false, columnDefinition = "text[]")
  private String[] imputedMetrics;

  @Column(name = "calculated_at", nullable = false)
  private Instant calculatedAt;

  protected BasePlayerValuation() {}

  protected BasePlayerValuation(
      Player player,
      LocalDate valuationDate,
      ValuationStrategy strategyName,
      String strategyVersion,
      GeneralPosition generalPosition,
      MetricSourceSummary sourceSummary,
      LocalDate sourceExtractionDate,
      BigDecimal confidence,
      String[] imputedMetrics,
      Instant calculatedAt) {
    this.player = player;
    this.valuationDate = valuationDate;
    this.strategyName = strategyName;
    this.strategyVersion = strategyVersion;
    this.generalPosition = generalPosition;
    this.sourceSummary = sourceSummary;
    this.sourceExtractionDate = sourceExtractionDate;
    this.confidence = confidence;
    this.imputedMetrics = imputedMetrics == null ? null : imputedMetrics.clone();
    this.calculatedAt = calculatedAt;
  }
}
