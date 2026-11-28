package footballmarket.features.dashboard.domain.records;

import java.math.BigDecimal;
import java.util.List;

/** Distribución calculada de asignación de activos en el portafolio para el Dashboard. */
public record DashboardAllocation(
    List<AllocationItem> byPosition,
    List<AllocationItem> byLeague,
    BigDecimal topConcentrationPercentage,
    String topHoldingPlayerName) {

  public DashboardAllocation {
    byPosition = byPosition != null ? List.copyOf(byPosition) : List.of();
    byLeague = byLeague != null ? List.copyOf(byLeague) : List.of();
  }

  public static DashboardAllocation empty() {
    return new DashboardAllocation(List.of(), List.of(), BigDecimal.ZERO, "Sin posiciones");
  }
}
