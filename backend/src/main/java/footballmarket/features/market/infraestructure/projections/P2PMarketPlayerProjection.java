package footballmarket.features.market.infraestructure.projections;

/** Proyección de infraestructura para el catálogo P2P con métricas agrupadas por jugador. */
public interface P2PMarketPlayerProjection extends BaseMarketPlayerProjection {

  Long getListingCount();

  Long getAvailableQuantity();

  Long getMinimumUnitPrice();
}
