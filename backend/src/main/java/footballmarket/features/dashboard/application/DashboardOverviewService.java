package footballmarket.features.dashboard.application;

import footballmarket.features.dashboard.presentation.dtos.response.DashboardOverviewResponseDTO;

/**
 * Servicio de aplicación para la consolidación del resumen ejecutivo y pulso de mercado del
 * Dashboard.
 */
public interface DashboardOverviewService {

  /**
   * Consolida el resumen financiero del usuario, distribución de cartera, pulso de mercado,
   * jugadores destacados y actividad reciente.
   *
   * @param userEmail correo electrónico del usuario autenticado
   * @return DTO consolidado del resumen ejecutivo
   */
  DashboardOverviewResponseDTO getOverview(String userEmail);
}
