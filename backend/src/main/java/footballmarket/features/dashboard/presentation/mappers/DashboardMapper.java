package footballmarket.features.dashboard.presentation.mappers;

import footballmarket.features.dashboard.domain.models.DashboardAllocationCalculator;
import footballmarket.features.dashboard.domain.records.AllocationItem;
import footballmarket.features.dashboard.domain.records.DashboardAllocation;
import footballmarket.features.dashboard.infrastructure.projections.P2PDealProjection;
import footballmarket.features.dashboard.infrastructure.projections.PlayerMoverProjection;
import footballmarket.features.dashboard.infrastructure.projections.ValuePickProjection;
import footballmarket.features.dashboard.presentation.dtos.response.AllocationItemDTO;
import footballmarket.features.dashboard.presentation.dtos.response.DashboardAllocationDTO;
import footballmarket.features.dashboard.presentation.dtos.response.DashboardFinancialSummaryDTO;
import footballmarket.features.dashboard.presentation.dtos.response.DashboardP2PDealDTO;
import footballmarket.features.dashboard.presentation.dtos.response.DashboardPlayerMoverDTO;
import footballmarket.features.dashboard.presentation.dtos.response.DashboardRecentActivityDTO;
import footballmarket.features.dashboard.presentation.dtos.response.DashboardValuePickDTO;
import footballmarket.features.portfolio.domain.records.OperationHistoryView;
import footballmarket.features.portfolio.domain.records.PortfolioView;
import java.math.BigDecimal;
import java.util.List;

/**
 * Mapper estático responsable de transformar modelos y proyecciones del Dashboard hacia DTOs de
 * presentación HTTP.
 */
public final class DashboardMapper {

  private DashboardMapper() {}

  /**
   * Mapea los créditos disponibles y el resumen contable hacia el DTO de resumen financiero.
   *
   * @param availableCredits saldo disponible en créditos del usuario
   * @param summary resumen contable del portafolio o null
   * @return DTO con métricas financieras consolidadas
   */
  public static DashboardFinancialSummaryDTO toFinancialSummary(
      long availableCredits, PortfolioView.PortfolioSummary summary) {
    if (summary == null) {
      return new DashboardFinancialSummaryDTO(
          availableCredits, 0L, availableCredits, 0L, 0L, 0L, 0L, BigDecimal.ZERO, 0, 0, 0, true);
    }

    Long netWorth =
        summary.totalCurrentValue() != null ? availableCredits + summary.totalCurrentValue() : null;

    return new DashboardFinancialSummaryDTO(
        availableCredits,
        summary.totalCurrentValue(),
        netWorth,
        summary.totalInvested(),
        summary.totalUnrealizedProfitLoss(),
        summary.totalRealizedProfitLoss(),
        summary.totalProfitLoss(),
        summary.totalProfitLossPercentage(),
        summary.totalTokens(),
        summary.totalAvailableTokens(),
        summary.totalReservedTokens(),
        summary.valuationComplete());
  }

  /**
   * Transforma el cálculo de asignación de activos de dominio hacia el DTO de presentación.
   *
   * @param allocation estructura de asignación calculada por el dominio
   * @return DTO formateado para la interfaz
   */
  public static DashboardAllocationDTO toAllocation(DashboardAllocation allocation) {
    if (allocation == null) {
      return new DashboardAllocationDTO(List.of(), List.of(), BigDecimal.ZERO, "Sin posiciones");
    }

    List<AllocationItemDTO> byPosition =
        allocation.byPosition().stream().map(DashboardMapper::toAllocationItem).toList();
    List<AllocationItemDTO> byLeague =
        allocation.byLeague().stream().map(DashboardMapper::toAllocationItem).toList();

    return new DashboardAllocationDTO(
        byPosition,
        byLeague,
        allocation.topConcentrationPercentage(),
        allocation.topHoldingPlayerName());
  }

  /**
   * Sobrecarga de conveniencia que calcula y transforma las posiciones hacia el DTO de asignación.
   *
   * @param positions listado de posiciones del portafolio
   * @return DTO de asignación calculado
   */
  public static DashboardAllocationDTO toAllocation(
      List<PortfolioView.PortfolioPosition> positions) {
    return toAllocation(DashboardAllocationCalculator.calculate(positions));
  }

  private static AllocationItemDTO toAllocationItem(AllocationItem item) {
    return new AllocationItemDTO(
        item.categoryKey(), item.label(), item.totalValue(), item.percentage(), item.tokenCount());
  }

