package footballmarket.features.market.infraestructure.projections;

import java.time.Instant;
import java.time.LocalDate;

/** Interfaz de proyección SQL para la consulta paginada consolidada del Mercado Oficial. */
public interface OfficialMarketPlayerProjection extends BaseMarketPlayerProjection {
  // Campos de cotización embebida (nulos si el jugador no registra cotización)
  Long getQuoteId();

  Long getPrice();

  Long getPreviousPrice();

  Double getVariationPercentage();

  Double getScore();

  Double getMultiplier();

  String getOrigin();

  LocalDate getEffectiveDate();

  Instant getCalculatedAt();
}
