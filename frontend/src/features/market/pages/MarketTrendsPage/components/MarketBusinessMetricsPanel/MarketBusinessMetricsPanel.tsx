import type { ReactNode } from "react";
import type { BusinessMetrics } from "@/features/market/types";
import { Button, TokenSymbol } from "@/shared/components";
import {
	Activity,
	CircleX,
	Clock,
	Coins,
	Database,
	Package,
	RotateCw,
	ShoppingCart,
	Tag,
	TriangleAlert,
} from "@/shared/icons";
import styles from "./MarketBusinessMetricsPanel.module.scss";

interface ScopeQueryState {
	data: BusinessMetrics | undefined;
	isLoading: boolean;
	isFetching: boolean;
	isError: boolean;
	onRetry: () => void;
}

interface Props {
	historical: ScopeQueryState;
	current: ScopeQueryState;
	onRefreshAll: () => void;
}

type KpiTone = "gain" | "investment" | "loss" | "highlight" | "caution";

interface ScopeMeta {
	id: string;
	tone: "historical" | "current";
	title: string;
	subtitle: string;
	badge: string;
	footnote: string;
	icon: typeof Database;
}

const SCOPE_ICON_CLASSES = {
	historical: styles.marketBusinessMetricsPanel__scopeIconTile_historical,
	current: styles.marketBusinessMetricsPanel__scopeIconTile_current,
} as const;

const KPI_ITEM_TONE_CLASSES: Record<KpiTone, string> = {
	gain: styles.marketBusinessMetricsPanel__kpiItem_gain,
	investment: styles.marketBusinessMetricsPanel__kpiItem_investment,
	loss: styles.marketBusinessMetricsPanel__kpiItem_loss,
	highlight: styles.marketBusinessMetricsPanel__kpiItem_highlight,
	caution: styles.marketBusinessMetricsPanel__kpiItem_caution,
};

const KPI_ICON_TONE_CLASSES: Record<KpiTone, string> = {
	gain: styles.marketBusinessMetricsPanel__kpiIconTile_gain,
	investment: styles.marketBusinessMetricsPanel__kpiIconTile_investment,
	loss: styles.marketBusinessMetricsPanel__kpiIconTile_loss,
	highlight: styles.marketBusinessMetricsPanel__kpiIconTile_highlight,
	caution: styles.marketBusinessMetricsPanel__kpiIconTile_caution,
};

const HISTORICAL_META: ScopeMeta = {
	id: "business-metrics-historical",
	tone: "historical",
	title: "Totales Históricos",
	subtitle: "Actividad acumulada persistida en base de datos.",
	badge: "GET /api/business-metrics/historical",
	footnote:
		"Incluye operaciones completadas y publicaciones canceladas persistidas hasta el instante de consulta.",
	icon: Database,
};

const CURRENT_META: ScopeMeta = {
	id: "business-metrics-current",
	tone: "current",
	title: "Ejecución Actual",
	subtitle: "Contadores Micrometer desde el último arranque del servidor.",
	badge: "GET /api/business-metrics/current",
	footnote:
		"Refleja solo operaciones completadas en el proceso activo; se reinicia al reiniciar el servidor y no reemplaza los totales históricos.",
	icon: Activity,
};

function formatQueriedAt(isoTimestamp: string): string {
	const parsed = new Date(isoTimestamp);
	if (Number.isNaN(parsed.getTime())) {
		return isoTimestamp;
	}
	return parsed.toLocaleString("es-AR", {
		dateStyle: "short",
		timeStyle: "medium",
	});
}

function formatCredits(value: number): string {
	return value.toLocaleString("es-AR", {
		minimumFractionDigits: 2,
		maximumFractionDigits: 2,
	});
}

function formatInteger(value: number): string {
	return value.toLocaleString("es-AR", {
		maximumFractionDigits: 0,
	});
}

function formatTokens(value: number): string {
	return value.toLocaleString("es-AR", {
		maximumFractionDigits: 2,
	});
}