  /**
   * Mapea la proyección analítica de variación de precio hacia su DTO de presentación.
   *
   * @param p proyección con cotización actual y previa
   * @return DTO con nombres y métricas formateadas
   */
  public static DashboardPlayerMoverDTO toPlayerMover(PlayerMoverProjection p) {
    String[] names = splitName(p.getName());
    return new DashboardPlayerMoverDTO(
        p.getPlayerId(),
        names[0],
        names[1],
        p.getTeamName() != null ? p.getTeamName() : "Club",
        p.getLeagueName() != null ? p.getLeagueName() : "Liga",
        DashboardAllocationCalculator.normalizePosition(p.getPosition()),
        p.getImageUrl(),
        p.getCurrentPrice() != null ? p.getCurrentPrice() : 0L,
        p.getPreviousPrice(),
        p.getDeltaCredits(),
        p.getDeltaPercentage(),
        p.getScore());
  }

  /**
   * Mapea la proyección analítica de oportunidad de valor hacia su DTO de presentación.
   *
   * @param p proyección con score deportivo y precio
   * @return DTO con ratio de valor
   */
  public static DashboardValuePickDTO toValuePick(ValuePickProjection p) {
    String[] names = splitName(p.getName());
    return new DashboardValuePickDTO(
        p.getPlayerId(),
        names[0],
        names[1],
        p.getTeamName() != null ? p.getTeamName() : "Club",
        p.getLeagueName() != null ? p.getLeagueName() : "Liga",
        DashboardAllocationCalculator.normalizePosition(p.getPosition()),
        p.getImageUrl(),
        p.getWhoScoredScore() != null ? p.getWhoScoredScore() : BigDecimal.ZERO,
        p.getCurrentPrice() != null ? p.getCurrentPrice() : 0L,
        p.getValueRatio() != null ? p.getValueRatio() : BigDecimal.ZERO);
  }

  /**
   * Mapea la proyección analítica de mejor descuento P2P hacia su DTO de presentación.
   *
   * @param p proyección con precio unitario P2P y cotización oficial
   * @return DTO con porcentaje de descuento
   */
  public static DashboardP2PDealDTO toP2PDeal(P2PDealProjection p) {
    return new DashboardP2PDealDTO(
        p.getListingId(),
        p.getPlayerId(),
        p.getPlayerName() != null ? p.getPlayerName() : "Futbolista",
        p.getTeamName() != null ? p.getTeamName() : "Club",
        p.getLeagueName() != null ? p.getLeagueName() : "Liga",
        p.getImageUrl(),
        p.getAvailableTokens() != null ? p.getAvailableTokens() : 0,
        p.getP2pUnitPrice() != null ? p.getP2pUnitPrice() : 0L,
        p.getOfficialQuotePrice() != null ? p.getOfficialQuotePrice() : 0L,
        p.getDiscountPercentage() != null ? p.getDiscountPercentage() : BigDecimal.ZERO);
  }

  /**
   * Mapea la vista del historial de operaciones hacia el DTO de actividad reciente.
   *
   * @param historyView vista del historial de transacciones
   * @return lista de DTOs de actividad reciente
   */
  public static List<DashboardRecentActivityDTO> toRecentActivity(
      OperationHistoryView historyView) {
    if (historyView == null || historyView.transactions() == null) {
      return List.of();
    }
    return historyView.transactions().stream()
        .map(
            tx ->
                new DashboardRecentActivityDTO(
                    tx.transactionId(),
                    tx.type() != null ? tx.type().name() : "BUY",
                    "OFFICIAL",
                    tx.player() != null ? tx.player().id() : 0L,
                    tx.player() != null && tx.player().name() != null
                        ? tx.player().name()
                        : "Futbolista",
                    tx.quantity(),
                    tx.unitPrice(),
                    tx.totalAmount(),
                    tx.executedAt()))
        .toList();
  }

  private static String[] splitName(String fullName) {
    if (fullName == null || fullName.isBlank()) {
      return new String[] {"Jugador", ""};
    }
    String trimmed = fullName.trim();
    int lastSpace = trimmed.lastIndexOf(' ');
    if (lastSpace > 0) {
      return new String[] {trimmed.substring(0, lastSpace), trimmed.substring(lastSpace + 1)};
    }
    return new String[] {trimmed, ""};
  }
}
