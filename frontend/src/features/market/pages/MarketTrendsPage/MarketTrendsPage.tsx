import { useMemo, useState } from "react";
import { PageLayout } from "@/app/layouts";
import {
	useBusinessMetricsQuery,
	useMarketTrendsQuery,
} from "@/features/market/hooks";
import { useMarketQuotesQuery } from "@/features/market/hooks/queries";
import BuyTokenModal from "@/features/market/pages/MarketBuyPage/components/BuyTokenModal";
import { useAllPlayersQuery } from "@/features/players";
import type { Player } from "@/features/players/types";
import { AuthStatus, useAuthStore } from "@/infrastructure/storage";
import { Button } from "@/shared/components";
import { Activity, TrendingUp, TriangleAlert } from "@/shared/icons";
import MarketBusinessMetricsPanel from "./components/MarketBusinessMetricsPanel";
import MarketHotAssets from "./components/MarketHotAssets";
import MarketLeagueDemandChart from "./components/MarketLeagueDemandChart";
import MarketMacroMetrics from "./components/MarketMacroMetrics";
import MarketPositionalDemandChart from "./components/MarketPositionalDemandChart";
import MarketSentimentGauge from "./components/MarketSentimentGauge";
import MarketTopValuedPlayers from "./components/MarketTopValuedPlayers";
import MarketTrendsEmptyState from "./components/MarketTrendsEmptyState";
import MarketTrendsSkeleton from "./components/MarketTrendsSkeleton";
import { useMarketTrendsBuyModal } from "./hooks";
import styles from "./MarketTrendsPage.module.scss";

type MarketTrendsViewMode = "trends" | "metrics";

/**
 * Tablero de Tendencias, Sentimiento y Métricas Globales del Mercado (SPEC-029 / SPEC-035).
 * - Vista "Tendencias 24h": Cockpit Macro 24h, Análisis Triple y Tablas de Mercado.
 * - Vista "Métricas globales": Totales históricos persistidos y ejecución actual (Micrometer).
 */