function renderScopeSection(meta: ScopeMeta, state: ScopeQueryState) {
	const Icon = meta.icon;
	const metrics = state.data;
	const averageTicket =
		metrics && metrics.totalOperations > 0
			? metrics.creditsTraded / metrics.totalOperations
			: 0;
	const buyShare =
		metrics && metrics.totalOperations > 0
			? (metrics.purchases / metrics.totalOperations) * 100
			: 0;
	const sellShare =
		metrics && metrics.totalOperations > 0
			? (metrics.sales / metrics.totalOperations) * 100
			: 0;

	const kpiItems: Array<{
		key: string;
		label: string;
		value: string;
		unit?: ReactNode;
		detail: string;
		icon: typeof Coins;
		tone: KpiTone;
		wide?: boolean;
	}> = metrics
		? [
				{
					key: "purchases",
					label: "Compras",
					value: formatInteger(metrics.purchases),
					unit: "ops",
					detail: "Operaciones con comprador usuario (oficial y P2P)",
					icon: ShoppingCart,
					tone: "gain",
				},
				{
					key: "sales",
					label: "Ventas oficiales",
					value: formatInteger(metrics.sales),
					unit: "ops",
					detail: "Recompras oficiales del sistema a usuarios",
					icon: Tag,
					tone: "investment",
				},
				{
					key: "cancelledListings",
					label: "Publicaciones canceladas",
					value: formatInteger(metrics.cancelledListings),
					unit: "órdenes",
					detail: "Estado CANCELLED (no incluye vencidas)",
					icon: CircleX,
					tone: "loss",
				},
				{
					key: "tokensTransferred",
					label: "Tokens transferidos",
					value: formatTokens(metrics.tokensTransferred),
					unit: <TokenSymbol size="sm" />,
					detail: "Volumen acumulado por registro financiero",
					icon: Package,
					tone: "highlight",
				},
				{
					key: "creditsTraded",
					label: "Créditos negociados",
					value: formatCredits(metrics.creditsTraded),
					unit: "₵",
					detail: `${formatInteger(metrics.creditsTradedInCents)} centésimas de crédito`,
					icon: Coins,
					tone: "caution",
					wide: true,
				},
			]
		: [];

	return (
		<section
			aria-labelledby={`${meta.id}-title`}
			className={styles.marketBusinessMetricsPanel__scopeCard}
		>
			<header className={styles.marketBusinessMetricsPanel__scopeHeader}>
				<div className={styles.marketBusinessMetricsPanel__scopeTitleGroup}>
					<span
						aria-hidden="true"
						className={`${styles.marketBusinessMetricsPanel__scopeIconTile} ${SCOPE_ICON_CLASSES[meta.tone]}`}
					>
						<Icon size={20} />
					</span>
					<div className={styles.marketBusinessMetricsPanel__scopeTitleText}>
						<h2
							id={`${meta.id}-title`}
							className={styles.marketBusinessMetricsPanel__scopeTitle}
						>
							{meta.title}
						</h2>
						<p className={styles.marketBusinessMetricsPanel__scopeSubtitle}>
							{meta.subtitle}
						</p>
					</div>
				</div>
				<span className={styles.marketBusinessMetricsPanel__scopeBadge}>
					{meta.badge}
				</span>
			</header>

			{state.isLoading && !metrics && (
				<div
					role="status"
					aria-busy="true"
					aria-label={`Cargando ${meta.title.toLowerCase()}`}
					className={styles.marketBusinessMetricsPanel__status}
				>
					Cargando métricas...
				</div>
			)}

			{state.isError && !metrics && (
				<div
					role="alert"
					className={styles.marketBusinessMetricsPanel__scopeError}
				>
					<TriangleAlert aria-hidden="true" size={20} />
					<p>No fue posible obtener {meta.title.toLowerCase()}.</p>
					<Button variant="secondary" onClick={state.onRetry}>
						Reintentar
					</Button>
				</div>
			)}

			{metrics && (
				<>
					<div className={styles.marketBusinessMetricsPanel__scopeTimestamp}>
						<Clock aria-hidden="true" size={14} />
						<span>Última consulta: {formatQueriedAt(metrics.queriedAt)}</span>
					</div>

					<ul
						aria-label={`Indicadores de ${meta.title.toLowerCase()}`}
						className={styles.marketBusinessMetricsPanel__kpiList}
					>
						{kpiItems.map(
							({
								key,
								label,
								value,
								unit,
								detail,
								icon: ItemIcon,
								tone,
								wide,
							}) => (
								<li
									key={key}
									className={`${styles.marketBusinessMetricsPanel__kpiItem} ${KPI_ITEM_TONE_CLASSES[tone]} ${wide ? styles.marketBusinessMetricsPanel__kpiItem_wide : ""}`}
								>
									<span
										aria-hidden="true"
										className={`${styles.marketBusinessMetricsPanel__kpiIconTile} ${KPI_ICON_TONE_CLASSES[tone]}`}
									>
										<ItemIcon size={18} />
									</span>
									<div className={styles.marketBusinessMetricsPanel__kpiBody}>
										<span
											className={styles.marketBusinessMetricsPanel__kpiLabel}
										>
											{label}
										</span>
										<strong
											className={styles.marketBusinessMetricsPanel__kpiValue}
										>
											<span>{value}</span>
											{unit && (
												<span
													className={styles.marketBusinessMetricsPanel__kpiUnit}
												>
													{unit}
												</span>
											)}
										</strong>
										<span
											className={styles.marketBusinessMetricsPanel__kpiDetail}
										>
											{detail}
										</span>
									</div>
								</li>
							),
						)}
					</ul>

					<dl
						aria-label={`Resumen derivado de ${meta.title.toLowerCase()}`}
						className={styles.marketBusinessMetricsPanel__summary}
					>
						<div className={styles.marketBusinessMetricsPanel__summaryItem}>
							<dt className={styles.marketBusinessMetricsPanel__summaryTerm}>
								Operaciones financieras
							</dt>
							<dd className={styles.marketBusinessMetricsPanel__summaryValue}>
								{formatInteger(metrics.totalOperations)}
							</dd>
						</div>
						<div className={styles.marketBusinessMetricsPanel__summaryItem}>
							<dt className={styles.marketBusinessMetricsPanel__summaryTerm}>
								Ticket promedio
							</dt>
							<dd className={styles.marketBusinessMetricsPanel__summaryValue}>
								{formatCredits(averageTicket)} ₵
							</dd>
						</div>
						<div className={styles.marketBusinessMetricsPanel__summaryItem}>
							<dt className={styles.marketBusinessMetricsPanel__summaryTerm}>
								Distribución compra / venta
							</dt>
							<dd className={styles.marketBusinessMetricsPanel__summaryValue}>
								{metrics.totalOperations > 0
									? `${buyShare.toFixed(1)}% / ${sellShare.toFixed(1)}%`
									: "Sin operaciones"}
							</dd>
						</div>
					</dl>

					<p className={styles.marketBusinessMetricsPanel__footnote}>
						{meta.footnote}
					</p>
				</>
			)}
		</section>
	);
}

