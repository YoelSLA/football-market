package footballmarket.features.dashboard.application;

import footballmarket.features.dashboard.presentation.dtos.response.DashboardPerformanceResponseDTO;

/** Interfaz del servicio de cálculo de series temporales de rendimiento y benchmark FMI. */
public interface DashboardPerformanceService {

  /**
   * Obtiene la evolución temporal de la cartera del usuario frente al benchmark FMI en el rango
   * dado.
   *
   * @param userEmail Email del usuario autenticado.
   * @param range Rango temporal (e.g. "1M", "3M", "ALL").
   * @return DTO con fechas, serie del usuario y serie del benchmark.
   */
  DashboardPerformanceResponseDTO getPerformance(String userEmail, String range);
}