export default function MarketTrendsPage() {
	const [activeView, setActiveView] = useState<MarketTrendsViewMode>("trends");
	const isMetricsView = activeView === "metrics";

	const { data, isLoading, isError, refetch } = useMarketTrendsQuery();
	const historicalMetricsQuery = useBusinessMetricsQuery(
		"historical",
		isMetricsView,
	);
	const currentMetricsQuery = useBusinessMetricsQuery("current", isMetricsView);
	const { data: playersData } = useAllPlayersQuery();

	const authenticated = useAuthStore(
		(state) =>
			state.status === AuthStatus.AUTHENTICATED && state.session !== null,
	);

	const quotePlayerIds = useMemo(() => {
		const ids: number[] = [];
		if (data?.topHotPlayers) {
			for (const p of data.topHotPlayers) {
				ids.push(p.playerId);
			}
		}
		return ids;
	}, [data?.topHotPlayers]);

	const quotesQuery = useMarketQuotesQuery(quotePlayerIds, authenticated);
	const buyModal = useMarketTrendsBuyModal();

	const playerMap = useMemo(() => {
		const map = new Map<number, Player>();
		if (playersData?.players) {
			for (const p of playersData.players) {
				map.set(p.id, p);
			}
		}
		return map;
	}, [playersData?.players]);

	const hasNoTransactions = data && data.totalTransactions === 0;

	const handleRefreshBusinessMetrics = () => {
		void Promise.all([
			historicalMetricsQuery.refetch(),
			currentMetricsQuery.refetch(),
		]);
	};

	return (
		<PageLayout>
			<div className={styles.page}>
				<main className={styles.content}>
					{/* Fila 1: Cabecera compartida + selector de vista + Cockpit Macro 24h */}
					<header className={styles.header}>
						<div className={styles.header__left}>
							<div className={styles.header__iconWrapper}>
								{isMetricsView ? (
									<Activity
										aria-hidden="true"
										className={styles.header__icon}
									/>
								) : (
									<TrendingUp
										aria-hidden="true"
										className={styles.header__icon}
									/>
								)}
							</div>
							<div className={styles.header__titleWrapper}>
								<div className={styles.header__titleRow}>
									<h1 className={styles.header__title}>
										{isMetricsView
											? "Métricas Globales del Mercado"
											: "Tendencias del Mercado"}
									</h1>
									<div
										role="tablist"
										aria-label="Vistas de análisis del mercado"
										className={styles.viewTabs}
									>
										<button
											id="market-view-tab-trends"
											type="button"
											role="tab"
											aria-selected={activeView === "trends"}
											aria-controls="market-view-panel-trends"
											className={`${styles.viewTab} ${activeView === "trends" ? styles.viewTab_active : ""}`}
											onClick={() => setActiveView("trends")}
										>
											Tendencias 24h
										</button>
										<button
											id="market-view-tab-metrics"
											type="button"
											role="tab"
											aria-selected={activeView === "metrics"}
											aria-controls="market-view-panel-metrics"
											className={`${styles.viewTab} ${activeView === "metrics" ? styles.viewTab_active : ""}`}
											onClick={() => setActiveView("metrics")}
										>
											Métricas globales
										</button>
									</div>
								</div>
								<p className={styles.header__description}>
									{isMetricsView
										? "Totales históricos persistidos y acumulados de la ejecución actual."
										: "Métricas macroeconómicas y volumen en tiempo real (24h)."}
								</p>
							</div>
						</div>
						{activeView === "trends" && data && !hasNoTransactions && (
							<div className={styles.header__metrics}>
								<MarketMacroMetrics
									totalTradedCredits={data.totalTradedCredits}
									totalTradedTokens={data.totalTradedTokens}
									totalTransactions={data.totalTransactions}
								/>
							</div>
						)}
					</header>

					{activeView === "trends" && (
						<div
							id="market-view-panel-trends"
							role="tabpanel"
							aria-labelledby="market-view-tab-trends"
							className={styles.panel}
						>
							{isLoading && !data && <MarketTrendsSkeleton />}

							{isError && !data && (
								<div
									className={styles.errorState}
									role="alert"
									aria-live="assertive"
								>
									<div className={styles.errorIconTile}>
										<TriangleAlert
											className={styles.errorIcon}
											aria-hidden="true"
										/>
									</div>
									<h3 className={styles.errorTitle}>
										Error al cargar tendencias del mercado
									</h3>
									<p className={styles.errorDescription}>
										No fue posible obtener los datos de sentimiento y
										transacciones en tiempo real. Por favor, verifica tu
										conexión o reintenta la consulta.
									</p>
									<Button
										variant="primary"
										onClick={() => void refetch()}
										className={styles.retryButton}
									>
										Reintentar consulta
									</Button>
								</div>
							)}

							{hasNoTransactions && <MarketTrendsEmptyState />}

							{data && !hasNoTransactions && (
								<>
									{/* Fila 2: Análisis Triple (Sentimiento Colectivo | Demanda Táctica | Flujo por Liga) */}
									<section
										className={styles.chartsRow}
										aria-label="Sentimiento de mercado, demanda táctica y flujo por competencia"
									>
										<div className={styles.chartCol}>
											<MarketSentimentGauge
												buyPercentage={data.buyTransactionsPercentage}
												sellPercentage={data.sellTransactionsPercentage}
												bias={data.marketBias}
											/>
										</div>
										<div className={styles.chartCol}>
											<MarketPositionalDemandChart
												topHotPlayers={data.topHotPlayers}
												playerMap={playerMap}
											/>
										</div>
										<div className={styles.chartCol}>
											<MarketLeagueDemandChart
												topHotPlayers={data.topHotPlayers}
												playerMap={playerMap}
											/>
										</div>
									</section>

									{/* Fila 3: Tablas de Activos y Mercado (Activos en Tendencia | Mayores Cotizaciones) */}
									<section
										className={styles.tablesRow}
										aria-label="Activos en tendencia y mayores cotizaciones del mercado"
									>
										<div className={styles.hotAssetsCol}>
											<MarketHotAssets
												topHotPlayers={data.topHotPlayers}
												totalTradedTokens={data.totalTradedTokens}
												playerMap={playerMap}
												quotesByPlayerId={quotesQuery.quotesByPlayerId}
												onBuyClick={buyModal.openBuyModal}
											/>
										</div>
										<div className={styles.topValuedCol}>
											<MarketTopValuedPlayers
												playerMap={playerMap}
												quotesByPlayerId={quotesQuery.quotesByPlayerId}
												onBuyClick={buyModal.openBuyModal}
											/>
										</div>
									</section>
								</>
							)}
						</div>
					)}

					{activeView === "metrics" && (
						<div
							id="market-view-panel-metrics"
							role="tabpanel"
							aria-labelledby="market-view-tab-metrics"
							className={styles.panel}
						>
							<MarketBusinessMetricsPanel
								historical={{
									data: historicalMetricsQuery.data,
									isLoading: historicalMetricsQuery.isLoading,
									isFetching: historicalMetricsQuery.isFetching,
									isError: historicalMetricsQuery.isError,
									onRetry: () => void historicalMetricsQuery.refetch(),
								}}
								current={{
									data: currentMetricsQuery.data,
									isLoading: currentMetricsQuery.isLoading,
									isFetching: currentMetricsQuery.isFetching,
									isError: currentMetricsQuery.isError,
									onRetry: () => void currentMetricsQuery.refetch(),
								}}
								onRefreshAll={handleRefreshBusinessMetrics}
							/>
						</div>
					)}
				</main>

				<BuyTokenModal
					isOpen={buyModal.isModalOpen}
					player={buyModal.selectedPlayer}
					quote={buyModal.selectedQuote}
					confirmationBlockReason={buyModal.confirmationBlockReason}
					estimation={buyModal.estimation}
					formRegister={buyModal.formRegister}
					formError={buyModal.formError}
					quantity={buyModal.quantity}
					onQuantityChange={buyModal.onQuantityChange}
					isBusy={buyModal.isBusy}
					canConfirm={buyModal.canConfirm}
					isSuccess={buyModal.isSuccess}
					purchaseResult={buyModal.purchaseResult}
					errorMessage={buyModal.errorMessage}
					onClose={buyModal.closeBuyModal}
					onConfirm={buyModal.handleConfirmBuy}
					triggerRef={buyModal.triggerRef}
					initialFocusRef={buyModal.initialFocusRef}
				/>
			</div>
		</PageLayout>
	);
}