export default function MarketBusinessMetricsPanel({
	historical,
	current,
	onRefreshAll,
}: Props) {
	const isAnyFetching = historical.isFetching || current.isFetching;

	return (
		<div className={styles.marketBusinessMetricsPanel}>
			<div className={styles.marketBusinessMetricsPanel__toolbar}>
				<div className={styles.marketBusinessMetricsPanel__toolbarInfo}>
					<p className={styles.marketBusinessMetricsPanel__toolbarDescription}>
						Agregados globales de negocio sin datos personales ni desglose por
						usuario o jugador.
					</p>
				</div>
				<div className={styles.marketBusinessMetricsPanel__toolbarActions}>
					<Button
						variant="secondary"
						onClick={onRefreshAll}
						disabled={isAnyFetching}
						aria-label="Actualizar métricas de negocio"
						className={styles.marketBusinessMetricsPanel__refreshButton}
					>
						<RotateCw
							aria-hidden="true"
							size={14}
							className={`${styles.marketBusinessMetricsPanel__refreshIcon} ${isAnyFetching ? styles.marketBusinessMetricsPanel__refreshIcon_spinning : ""}`}
						/>
						<span>{isAnyFetching ? "Actualizando..." : "Actualizar"}</span>
					</Button>
				</div>
			</div>

			<div className={styles.marketBusinessMetricsPanel__columns}>
				{renderScopeSection(HISTORICAL_META, historical)}
				{renderScopeSection(CURRENT_META, current)}
			</div>
		</div>
	);
}
