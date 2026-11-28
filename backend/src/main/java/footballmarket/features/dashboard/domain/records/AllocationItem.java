package footballmarket.features.dashboard.domain.records;

import java.math.BigDecimal;

/** Elemento agregado de asignación de activos por categoría. */
public record AllocationItem(
    String categoryKey, String label, long totalValue, BigDecimal percentage, int tokenCount) {}
