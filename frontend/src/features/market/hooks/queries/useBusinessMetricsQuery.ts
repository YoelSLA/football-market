import { useQuery } from "@tanstack/react-query";
import { marketQueryKeys } from "@/features/market/constants";
import { marketService } from "@/features/market/market.service";
import type { BusinessMetricsScope } from "@/features/market/types";

/**
 * Consulta reactiva de métricas de negocio agregadas (SPEC-035).
 * Soporta alcance histórico persistido ("historical") y acumulados de la ejecución actual ("current").
 */
export function useBusinessMetricsQuery(
	scope: BusinessMetricsScope,
	enabled = true,
) {
	return useQuery({
		queryKey: marketQueryKeys.businessMetrics(scope),
		queryFn: ({ signal }) => marketService.getBusinessMetrics(scope, signal),
		staleTime: 15_000,
		enabled,
	});
}
