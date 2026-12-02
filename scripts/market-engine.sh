#!/usr/bin/env bash

set -euo pipefail

# =============================================================================
# MOTOR AUTÓNOMO DE MERCADO CONTINUO (FOOTBALL MARKET ENGINE)
# =============================================================================
# Simula el ecosistema completo del mercado de fútbol en tiempo real:
#   1. Cuota objetivo: EXACTAMENTE 10 TRANSACCIONES CONFIRMADAS cada 3 minutos.
#   2. Compras primarias en Mercado Oficial al Superusuario (1 a 10 tokens aleatorios).
#   3. Diversificación táctica balanceada por Ligas y Posiciones (Donut Chart).
#   4. Generación de presión y volumen sobre "Hot Players" (Tendencias y Ticker).
#   5. Profundidad controlada en Mercado P2P (entre TARGET_ACTIVE_P2P y MAX_ACTIVE_P2P).
#   6. Precios P2P dinámicos dentro de la banda contractual 80%–120% (Best Deals).
#   7. Compras cruzadas P2P con verificación de saldo entre bots y usuarios reales.
#   8. Cancelaciones controladas de órdenes antiguas (alimenta SPEC-030 y evita bloat).
#   9. Liquidación inmediata oficial / Buyback con comisión oficial vigente (SPEC-026).
#  10. Recálculo dinámico de cotizaciones controlado (MÁXIMO 4 AL DÍA: 00, 06, 12, 18).
#  11. Auto-recuperación de liquidez e inventario paginando /api/portfolio/me.
#  12. Impresión en vivo detallada (jugador, club, posición, precios, carteras).
#  13. Auto-rotación y protección de logs (< 10 MB).
#  14. Gestión de demonio en segundo plano (start / stop / status / restart).
#
# Comandos de servicio:
#   ./scripts/market-engine.sh start             # Inicia como demonio en segundo plano
#   ./scripts/market-engine.sh status            # Estado del motor, PID y métricas
#   ./scripts/market-engine.sh stop              # Detiene el demonio ordenadamente
#   ./scripts/market-engine.sh restart           # Reinicia el motor en segundo plano
#
# Modos de ejecución directa (interactivos):
#   ./scripts/market-engine.sh                   # Bucle interactivo (10 transacciones cada 180s)
#   ./scripts/market-engine.sh --once            # Ejecuta 1 ciclo de 10 transacciones y sale
#   ./scripts/market-engine.sh --inject-p2p [N]  # Inyecta N ofertas P2P de inmediato y sale
#   ./scripts/market-engine.sh --fast            # Modo demo rápido (10 transacciones cada 20s)
#   ./scripts/market-engine.sh --burst           # Ráfaga inicial inmediata + bucle normal
#   ./scripts/market-engine.sh --interval 60     # Intervalo personalizado en segundos
#   ./scripts/market-engine.sh -t 15             # Cambia el objetivo a 15 transacciones por ciclo
# =============================================================================

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PID_FILE="$SCRIPT_DIR/market-engine.pid"
LOG_FILE="${MARKET_ENGINE_LOG:-$SCRIPT_DIR/market-engine.log}"
API_BASE_URL="${API_BASE_URL:-http://localhost:8080}"
DB_CONTAINER="${DB_CONTAINER:-football-market-postgres}"
CURL_CONNECT_TIMEOUT="${CURL_CONNECT_TIMEOUT:-5}"
CURL_MAX_TIME="${CURL_MAX_TIME:-25}"

# Parámetros operativos predeterminados
MODE="loop"
INTERVAL_SECONDS=180          # 3 minutos por defecto
TARGET_TRADES_PER_CYCLE=10    # EXACTAMENTE 10 transacciones confirmadas por ciclo
BURST_INITIAL_ROUNDS=0
TOTAL_ROUNDS=0                # 0 = infinito en modo loop
MIN_OFFICIAL_QTY=1            # Mínimo 1 token en mercado oficial (contrato: 1–100)
MAX_OFFICIAL_QTY=10           # Máximo 10 tokens en mercado oficial
MIN_P2P_QTY=1
MAX_P2P_QTY=5
BOT_COUNT=8
WITH_REAL_USERS=true
RECALCULATE_QUOTES=true
FORCE_RECALC_EVERY_CYCLE=false
DAEMON_ACTION=""
TARGET_ACTIVE_P2P=16          # Piso mínimo de órdenes activas en el libro P2P
MAX_ACTIVE_P2P=60             # Techo blando para evitar inflación infinita del libro P2P
INJECT_P2P_COUNT=16           # Cantidad por defecto para --inject-p2p
SELLS_RATIO_MIN=40            # Porcentaje mínimo de ventas en variación aleatoria (40%)
SELLS_RATIO_MAX=60            # Porcentaje máximo de ventas en variación aleatoria (60%)
FIXED_SELLS_RATIO=""          # Opcional: fijar porcentaje de ventas con --sells-ratio
MIN_LIQUIDITY_CREDITS=80      # Umbral en créditos enteros (₵80.00) para inyectar liquidez
LIQUIDITY_TOPUP_CENTS=25000   # Inyección en centésimas (+₵250.00)

# Métricas acumuladas y contadores globales
CYCLE_VOLUME=0
CYCLE_TRADES=0
COUNT_OFFICIAL_BUYS=0
COUNT_OFFICIAL_SELLS=0
COUNT_P2P_TRADES=0
COUNT_P2P_LISTINGS=0
COUNT_P2P_CANCELS=0
LAST_USER_ID=""

# Credenciales de usuarios reales
YOEL_EMAIL="${YOEL_EMAIL:-yoel@gmail.com}"
YOEL_PASSWORD="${YOEL_PASSWORD:-12345678}"

NICOLAS_EMAIL="${NICOLAS_EMAIL:-nicolas@gmail.com}"
NICOLAS_PASSWORD="${NICOLAS_PASSWORD:-12345678}"

# Credenciales de traders bot
BOT_PASSWORD="${BOT_PASSWORD:-EngineTrader2026!}"

# Paleta de colores para consola interactiva
if [[ -t 1 ]]; then
  CLR_RESET="\033[0m"
  CLR_BOLD="\033[1m"
  CLR_DIM="\033[2m"
  CLR_CYAN="\033[36m"
  CLR_GREEN="\033[32m"
  CLR_YELLOW="\033[33m"
  CLR_RED="\033[31m"
  CLR_MAGENTA="\033[35m"
else
  CLR_RESET=""
  CLR_BOLD=""
  CLR_DIM=""
  CLR_CYAN=""
  CLR_GREEN=""
  CLR_YELLOW=""
  CLR_RED=""
  CLR_MAGENTA=""
fi

# -----------------------------------------------------------------------------
# Parseo de argumentos de línea de comandos y comandos de servicio
# -----------------------------------------------------------------------------
while [[ $# -gt 0 ]]; do
  case "$1" in
    start|stop|status|restart)
      DAEMON_ACTION="$1"
      shift
      ;;
    --once)
      MODE="once"
      shift
      ;;
    --inject-p2p)
      MODE="inject_p2p"
      if [[ -n "${2:-}" && "$2" =~ ^[0-9]+$ ]]; then
        INJECT_P2P_COUNT="$2"
        shift 2
      else
        INJECT_P2P_COUNT=16
        shift
      fi
      ;;
    --loop)
      MODE="loop"
      shift
      ;;
    --fast|--demo)
      INTERVAL_SECONDS=20
      shift
      ;;
    --burst)
      BURST_INITIAL_ROUNDS=3
      shift
      ;;
    --interval)
      INTERVAL_SECONDS="$2"
      shift 2
      ;;
    -t|--trades-per-cycle)
      TARGET_TRADES_PER_CYCLE="$2"
      shift 2
      ;;
    --rounds)
      MODE="rounds"
      TOTAL_ROUNDS="$2"
      shift 2
      ;;
    --min-official-qty)
      MIN_OFFICIAL_QTY="$2"
      shift 2
      ;;
    --max-official-qty)
      MAX_OFFICIAL_QTY="$2"
      shift 2
      ;;
    --target-p2p)
      TARGET_ACTIVE_P2P="$2"
      shift 2
      ;;
    --max-p2p)
      MAX_ACTIVE_P2P="$2"
      shift 2
      ;;
    --pool-size)
      BOT_COUNT="$2"
      shift 2
      ;;
    --only-bots)
      WITH_REAL_USERS=false
      shift
      ;;
    --with-real-users)
      WITH_REAL_USERS=true
      shift
      ;;
    --no-recalc)
      RECALCULATE_QUOTES=false
      shift
      ;;
    --with-recalc)
      RECALCULATE_QUOTES=true
      shift
      ;;
    --force-recalc)
      FORCE_RECALC_EVERY_CYCLE=true
      shift
      ;;
    --sells-ratio)
      FIXED_SELLS_RATIO="$2"
      shift 2
      ;;
    -h|--help)
      echo -e "${CLR_BOLD}Uso de Football Market Engine:${CLR_RESET}"
      echo "  $0 [start | stop | status | restart]"
      echo "  $0 [--once | --loop | --fast | --burst] [--interval SEG] [--rounds N]"
      echo "  $0 [--inject-p2p [N]]                        # Inyecta N ofertas P2P de inmediato y sale"
      echo "  $0 [-t 10 | --trades-per-cycle 10] [--min-official-qty 1] [--max-official-qty 10]"
      echo "  $0 [--sells-ratio 50]                        # Fija % de ventas (por defecto varía aleatorio 40-60%)"
      echo "  $0 [--target-p2p 16] [--max-p2p 60] [--pool-size 8] [--only-bots | --with-real-users]"
      echo "  $0 [--no-recalc | --with-recalc | --force-recalc]"
      exit 0
      ;;
    *)
      echo "Opción o comando desconocido: $1" >&2
      exit 1
      ;;
  esac
done

# Validar rangos contractuales de cantidad (1–100 en API)
if (( MIN_OFFICIAL_QTY < 1 )); then MIN_OFFICIAL_QTY=1; fi
if (( MAX_OFFICIAL_QTY > 100 )); then MAX_OFFICIAL_QTY=100; fi
if (( MAX_OFFICIAL_QTY < MIN_OFFICIAL_QTY )); then MAX_OFFICIAL_QTY=$MIN_OFFICIAL_QTY; fi
if (( MAX_ACTIVE_P2P < TARGET_ACTIVE_P2P )); then MAX_ACTIVE_P2P=$TARGET_ACTIVE_P2P; fi

# -----------------------------------------------------------------------------
# Gestión de comandos de servicio (start, stop, status, restart)
# -----------------------------------------------------------------------------
get_daemon_pid() {
  if [[ -f "$PID_FILE" ]]; then
    local pid
    pid="$(cat "$PID_FILE" 2>/dev/null || echo "")"
    if [[ -n "$pid" ]] && kill -0 "$pid" 2>/dev/null; then
      echo "$pid"
      return 0
    fi
  fi
  return 1
}

if [[ -n "$DAEMON_ACTION" ]]; then
  case "$DAEMON_ACTION" in
    start)
      if pid=$(get_daemon_pid); then
        echo -e "${CLR_YELLOW}El motor ya está corriendo en segundo plano (PID: $pid).${CLR_RESET}"
        exit 0
      fi
      echo -e "${CLR_CYAN}Iniciando Market Engine en segundo plano ($TARGET_TRADES_PER_CYCLE transacciones cada ${INTERVAL_SECONDS}s)...${CLR_RESET}"
      daemon_args=(
        --loop
        --interval "$INTERVAL_SECONDS"
        -t "$TARGET_TRADES_PER_CYCLE"
        --target-p2p "$TARGET_ACTIVE_P2P"
        --max-p2p "$MAX_ACTIVE_P2P"
        --pool-size "$BOT_COUNT"
      )
      [[ "$WITH_REAL_USERS" == "true" ]] && daemon_args+=(--with-real-users) || daemon_args+=(--only-bots)
      [[ "$RECALCULATE_QUOTES" == "true" ]] && daemon_args+=(--with-recalc) || daemon_args+=(--no-recalc)
      [[ "$FORCE_RECALC_EVERY_CYCLE" == "true" ]] && daemon_args+=(--force-recalc)
      [[ -n "$FIXED_SELLS_RATIO" ]] && daemon_args+=(--sells-ratio "$FIXED_SELLS_RATIO")

      nohup "$0" "${daemon_args[@]}" >> "$LOG_FILE" 2>&1 &
      NEW_PID=$!
      echo "$NEW_PID" > "$PID_FILE"
      sleep 1
      if kill -0 "$NEW_PID" 2>/dev/null; then
        echo -e "${CLR_GREEN}✔ Market Engine iniciado exitosamente con PID $NEW_PID.${CLR_RESET}"
        echo "  - Objetivo: $TARGET_TRADES_PER_CYCLE transacciones cada ${INTERVAL_SECONDS} segundos."
        echo "  - Registro de actividad: $LOG_FILE"
        echo "  - Monitorea con: $0 status"
      else
        echo -e "${CLR_RED}✖ Falló el arranque en segundo plano. Revisa $LOG_FILE.${CLR_RESET}" >&2
        rm -f "$PID_FILE"
        exit 1
      fi
      exit 0
      ;;
    stop)
      if pid=$(get_daemon_pid); then
        echo -e "${CLR_YELLOW}Deteniendo Market Engine (PID: $pid)...${CLR_RESET}"
        kill "$pid" 2>/dev/null || true
        for _ in {1..10}; do
          if ! kill -0 "$pid" 2>/dev/null; then break; fi
          sleep 0.5
        done
        kill -9 "$pid" 2>/dev/null || true
        rm -f "$PID_FILE"
        echo -e "${CLR_GREEN}✔ Market Engine detenido.${CLR_RESET}"
      else
        echo "Market Engine no se encuentra en ejecución."
        rm -f "$PID_FILE"
      fi
      exit 0
      ;;
    restart)
      "$0" stop
      sleep 1
      "$0" start
      exit 0
      ;;
    status)
      echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"
      echo -e "${CLR_BOLD}               ESTADO DEL MOTOR DE MERCADO (MARKET ENGINE)                    ${CLR_RESET}"
      echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"
      if pid=$(get_daemon_pid); then
        echo -e "  Estado: ${CLR_GREEN}ACTIVO (Corriendo en segundo plano)${CLR_RESET}"
        echo -e "  PID: ${CLR_BOLD}$pid${CLR_RESET}"
      else
        echo -e "  Estado: ${CLR_DIM}INACTIVO (No está corriendo en segundo plano)${CLR_RESET}"
      fi
      echo -e "  Cuota objetivo: ${CLR_BOLD}$TARGET_TRADES_PER_CYCLE transacciones por ciclo${CLR_RESET}"
      echo -e "  Log: $LOG_FILE"
      if [[ -f "$LOG_FILE" ]]; then
        echo -e "\n${CLR_CYAN}Últimas 12 líneas de actividad:${CLR_RESET}"
        tail -n 12 "$LOG_FILE" | sed 's/^/    /'
      fi
      echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"
      exit 0
      ;;
  esac
fi

# -----------------------------------------------------------------------------
# Inicialización y validaciones del entorno interactivo
# -----------------------------------------------------------------------------
for dep in curl jq awk shuf; do
  if ! command -v "$dep" >/dev/null 2>&1; then
    echo "Error: $dep es obligatorio para ejecutar este script." >&2
    exit 1
  fi
done

RESPONSE_BODY="$(mktemp)"
trap 'rm -f "$RESPONSE_BODY"' EXIT

request() {
  local method="$1"
  local url="$2"
  local token="${3:-}"
  local body="${4:-}"
  local args=(
    -sS
    --connect-timeout "$CURL_CONNECT_TIMEOUT"
    --max-time "$CURL_MAX_TIME"
    -o "$RESPONSE_BODY"
    -w '%{http_code}'
    -X "$method"
    "$url"
  )

  [[ -z "$token" ]] || args+=(-H "Authorization: Bearer $token")
  [[ -z "$body" ]] || args+=(-H 'Content-Type: application/json' -d "$body")
  HTTP_STATUS="$(curl "${args[@]}" 2>/dev/null || echo "000")"
}

url_encode() {
  jq -rn --arg v "$1" '$v | @uri'
}

format_currency() {
  local cents="${1:-0}"
  if [[ ! "$cents" =~ ^-?[0-9]+$ ]]; then
    echo "N/D"
    return 0
  fi
  LC_ALL=C awk -v c="$cents" 'BEGIN {
    if (c < 0) {
      printf "-₵%.2f", (-c)/100
    } else {
      printf "₵%.2f", c/100
    }
  }'
}

rotate_logs_if_needed() {
  if [[ -f "$LOG_FILE" ]]; then
    local size_bytes
    size_bytes=$(stat -c%s "$LOG_FILE" 2>/dev/null || echo 0)
    if (( size_bytes > 10485760 )); then # > 10 MB
      mv "$LOG_FILE" "${LOG_FILE}.$(date +%Y%m%d%H%M).bak"
      touch "$LOG_FILE"
      echo "[LOG ROTATION] Log rotado exitosamente tras superar 10 MB."
    fi
  fi
}

check_backend_ready() {
  request GET "$API_BASE_URL/actuator/health"
  [[ "$HTTP_STATUS" == "200" ]]
}

wait_for_backend() {
  while ! check_backend_ready; do
    echo -e "${CLR_YELLOW}[ESPERA] Backend no disponible en $API_BASE_URL (HTTP $HTTP_STATUS). Reintentando en 5s...${CLR_RESET}"
    sleep 5
  done
}

is_db_container_running() {
  command -v docker >/dev/null 2>&1 \
    && docker ps --filter "name=$DB_CONTAINER" --filter "status=running" --format "{{.Names}}" 2>/dev/null | grep -qx "$DB_CONTAINER"
}

# -----------------------------------------------------------------------------
# Caché en memoria de Jugadores y Usuarios para salida enriquecida en vivo
# -----------------------------------------------------------------------------
declare -A PLAYER_NAMES=()
declare -A PLAYER_TEAMS=()
declare -A PLAYER_POSITIONS=()
declare -A USER_NAMES=(
  [1]="Superusuario (Casa)"
)

load_cache_data() {
  if is_db_container_running; then
    local p_id p_name p_team p_pos
    while IFS='|' read -r p_id p_name p_team p_pos; do
      [[ -z "$p_id" ]] && continue
      PLAYER_NAMES["$p_id"]="$p_name"
      PLAYER_TEAMS["$p_id"]="${p_team:-Club Independiente}"
      PLAYER_POSITIONS["$p_id"]="${p_pos:-Midfield}"
    done < <(docker exec -i "$DB_CONTAINER" psql -U postgres -d football_market_dev -t -A -F'|' -c "
      SELECT p.id, p.name, COALESCE(t.name, 'Club Independiente'), p.position
      FROM players p
      LEFT JOIN teams t ON t.id = p.team_id;
    " 2>/dev/null || true)

    local u_id u_name u_email u_role
    while IFS='|' read -r u_id u_name u_email u_role; do
      [[ -z "$u_id" ]] && continue
      if [[ "$u_role" == "SUPERUSER" || "$u_id" == "1" ]]; then
        USER_NAMES["$u_id"]="Superusuario (Casa)"
      elif [[ "$u_email" == "$YOEL_EMAIL" ]]; then
        USER_NAMES["$u_id"]="Yoel ($u_email)"
      elif [[ "$u_email" == "$NICOLAS_EMAIL" ]]; then
        USER_NAMES["$u_id"]="Nicolas ($u_email)"
      elif [[ "$u_name" =~ ^eng_bot_([0-9]+)$ ]]; then
        USER_NAMES["$u_id"]="Bot #${BASH_REMATCH[1]}"
      else
        USER_NAMES["$u_id"]="$u_name"
      fi
    done < <(docker exec -i "$DB_CONTAINER" psql -U postgres -d football_market_dev -t -A -F'|' -c "
      SELECT id, username, email, role FROM users;
    " 2>/dev/null || true)
  fi
}

get_player_details() {
  local p_id="$1"
  local token="${2:-}"

  if [[ -n "${PLAYER_NAMES[$p_id]:-}" ]]; then
    echo "${PLAYER_NAMES[$p_id]}|${PLAYER_TEAMS[$p_id]}|${PLAYER_POSITIONS[$p_id]}"
    return 0
  fi

  if [[ -n "$token" ]]; then
    request GET "$API_BASE_URL/api/players/$p_id" "$token"
    if [[ "$HTTP_STATUS" == "200" ]]; then
      local name team pos
      name="$(jq -r '.name // empty' "$RESPONSE_BODY" 2>/dev/null || true)"
      team="$(jq -r '.teamName // "Club Independiente"' "$RESPONSE_BODY" 2>/dev/null || echo "Club Independiente")"
      pos="$(jq -r '.position // "Midfield"' "$RESPONSE_BODY" 2>/dev/null || echo "Midfield")"
      if [[ -n "$name" ]]; then
        PLAYER_NAMES["$p_id"]="$name"
        PLAYER_TEAMS["$p_id"]="$team"
        PLAYER_POSITIONS["$p_id"]="$pos"
        echo "$name|$team|$pos"
        return 0
      fi
    fi
  fi
  echo "Jugador #$p_id|Club Independiente|Posición"
}

get_user_label() {
  local u_id="$1"
  if [[ -n "${USER_NAMES[$u_id]:-}" ]]; then
    echo "${USER_NAMES[$u_id]}"
  else
    echo "Usuario #$u_id"
  fi
}

# -----------------------------------------------------------------------------
# Autenticación, identidad, liquidez y consulta paginada de cartera
# -----------------------------------------------------------------------------
login_user() {
  local email="$1"
  local password="$2"
  local body
  body="$(jq -n --arg e "$email" --arg p "$password" '{email: $e, password: $p}')"
  request POST "$API_BASE_URL/api/auth/login" '' "$body"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    jq -er '.token' "$RESPONSE_BODY" 2>/dev/null || echo ""
  else
    echo ""
  fi
}

register_or_login() {
  local username="$1"
  local email="$2"
  local password="$3"

  # Intentar login primero para evitar registros redundantes (409 + BCrypt) en cada ciclo
  local token
  token="$(login_user "$email" "$password")"
  if [[ -n "$token" ]]; then
    echo "$token"
    return 0
  fi

  local reg_body
  reg_body="$(jq -n --arg u "$username" --arg e "$email" --arg p "$password" \
    '{username: $u, email: $e, password: $p}')"
  request POST "$API_BASE_URL/api/auth/register" '' "$reg_body"

  login_user "$email" "$password"
}

get_or_create_bot() {
  local idx="$1"
  local username="eng_bot_${idx}"
  local email="eng_bot_${idx}@example.test"
  register_or_login "$username" "$email" "$BOT_PASSWORD"
}

# Consulta /api/auth/me, registra identidad en memoria e inyecta liquidez si falta saldo
ensure_liquidity() {
  local token="$1"
  local email="$2"
  local label="${3:-}"

  LAST_USER_ID=""

  request GET "$API_BASE_URL/api/auth/me" "$token"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    local user_id credits
    user_id="$(jq -r '.id // empty' "$RESPONSE_BODY" 2>/dev/null || true)"
    credits="$(jq -r '.availableCredits // 0' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
    [[ "$credits" =~ ^[0-9]+$ ]] || credits=0

    LAST_USER_ID="$user_id"

    if [[ -n "$user_id" && -n "$label" && -z "${USER_NAMES[$user_id]:-}" ]]; then
      USER_NAMES["$user_id"]="$label"
    fi

    if (( credits < MIN_LIQUIDITY_CREDITS )) && [[ -n "$user_id" ]]; then
      if is_db_container_running; then
        docker exec -i "$DB_CONTAINER" psql -U postgres -d football_market_dev -c "
          INSERT INTO user_credits (user_id, available_credits, updated_at)
          VALUES ($user_id, $LIQUIDITY_TOPUP_CENTS, NOW())
          ON CONFLICT (user_id)
          DO UPDATE SET available_credits = user_credits.available_credits + $LIQUIDITY_TOPUP_CENTS, updated_at = NOW();
        " >/dev/null 2>&1 || true
        echo -e "  ${CLR_CYAN}💧 [LIQUIDEZ] Inyectados +$(format_currency "$LIQUIDITY_TOPUP_CENTS") créditos de soporte para $email (ID: $user_id).${CLR_RESET}"
      fi
    fi
  fi
}

# Obtiene los créditos disponibles actuales en centésimas (vía /api/auth/me)
get_available_cents() {
  local token="$1"
  request GET "$API_BASE_URL/api/auth/me" "$token"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    local credits
    credits="$(jq -r '.availableCredits // 0' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
    if [[ "$credits" =~ ^[0-9]+$ ]]; then
      echo $(( credits * 100 ))
      return 0
    fi
  fi
  echo 0
}

# Total global de órdenes P2P activas (terceros + propias del token consultor)
get_total_active_p2p() {
  local token="$1"
  local other_active=0 own_active=0

  request GET "$API_BASE_URL/api/listings" "$token"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    other_active="$(jq '[.listings[]? | select(.status == "ACTIVE")] | length' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
  fi

  request GET "$API_BASE_URL/api/listings/mine?status=ACTIVE&page=0&size=1" "$token"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    own_active="$(jq -r '.summary.activeOrders // 0' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
  fi

  [[ "$other_active" =~ ^[0-9]+$ ]] || other_active=0
  [[ "$own_active" =~ ^[0-9]+$ ]] || own_active=0
  echo $(( other_active + own_active ))
}

# Recolecta posiciones abiertas con tokens libres y cotización vigente paginando /api/portfolio/me.
# Formato por línea: playerId|playerName|teamName|position|availableQuantity|currentUnitPrice
fetch_available_positions() {
  local token="$1"
  local min_needed="${2:-10}"

  request GET "$API_BASE_URL/api/portfolio/me?status=OPEN&size=100&page=0" "$token"
  if [[ "$HTTP_STATUS" != "200" ]]; then
    return 0
  fi

  local total_avail_tokens total_pages
  total_avail_tokens="$(jq -r '.summary.totalAvailableTokens // 0' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
  [[ "$total_avail_tokens" =~ ^[0-9]+$ ]] || total_avail_tokens=0
  if (( total_avail_tokens <= 0 )); then
    return 0
  fi

  total_pages="$(jq -r '.pagination.totalPages // 1' "$RESPONSE_BODY" 2>/dev/null || echo 1)"
  [[ "$total_pages" =~ ^[0-9]+$ ]] || total_pages=1

  local collected page_rows found=0
  collected=""
  page_rows="$(jq -r '
    .positions[]?
    | select(.availableQuantity > 0 and .currentUnitPrice != null and .currentUnitPrice > 0)
    | "\(.playerId)|\(.playerName // "")|\(.teamName // "Club Independiente")|\(.position // "Midfield")|\(.availableQuantity)|\(.currentUnitPrice)"
  ' "$RESPONSE_BODY" 2>/dev/null || true)"

  if [[ -n "$page_rows" ]]; then
    collected="$page_rows"
    found="$(wc -l <<<"$collected")"
  fi

  # Si faltan candidatos (p. ej. las primeras posiciones están 100% reservadas en P2P),
  # recorrer el resto de páginas en orden aleatorio para diversificar y no trabarse en página 0.
  if (( found < min_needed && total_pages > 1 )); then
    local -a extra_pages=()
    mapfile -t extra_pages < <(seq 1 $(( total_pages - 1 )) | shuf)
    local p
    for p in "${extra_pages[@]}"; do
      request GET "$API_BASE_URL/api/portfolio/me?status=OPEN&size=100&page=$p" "$token"
      if [[ "$HTTP_STATUS" == "200" ]]; then
        page_rows="$(jq -r '
          .positions[]?
          | select(.availableQuantity > 0 and .currentUnitPrice != null and .currentUnitPrice > 0)
          | "\(.playerId)|\(.playerName // "")|\(.teamName // "Club Independiente")|\(.position // "Midfield")|\(.availableQuantity)|\(.currentUnitPrice)"
        ' "$RESPONSE_BODY" 2>/dev/null || true)"
        if [[ -n "$page_rows" ]]; then
          if [[ -n "$collected" ]]; then
            collected="${collected}"$'\n'"${page_rows}"
          else
            collected="$page_rows"
          fi
          found="$(wc -l <<<"$collected")"
          if (( found >= min_needed )); then
            break
          fi
        fi
      fi
    done
  fi

  if [[ -n "$collected" ]]; then
    printf '%s\n' "$collected"
  fi
}

# Abastecimiento proactivo de inventario en cartera de bots para alimentar oferta P2P y liquidaciones
ensure_bot_inventory() {
  local bot_token="$1"
  local min_positions="${3:-3}"

  local avail_rows avail_count=0
  avail_rows="$(fetch_available_positions "$bot_token" "$min_positions")"
  if [[ -n "$avail_rows" ]]; then
    avail_count="$(wc -l <<<"$avail_rows")"
  fi

  if (( avail_count >= min_positions )); then
    return 0
  fi

  local available_cents
  available_cents="$(get_available_cents "$bot_token")"
  if (( available_cents < 100 )); then
    return 0
  fi

  local needed=$(( min_positions - avail_count ))
  local -a POS_LIST=("Offence" "Midfield" "Defence" "Goalkeeper")
  local i
  for (( i=0; i<needed; i++ )); do
    if (( available_cents < 100 )); then
      break
    fi
    local target_league=$(( ((RANDOM + i) % 5) + 1 ))
    local target_pos="${POS_LIST[$(( (RANDOM + i) % 4 ))]}"
    local page=$(( RANDOM % 3 ))
    request GET "$API_BASE_URL/api/market/official?leagueId=$target_league&position=$target_pos&page=$page&size=10&hasQuote=true" "$bot_token"
    local c_len=0
    if [[ "$HTTP_STATUS" == "200" ]]; then
      c_len="$(jq '.content | length' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
    fi
    if (( c_len == 0 && page > 0 )); then
      request GET "$API_BASE_URL/api/market/official?leagueId=$target_league&position=$target_pos&page=0&size=10&hasQuote=true" "$bot_token"
      if [[ "$HTTP_STATUS" == "200" ]]; then
        c_len="$(jq '.content | length' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
      fi
    fi

    if (( c_len > 0 )); then
      local rand_idx=$(( RANDOM % c_len ))
      local candidate
      candidate="$(jq -c ".content[$rand_idx] // empty" "$RESPONSE_BODY" 2>/dev/null || true)"
      if [[ -n "$candidate" ]]; then
        local p_id p_price
        p_id="$(jq -r '.id // empty' <<<"$candidate")"
        p_price="$(jq -r '.quote.price // 0' <<<"$candidate")"
        if [[ -n "$p_id" && "$p_price" =~ ^[0-9]+$ ]] && (( p_price > 0 )); then
          local buy_qty=$(( (RANDOM % 4) + 3 )) # 3 a 6 tokens
          if (( p_price * buy_qty > available_cents )); then
            buy_qty=$(( available_cents / p_price ))
          fi
          if (( buy_qty > 100 )); then buy_qty=100; fi
          if (( buy_qty >= 1 )); then
            local buy_body
            buy_body="$(jq -n --argjson id "$p_id" --argjson q "$buy_qty" '{playerId: $id, quantity: $q}')"
            request POST "$API_BASE_URL/api/orders/buy" "$bot_token" "$buy_body"
            if [[ "$HTTP_STATUS" == "200" ]]; then
              local spent
              spent="$(jq -r '.totalAmount // 0' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
              [[ "$spent" =~ ^[0-9]+$ ]] || spent=0
              available_cents=$(( available_cents - spent ))
            fi
          fi
        fi
      fi
    fi
  done
}

# -----------------------------------------------------------------------------
# Fases de Operación del Mercado
# -----------------------------------------------------------------------------

# 1. Compras Primarias en Mercado Oficial (1 a 10 tokens aleatorios con diversidad táctica y por liga)
operate_official_buys() {
  local buyer_token="$1"
  local buyer_name="$2"
  local round_num="$3"

  local -a POSITIONS=("Offence" "Midfield" "Defence" "Goalkeeper")
  local target_position="${POSITIONS[$(( (round_num + RANDOM) % 4 ))]}"
  local target_league=$(( ((round_num + RANDOM) % 5) + 1 ))

  local -a HOT_STARS=(
    # Primera Division (LaLiga)
    "Lamine Yamal" "Kylian Mbappé" "Pedri" "Jude Bellingham" "Vinicius Junior" "Raphinha"
    # Bundesliga
    "Jamal Musiala" "Harry Kane" "Joshua Kimmich"
    # Serie A
    "Alessandro Bastoni" "Giorgio Cittadini" "Nicolò Barella" "Lautaro Martínez"
    # Ligue 1
    "Achraf Hakimi" "Warren Zaïre-Emery" "Ousmane Dembélé" "Brice Samba"
    # Premier League
    "Declan Rice" "Erling Haaland" "Bukayo Saka" "Cole Palmer" "Florian Wirtz" "Gianluigi Donnarumma" "David Raya"
  )

  local c_len=0
  if (( (RANDOM % 100) < 45 )); then
    local star_name="${HOT_STARS[$(( RANDOM % ${#HOT_STARS[@]} ))]}"
    local encoded_star
    encoded_star="$(url_encode "$star_name")"
    request GET "$API_BASE_URL/api/market/official?size=5&hasQuote=true&name=$encoded_star" "$buyer_token"
    if [[ "$HTTP_STATUS" == "200" ]]; then
      c_len="$(jq '.content | length' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
    fi
  fi

  # Si tocó búsqueda diversificada (o la estrella no devolvió resultados), consultar por liga + posición
  if (( c_len == 0 )); then
    local rand_page=$(( RANDOM % 4 ))
    request GET "$API_BASE_URL/api/market/official?size=10&hasQuote=true&leagueId=$target_league&position=$target_position&page=$rand_page" "$buyer_token"
    if [[ "$HTTP_STATUS" == "200" ]]; then
      c_len="$(jq '.content | length' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
    fi
    if (( c_len == 0 && rand_page > 0 )); then
      request GET "$API_BASE_URL/api/market/official?size=10&hasQuote=true&leagueId=$target_league&position=$target_position&page=0" "$buyer_token"
      if [[ "$HTTP_STATUS" == "200" ]]; then
        c_len="$(jq '.content | length' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
      fi
    fi
  fi

  if (( c_len > 0 )); then
    local rand_idx=$(( RANDOM % c_len ))
    local candidate
    candidate="$(jq -c ".content[$rand_idx] // empty" "$RESPONSE_BODY" 2>/dev/null || true)"
    if [[ -n "$candidate" ]]; then
      local p_id p_name p_pos p_price p_team
      p_id="$(jq -r '.id // empty' <<<"$candidate")"
      p_name="$(jq -r '.name // empty' <<<"$candidate")"
      p_pos="$(jq -r '.position // "Midfield"' <<<"$candidate")"
      p_price="$(jq -r '.quote.price // 0' <<<"$candidate")"
      p_team="$(jq -r '.teamName // empty' <<<"$candidate")"
      if [[ -z "$p_team" || "$p_team" == "null" ]]; then
        p_team="${PLAYER_TEAMS[$p_id]:-Club Independiente}"
      fi

      if [[ -z "$p_id" || ! "$p_price" =~ ^[0-9]+$ ]] || (( p_price <= 0 )); then
        return 1
      fi

      # Cantidad aleatoria solicitada entre MIN_OFFICIAL_QTY y MAX_OFFICIAL_QTY
      local qty=$(( (RANDOM % (MAX_OFFICIAL_QTY - MIN_OFFICIAL_QTY + 1)) + MIN_OFFICIAL_QTY ))

      local available_cents
      available_cents="$(get_available_cents "$buyer_token")"
      local total_cost=$(( p_price * qty ))
      if (( total_cost > available_cents )); then
        qty=$(( available_cents / p_price ))
      fi
      if (( qty > 100 )); then qty=100; fi

      if (( qty >= 1 )); then
        local buy_body
        buy_body="$(jq -n --argjson id "$p_id" --argjson q "$qty" '{playerId: $id, quantity: $q}')"
        request POST "$API_BASE_URL/api/orders/buy" "$buyer_token" "$buy_body"

        if [[ "$HTTP_STATUS" == "200" ]]; then
          local tx_id total_spent
          tx_id="$(jq -r '.transactionId // empty' "$RESPONSE_BODY")"
          total_spent="$(jq -r '.totalAmount // 0' "$RESPONSE_BODY")"
          local remaining_cents=$(( available_cents - total_spent ))
          if (( remaining_cents < 0 )); then remaining_cents=0; fi

          echo -e "  ${CLR_GREEN}✔ [OFICIAL COMPRA]${CLR_RESET} Transacción #${CLR_BOLD}$tx_id${CLR_RESET}: $buyer_name compró ${CLR_BOLD}$qty token(s)${CLR_RESET} de ${CLR_BOLD}$p_name${CLR_RESET} ($p_team | $p_pos)"
          echo -e "      ↳ Vendedor: Superusuario (Casa) | Cotización: $(format_currency "$p_price") c/u | Total: ${CLR_BOLD}$(format_currency "$total_spent")${CLR_RESET} | Saldo post-compra: $(format_currency "$remaining_cents")"
          CYCLE_VOLUME=$(( CYCLE_VOLUME + total_spent ))
          CYCLE_TRADES=$(( CYCLE_TRADES + 1 ))
          COUNT_OFFICIAL_BUYS=$(( COUNT_OFFICIAL_BUYS + 1 ))
          return 0
        fi
      fi
    fi
  fi
  return 1
}

# 2. Publicación de Ventas en Mercado P2P (Cantidades aleatorias y PRECIOS FLEXIBLES 80%–120% - SPEC-026)
operate_p2p_sell() {
  local seller_token="$1"
  local seller_name="$2"
  local max_orders="${3:-1}"
  local published_count=0

  local candidates
  candidates="$(fetch_available_positions "$seller_token" $(( max_orders * 6 )))"

  if [[ -n "$candidates" ]]; then
    local p_id p_name p_team p_pos p_avail p_price
    while IFS='|' read -r p_id p_name p_team p_pos p_avail p_price && (( published_count < max_orders )); do
      [[ -z "$p_id" ]] && continue
      [[ "$p_avail" =~ ^[0-9]+$ && "$p_price" =~ ^[0-9]+$ ]] || continue
      (( p_avail > 0 && p_price > 0 )) || continue

      local full_p_name="${p_name:-${PLAYER_NAMES[$p_id]:-Jugador #$p_id}}"
      local full_p_team="${p_team:-${PLAYER_TEAMS[$p_id]:-Club Independiente}}"
      local full_p_pos="${p_pos:-${PLAYER_POSITIONS[$p_id]:-Midfield}}"

      # Cantidad aleatoria a poner a la venta (entre MIN_P2P_QTY y min(p_avail, MAX_P2P_QTY))
      local max_sell=$p_avail
      if (( max_sell > MAX_P2P_QTY )); then max_sell=$MAX_P2P_QTY; fi
      # Preservar al menos 1 token disponible para liquidación oficial si tiene más de 1
      if (( max_sell > 1 && max_sell == p_avail )); then
        max_sell=$(( p_avail - 1 ))
      fi
      local sell_qty=$(( (RANDOM % max_sell) + 1 ))

      # Banda contractual exacta del backend: unitPrice * 100 en [quote * 80, quote * 120]
      local min_allowed=$(( (p_price * 80 + 99) / 100 ))
      local max_allowed=$(( (p_price * 120) / 100 ))
      if (( min_allowed < 1 )); then min_allowed=1; fi
      if (( max_allowed < min_allowed )); then max_allowed=$min_allowed; fi

      # Variación dinámica 85%–115% ajustada estrictamente a la banda permitida
      local variation_pct=$(( 85 + (RANDOM % 31) ))
      local flexible_price=$(( (p_price * variation_pct + 50) / 100 ))
      if (( flexible_price < min_allowed )); then flexible_price=$min_allowed; fi
      if (( flexible_price > max_allowed )); then flexible_price=$max_allowed; fi

      local sell_body
      sell_body="$(jq -n --argjson id "$p_id" --argjson q "$sell_qty" --argjson u "$flexible_price" \
        '{playerId: $id, quantity: $q, unitPrice: $u}')"
      request POST "$API_BASE_URL/api/orders/sell" "$seller_token" "$sell_body"

      if [[ "$HTTP_STATUS" == "201" ]]; then
        local new_listing_id
        new_listing_id="$(jq -r '.listingId // empty' "$RESPONSE_BODY")"
        local diff_label=""
        if (( flexible_price < p_price )); then
          local disc_pct
          disc_pct="$(LC_ALL=C awk -v o="$p_price" -v f="$flexible_price" 'BEGIN{printf "%.0f%%", (1 - f/o)*100}')"
          diff_label=" ${CLR_GREEN}[⭐ Oferta Best Deal: -$disc_pct]${CLR_RESET}"
        elif (( flexible_price > p_price )); then
          local mark_pct
          mark_pct="$(LC_ALL=C awk -v o="$p_price" -v f="$flexible_price" 'BEGIN{printf "%.0f%%", (f/o - 1)*100}')"
          diff_label=" ${CLR_YELLOW}[+${mark_pct} Sobreprecio]${CLR_RESET}"
        else
          diff_label=" ${CLR_DIM}[Al valor oficial]${CLR_RESET}"
        fi
        local lot_total=$(( sell_qty * flexible_price ))
        echo -e "  ${CLR_CYAN}✔ [P2P PUBLICACIÓN]${CLR_RESET} Listing #${CLR_BOLD}$new_listing_id${CLR_RESET}: $seller_name puso a la venta ${CLR_BOLD}$sell_qty token(s)${CLR_RESET} de ${CLR_BOLD}$full_p_name${CLR_RESET} ($full_p_team | $full_p_pos)"
        echo -e "      ↳ Precio: ${CLR_BOLD}$(format_currency "$flexible_price")${CLR_RESET} c/u (Cotiz base: $(format_currency "$p_price"))$diff_label | Lote total: $(format_currency "$lot_total")"
        COUNT_P2P_LISTINGS=$(( COUNT_P2P_LISTINGS + 1 ))
        published_count=$(( published_count + 1 ))
      fi
    done < <(shuf <<<"$candidates")
  fi

  (( published_count > 0 ))
}

# 3. Liquidación Inmediata Oficial / Buyback a la Casa (SPEC-026)
operate_official_sell() {
  local seller_token="$1"
  local seller_name="$2"

  local candidates
  candidates="$(fetch_available_positions "$seller_token" 8)"

  # Si el usuario/bot no tiene tokens disponibles en cartera, abastecerlo para liquidar
  if [[ -z "$candidates" ]]; then
    ensure_bot_inventory "$seller_token" "$seller_name" 2
    candidates="$(fetch_available_positions "$seller_token" 4)"
  fi

  if [[ -n "$candidates" ]]; then
    local chosen_line p_id p_name p_team p_pos p_avail p_price
    chosen_line="$(shuf -n 1 <<<"$candidates")"
    IFS='|' read -r p_id p_name p_team p_pos p_avail p_price <<<"$chosen_line"
    [[ -n "$p_id" && "$p_avail" =~ ^[0-9]+$ ]] && (( p_avail > 0 )) || return 1

    local full_p_name="${p_name:-${PLAYER_NAMES[$p_id]:-Jugador #$p_id}}"
    local full_p_team="${p_team:-${PLAYER_TEAMS[$p_id]:-Club Independiente}}"
    local full_p_pos="${p_pos:-${PLAYER_POSITIONS[$p_id]:-Midfield}}"

    # Liquidar entre 1 y min(p_avail, 3) tokens al superusuario
    local max_sell=$p_avail
    if (( max_sell > 3 )); then max_sell=3; fi
    local sell_qty=$(( (RANDOM % max_sell) + 1 ))

    local buyback_body
    buyback_body="$(jq -n --argjson id "$p_id" --argjson q "$sell_qty" '{playerId: $id, quantity: $q}')"
    request POST "$API_BASE_URL/api/orders/sell-official" "$seller_token" "$buyback_body"

    if [[ "$HTTP_STATUS" == "200" ]]; then
      local tx_id total_amount disc_pct net_unit quote_price
      tx_id="$(jq -r '.transactionId // empty' "$RESPONSE_BODY")"
      total_amount="$(jq -r '.totalAmount // 0' "$RESPONSE_BODY")"
      disc_pct="$(jq -r '.discountPercentage // 10' "$RESPONSE_BODY")"
      net_unit="$(jq -r '.unitPrice // 0' "$RESPONSE_BODY")"
      quote_price="$(jq -r '.quotePrice // 0' "$RESPONSE_BODY")"
      if (( quote_price <= 0 )); then quote_price="$p_price"; fi

      echo -e "  ${CLR_YELLOW}✔ [LIQUIDACIÓN OFICIAL]${CLR_RESET} Transacción #${CLR_BOLD}$tx_id${CLR_RESET}: $seller_name liquidó ${CLR_BOLD}$sell_qty token(s)${CLR_RESET} de ${CLR_BOLD}$full_p_name${CLR_RESET} ($full_p_team | $full_p_pos)"
      echo -e "      ↳ Comprador: Superusuario (Casa) | Cotización: $(format_currency "$quote_price") | Comisión casa: -${disc_pct}% | Neto: $(format_currency "$net_unit") c/u | Total cobrado: ${CLR_BOLD}$(format_currency "$total_amount")${CLR_RESET}"
      CYCLE_VOLUME=$(( CYCLE_VOLUME + total_amount ))
      CYCLE_TRADES=$(( CYCLE_TRADES + 1 ))
      COUNT_OFFICIAL_SELLS=$(( COUNT_OFFICIAL_SELLS + 1 ))
      return 0
    fi
  fi
  return 1
}

# 4. Compras Cruzadas en Mercado P2P (Liquidación orgánica con verificación de saldo)
operate_p2p_buy() {
  local buyer_token="$1"
  local buyer_name="$2"
  local buyer_id="${3:-0}"

  local available_cents
  available_cents="$(get_available_cents "$buyer_token")"
  if (( available_cents < 1 )); then
    return 1
  fi

  request GET "$API_BASE_URL/api/listings" "$buyer_token"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    local eligible_listings
    eligible_listings="$(jq -r --argjson myId "${buyer_id:-0}" --argjson maxCents "$available_cents" '
      .listings[]?
      | select(.status == "ACTIVE" and .sellerId != $myId and .totalAmount <= $maxCents)
      | "\(.listingId)|\(.sellerId)|\(.playerId)|\(.quantity)|\(.unitPrice)|\(.totalAmount)|\(.playerName // "")|\(.teamName // "Club Independiente")|\(.position // "Midfield")"
    ' "$RESPONSE_BODY" 2>/dev/null || true)"

    if [[ -n "$eligible_listings" ]]; then
      local target_line l_id s_id p_id l_qty u_price t_amount p_name p_team p_pos
      target_line="$(shuf -n 1 <<<"$eligible_listings")"
      IFS='|' read -r l_id s_id p_id l_qty u_price t_amount p_name p_team p_pos <<<"$target_line"

      if [[ -z "$u_price" || "$u_price" == "null" || "$u_price" == "0" ]]; then
        if (( l_qty > 0 )); then
          u_price=$(( t_amount / l_qty ))
        else
          u_price="$t_amount"
        fi
      fi

      local full_p_name="${p_name:-${PLAYER_NAMES[$p_id]:-Jugador #$p_id}}"
      local full_p_team="${p_team:-${PLAYER_TEAMS[$p_id]:-Club Independiente}}"
      local full_p_pos="${p_pos:-${PLAYER_POSITIONS[$p_id]:-Midfield}}"
      local seller_label
      seller_label="$(get_user_label "$s_id")"

      local buy_body
      buy_body="$(jq -n --argjson id "$l_id" '{listingId: $id}')"
      request POST "$API_BASE_URL/api/orders/buy" "$buyer_token" "$buy_body"

      if [[ "$HTTP_STATUS" == "200" ]]; then
        local tx_id
        tx_id="$(jq -r '.transactionId // empty' "$RESPONSE_BODY")"
        echo -e "  ${CLR_GREEN}✔ [P2P COMPRA]${CLR_RESET} Transacción #${CLR_BOLD}$tx_id${CLR_RESET}: $buyer_name adquirió Listing #${CLR_BOLD}$l_id${CLR_RESET} de ${CLR_BOLD}$seller_label${CLR_RESET}"
        echo -e "      ↳ Futbolista: ${CLR_BOLD}$full_p_name${CLR_RESET} ($full_p_team | $full_p_pos) | Cantidad: ${CLR_BOLD}$l_qty token(s)${CLR_RESET} a $(format_currency "$u_price") c/u | Total invertido: ${CLR_BOLD}$(format_currency "$t_amount")${CLR_RESET}"
        CYCLE_VOLUME=$(( CYCLE_VOLUME + t_amount ))
        CYCLE_TRADES=$(( CYCLE_TRADES + 1 ))
        COUNT_P2P_TRADES=$(( COUNT_P2P_TRADES + 1 ))
        return 0
      fi
    fi
  fi
  return 1
}

# 5. Cancelaciones Esporádicas y Rotación de Órdenes Antiguas (SPEC-030)
operate_p2p_cancellations() {
  local seller_token="$1"
  local seller_name="$2"
  local force_cancel="${3:-false}"

  if [[ "$force_cancel" == "true" ]] || (( (RANDOM % 100) < 20 )); then
    request GET "$API_BASE_URL/api/listings/mine?status=ACTIVE&page=0&size=5&sort=OLDEST" "$seller_token"
    if [[ "$HTTP_STATUS" == "200" ]]; then
      local first_listing
      first_listing="$(jq -c '.listings[0] // empty' "$RESPONSE_BODY" 2>/dev/null || true)"
      if [[ -n "$first_listing" ]]; then
        local first_active_id p_id c_qty c_price p_name p_team
        first_active_id="$(jq -r '.listingId' <<<"$first_listing")"
        p_id="$(jq -r '.playerId' <<<"$first_listing")"
        c_qty="$(jq -r '.quantity' <<<"$first_listing")"
        c_price="$(jq -r '.unitPrice // .totalAmount' <<<"$first_listing")"
        p_name="$(jq -r '.playerName // empty' <<<"$first_listing")"
        p_team="$(jq -r '.teamName // "Club Independiente"' <<<"$first_listing")"
        [[ -n "$p_name" ]] || p_name="${PLAYER_NAMES[$p_id]:-Jugador #$p_id}"

        request POST "$API_BASE_URL/api/listings/$first_active_id/cancel" "$seller_token"
        if [[ "$HTTP_STATUS" == "200" ]]; then
          echo -e "  ${CLR_YELLOW}○ [P2P CANCELACIÓN]${CLR_RESET} $seller_name retiró su orden Listing #${CLR_BOLD}$first_active_id${CLR_RESET}: $c_qty token(s) de $p_name ($p_team) a $(format_currency "$c_price") c/u"
          COUNT_P2P_CANCELS=$(( COUNT_P2P_CANCELS + 1 ))
          return 0
        fi
      fi
    fi
  fi
  return 1
}

# 6. Recálculo de Cotizaciones Bursátiles (Control estricto: MÁXIMO 4 AL DÍA)
operate_quote_recalculation() {
  if [[ "$RECALCULATE_QUOTES" != "true" ]]; then
    return 0
  fi

  echo
  echo -e "${CLR_CYAN}--- 7. COTIZACIONES BURSÁTILES (POLÍTICA: MÁXIMO 4 AL DÍA) ---${CLR_RESET}"

  if [[ "$FORCE_RECALC_EVERY_CYCLE" == "true" ]]; then
    echo -e "  ${CLR_MAGENTA}📈 [COTIZACIONES (FORZADO)] Disparando recálculo dinámico de cotizaciones...${CLR_RESET}"
    if [[ -x "$SCRIPT_DIR/recalculate-quotes.sh" ]]; then
      "$SCRIPT_DIR/recalculate-quotes.sh" | sed 's/^/    /' || true
    fi
  else
    if [[ -x "$SCRIPT_DIR/run-quote-scheduler.sh" ]]; then
      local sched_out
      sched_out="$("$SCRIPT_DIR/run-quote-scheduler.sh" --once 2>&1 || true)"
      if grep -q "RECUPERACIÓN\|Recálculo finalizado exitosamente" <<<"$sched_out"; then
        echo -e "  ${CLR_MAGENTA}📈 [COTIZACIONES (NUEVA FRANJA)] Recálculo obligatorio ejecutado:${CLR_RESET}"
        grep -E "Clima bursátil|Estrategia|ID Ejecución|Fecha de cotización|Jugadores cotizados" <<<"$sched_out" | sed 's/^/    /' || true
      elif grep -q "AL DÍA" <<<"$sched_out"; then
        local al_dia_info
        al_dia_info="$(grep "AL DÍA" <<<"$sched_out" | head -n 1 | sed 's/.*\[AL DÍA\]/[AL DÍA]/')"
        echo -e "  ${CLR_DIM}📈 [COTIZACIONES] $al_dia_info (Límite: máx 4 al día respetado)${CLR_RESET}"
      else
        echo -e "  ${CLR_DIM}📈 [COTIZACIONES] Verificación completada (cotizaciones dentro de su franja horaria).${CLR_RESET}"
      fi
    fi
  fi
}

# 7. Mantenimiento de logs (las expiraciones P2P las resuelve el backend como EXPIRED)
operate_maintenance() {
  rotate_logs_if_needed
}

# 8. Impresión de tarjeta de cartera de usuario detallada
print_user_portfolio_card() {
  local user_label="$1"
  local email="$2"
  local token="$3"

  request GET "$API_BASE_URL/api/auth/me" "$token"
  local credits="0"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    credits="$(jq -r '.availableCredits // 0' "$RESPONSE_BODY" 2>/dev/null || echo 0)"
  fi

  request GET "$API_BASE_URL/api/portfolio/me?page=0&size=1" "$token"
  if [[ "$HTTP_STATUS" == "200" ]]; then
    local pos_count total_tok avail_tok res_tok cur_val invested pnl pnl_pct val_complete
    pos_count="$(jq -r '.summary.totalPositions // 0' "$RESPONSE_BODY")"
    total_tok="$(jq -r '.summary.totalTokens // 0' "$RESPONSE_BODY")"
    avail_tok="$(jq -r '.summary.totalAvailableTokens // 0' "$RESPONSE_BODY")"
    res_tok="$(jq -r '.summary.totalReservedTokens // 0' "$RESPONSE_BODY")"
    cur_val="$(jq -r '.summary.totalCurrentValue // "null"' "$RESPONSE_BODY")"
    invested="$(jq -r '.summary.totalInvested // 0' "$RESPONSE_BODY")"
    pnl="$(jq -r '.summary.totalProfitLoss // "null"' "$RESPONSE_BODY")"
    pnl_pct="$(jq -r '.summary.totalProfitLossPercentage // "null"' "$RESPONSE_BODY")"
    val_complete="$(jq -r '.summary.valuationComplete // true' "$RESPONSE_BODY")"

    echo -e "  ┌── 👤 ${CLR_BOLD}PORTAFOLIO EN VIVO: $user_label ($email)${CLR_RESET}"
    echo -e "  │  • Saldo disponible:    ${CLR_BOLD}₵${credits}.00 créditos${CLR_RESET}"
    echo -e "  │  • Tokens en posesión:  ${CLR_BOLD}$total_tok tokens${CLR_RESET} ($avail_tok disponibles / $res_tok en venta P2P)"
    echo -e "  │  • Posiciones activas:  ${CLR_BOLD}$pos_count futbolistas${CLR_RESET}"

    if [[ "$val_complete" == "true" && "$cur_val" =~ ^-?[0-9]+$ && "$pnl" =~ ^-?[0-9]+$ ]]; then
      local pnl_color="$CLR_GREEN"
      local pnl_sign="+"
      if (( pnl < 0 )); then
        pnl_color="$CLR_RED"
        pnl_sign=""
      fi
      local pct_suffix=""
      if [[ "$pnl_pct" != "null" && -n "$pnl_pct" ]]; then
        pct_suffix=" (${pnl_sign}${pnl_pct}%)"
      fi
      echo -e "  │  • Valorización cartera: ${CLR_BOLD}$(format_currency "$cur_val")${CLR_RESET} (Inversión base: $(format_currency "$invested"))"
      echo -e "  │  • Rendimiento neto:     ${pnl_color}${CLR_BOLD}${pnl_sign}$(format_currency "$pnl")${pct_suffix}${CLR_RESET}"
    else
      echo -e "  │  • Valorización cartera: ${CLR_DIM}Incompleta (jugadores sin cotización)${CLR_RESET} (Inversión base: $(format_currency "$invested"))"
    fi
    echo -e "  └──────────────────────────────────────────────────────────────────────────"
  fi
}

# -----------------------------------------------------------------------------
# Inyección Directa de Lotes P2P (--inject-p2p)
# -----------------------------------------------------------------------------
inject_p2p_batch() {
  local target_qty="${1:-16}"
  echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"
  echo -e "${CLR_BOLD}🚀 INYECTANDO $target_qty PUBLICACIONES DE VENTA EN EL MERCADO P2P...${CLR_RESET}"
  echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"

  wait_for_backend
  load_cache_data

  local created=0
  local bot_round=1
  local b_idx
  while (( created < target_qty && bot_round <= 10 )); do
    for (( b_idx=1; b_idx<=BOT_COUNT; b_idx++ )); do
      if (( created >= target_qty )); then break; fi
      local b_tok
      b_tok="$(get_or_create_bot "$b_idx")"
      if [[ -n "$b_tok" ]]; then
        ensure_liquidity "$b_tok" "eng_bot_${b_idx}@example.test" "Bot #$b_idx"
        ensure_bot_inventory "$b_tok" "Bot #$b_idx" 4
        if operate_p2p_sell "$b_tok" "Bot #$b_idx" 1; then
          created=$(( created + 1 ))
        fi
      fi
    done
    bot_round=$(( bot_round + 1 ))
  done

  local total_active=0
  local first_bot_tok
  first_bot_tok="$(get_or_create_bot 1)"
  if [[ -n "$first_bot_tok" ]]; then
    total_active="$(get_total_active_p2p "$first_bot_tok")"
  fi

  echo
  echo -e "${CLR_GREEN}✔ Inyección completada: $created nuevas publicaciones P2P creadas.${CLR_RESET}"
  echo -e "  Total de órdenes activas disponibles en el mercado P2P: ${CLR_BOLD}$total_active${CLR_RESET}"
  echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"
}

# -----------------------------------------------------------------------------
# Ejecución del Ciclo Integral de Mercado (Objetivo: 10 Transacciones)
# -----------------------------------------------------------------------------
run_single_market_cycle() {
  local round_num="$1"
  CYCLE_VOLUME=0
  CYCLE_TRADES=0
  COUNT_OFFICIAL_BUYS=0
  COUNT_OFFICIAL_SELLS=0
  COUNT_P2P_TRADES=0
  COUNT_P2P_LISTINGS=0
  COUNT_P2P_CANCELS=0

  if (( ${#PLAYER_NAMES[@]} == 0 )); then
    load_cache_data
  fi

  echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"
  echo -e "${CLR_BOLD}🚀 [$(date '+%Y-%m-%d %H:%M:%S')] CICLO DE MERCADO INTEGRAL #${round_num}${CLR_RESET}"
  echo -e "   Intervalo: ${INTERVAL_SECONDS}s | ${CLR_BOLD}Objetivo estricto: $TARGET_TRADES_PER_CYCLE transacciones${CLR_RESET}"

  # Variación aleatoria de ventas por ciclo entre 40% y 60% (o ratio fijo si se especificó)
  local cycle_sells_pct
  if [[ -n "$FIXED_SELLS_RATIO" && "$FIXED_SELLS_RATIO" =~ ^[0-9]+$ ]]; then
    cycle_sells_pct="$FIXED_SELLS_RATIO"
  else
    cycle_sells_pct=$(( SELLS_RATIO_MIN + (RANDOM % (SELLS_RATIO_MAX - SELLS_RATIO_MIN + 1)) ))
  fi
  local target_sells_this_cycle=$(( (TARGET_TRADES_PER_CYCLE * cycle_sells_pct + 50) / 100 ))
  if (( target_sells_this_cycle < 1 && TARGET_TRADES_PER_CYCLE > 0 )); then target_sells_this_cycle=1; fi
  local target_buys_this_cycle=$(( TARGET_TRADES_PER_CYCLE - target_sells_this_cycle ))
  local cycle_buys_pct=$(( 100 - cycle_sells_pct ))

  echo -e "   Dinámica del ciclo: ${CLR_BOLD}${CLR_GREEN}$target_buys_this_cycle Compras ($cycle_buys_pct%)${CLR_RESET} / ${CLR_BOLD}${CLR_YELLOW}$target_sells_this_cycle Ventas ($cycle_sells_pct%)${CLR_RESET} [Variación aleatoria ${SELLS_RATIO_MIN}%–${SELLS_RATIO_MAX}%]"
  echo -e "   Rango compra oficial: ${MIN_OFFICIAL_QTY}–${MAX_OFFICIAL_QTY} tokens | P2P: ${MIN_P2P_QTY}–${MAX_P2P_QTY} tokens"
  echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"

  # 1. Autenticación y preparación del pool de traders (Bots 1 a BOT_COUNT)
  local -a BOT_TOKENS=()
  local -a BOT_IDS=()
  local b
  for (( b=1; b<=BOT_COUNT; b++ )); do
    local b_tok
    b_tok="$(get_or_create_bot "$b")"
    BOT_TOKENS+=("$b_tok")
    if [[ -n "$b_tok" ]]; then
      ensure_liquidity "$b_tok" "eng_bot_${b}@example.test" "Bot #$b"
      BOT_IDS+=("${LAST_USER_ID:-0}")
    else
      BOT_IDS+=("0")
    fi
  done

  local yoel_token="" nicolas_token="" yoel_id="0" nicolas_id="0"
  if [[ "$WITH_REAL_USERS" == "true" ]]; then
    yoel_token="$(login_user "$YOEL_EMAIL" "$YOEL_PASSWORD")"
    nicolas_token="$(login_user "$NICOLAS_EMAIL" "$NICOLAS_PASSWORD")"
  fi

  if [[ -n "$yoel_token" ]]; then
    ensure_liquidity "$yoel_token" "$YOEL_EMAIL" "Yoel ($YOEL_EMAIL)"
    yoel_id="${LAST_USER_ID:-0}"
  fi
  if [[ -n "$nicolas_token" ]]; then
    ensure_liquidity "$nicolas_token" "$NICOLAS_EMAIL" "Nicolas ($NICOLAS_EMAIL)"
    nicolas_id="${LAST_USER_ID:-0}"
  fi

  # 2. Publicaciones de Venta en Mercado P2P (Profundidad saludable y controlada)
  echo
  echo -e "${CLR_CYAN}--- 1. MERCADO P2P (PUBLICACIÓN DE ÓRDENES DE VENTA 80%–120%) ---${CLR_RESET}"

  local current_active_p2p=0
  if [[ -n "${BOT_TOKENS[0]:-}" ]]; then
    current_active_p2p="$(get_total_active_p2p "${BOT_TOKENS[0]}")"
  fi
  echo -e "  📦 [PROFUNDIDAD P2P] Órdenes activas en cartelera: ${CLR_BOLD}$current_active_p2p${CLR_RESET} (Rango saludable: $TARGET_ACTIVE_P2P–$MAX_ACTIVE_P2P)"

  local orders_per_bot=1
  local max_bot_publishers=3
  local book_overloaded=false

  if (( current_active_p2p < TARGET_ACTIVE_P2P )); then
    orders_per_bot=2
    max_bot_publishers="${#BOT_TOKENS[@]}"
    echo -e "  ⚡ [INYECCIÓN ACTIVA] Libro por debajo del objetivo; reabasteciendo ofertas P2P..."
  elif (( current_active_p2p > MAX_ACTIVE_P2P )); then
    orders_per_bot=1
    max_bot_publishers=1
    book_overloaded=true
    echo -e "  ⚖ [CONTROL DE PROFUNDIDAD] Libro por encima de $MAX_ACTIVE_P2P; limitando nuevas publicaciones y rotando órdenes antiguas."
  fi

  local -a SHUFFLED_PUB_INDICES=()
  mapfile -t SHUFFLED_PUB_INDICES < <(seq 0 $(( ${#BOT_TOKENS[@]} - 1 )) | shuf)
  local pub_count=0 b_pos
  for b_pos in "${SHUFFLED_PUB_INDICES[@]}"; do
    if (( pub_count >= max_bot_publishers )); then break; fi
    local b_idx=$(( b_pos + 1 ))
    local b_tok="${BOT_TOKENS[$b_pos]}"
    if [[ -n "$b_tok" ]]; then
      ensure_bot_inventory "$b_tok" "Bot #$b_idx" 3
      if operate_p2p_sell "$b_tok" "Bot #$b_idx" "$orders_per_bot"; then
        pub_count=$(( pub_count + 1 ))
      fi
    fi
  done

  if [[ "$book_overloaded" == "false" ]]; then
    if [[ "$WITH_REAL_USERS" == "true" && -n "$yoel_token" ]]; then
      operate_p2p_sell "$yoel_token" "Yoel" 1 || true
    fi
    if [[ "$WITH_REAL_USERS" == "true" && -n "$nicolas_token" ]]; then
      operate_p2p_sell "$nicolas_token" "Nicolas" 1 || true
    fi
  fi

  # 3. Compras Primarias en Mercado Oficial (1 a 10 tokens aleatorios)
  echo
  echo -e "${CLR_CYAN}--- 2. MERCADO OFICIAL (COMPRAS AL SUPERUSUARIO - ${MIN_OFFICIAL_QTY} A ${MAX_OFFICIAL_QTY} TOKENS) ---${CLR_RESET}"
  local initial_buys_count=$(( target_buys_this_cycle > 3 ? 3 : target_buys_this_cycle ))
  local -a SHUFFLED_BUY_INDICES=()
  mapfile -t SHUFFLED_BUY_INDICES < <(seq 0 $(( ${#BOT_TOKENS[@]} - 1 )) | shuf)
  local buy_attempts=0
  for b_pos in "${SHUFFLED_BUY_INDICES[@]}"; do
    if (( buy_attempts >= initial_buys_count )); then break; fi
    local b_idx=$(( b_pos + 1 ))
    local b_tok="${BOT_TOKENS[$b_pos]}"
    if [[ -n "$b_tok" ]]; then
      operate_official_buys "$b_tok" "Bot #$b_idx" "$(( round_num + buy_attempts ))" || true
      buy_attempts=$(( buy_attempts + 1 ))
    fi
  done
  if [[ "$WITH_REAL_USERS" == "true" && -n "$yoel_token" ]] && (( COUNT_OFFICIAL_BUYS < target_buys_this_cycle )); then
    operate_official_buys "$yoel_token" "Yoel" "$(( round_num + 3 ))" || true
  fi
  if [[ "$WITH_REAL_USERS" == "true" && -n "$nicolas_token" ]] && (( COUNT_OFFICIAL_BUYS < target_buys_this_cycle )); then
    operate_official_buys "$nicolas_token" "Nicolas" "$(( round_num + 4 ))" || true
  fi

  # 4. Liquidación Inmediata Oficial / Buyback a la Casa (SPEC-026)
  echo
  echo -e "${CLR_CYAN}--- 3. MERCADO OFICIAL (LIQUIDACIÓN / BUYBACK INMEDIATO - META: $target_sells_this_cycle VENTAS) ---${CLR_RESET}"
  local sold_official_count=0
  local -a SHUFFLED_BOT_INDICES=()
  mapfile -t SHUFFLED_BOT_INDICES < <(seq 0 $(( ${#BOT_TOKENS[@]} - 1 )) | shuf)
  local b_idx
  for b_idx in "${SHUFFLED_BOT_INDICES[@]}"; do
    if (( sold_official_count >= target_sells_this_cycle )); then break; fi
    local b_tok="${BOT_TOKENS[$b_idx]}"
    local b_num=$(( b_idx + 1 ))
    if [[ -n "$b_tok" ]] && operate_official_sell "$b_tok" "Bot #$b_num"; then
      sold_official_count=$(( sold_official_count + 1 ))
    fi
  done
  if (( sold_official_count < target_sells_this_cycle )) && [[ "$WITH_REAL_USERS" == "true" && -n "$yoel_token" ]]; then
    if operate_official_sell "$yoel_token" "Yoel"; then
      sold_official_count=$(( sold_official_count + 1 ))
    fi
  fi
  if (( sold_official_count < target_sells_this_cycle )) && [[ "$WITH_REAL_USERS" == "true" && -n "$nicolas_token" ]]; then
    if operate_official_sell "$nicolas_token" "Nicolas"; then
      sold_official_count=$(( sold_official_count + 1 ))
    fi
  fi
  if (( sold_official_count == 0 )); then
    echo -e "  ${CLR_DIM}○ [LIQUIDACIÓN OFICIAL] Sin liquidaciones a la casa en este ciclo.${CLR_RESET}"
  fi

  # 5. Gestión y Cancelaciones de Órdenes P2P (SPEC-030)
  echo
  echo -e "${CLR_CYAN}--- 4. GESTIÓN DE ÓRDENES P2P (CANCELACIONES Y ROTACIÓN) ---${CLR_RESET}"
  local cancelled_p2p=false
  local cancel_target=1
  local force_cancel=false
  if [[ "$book_overloaded" == "true" ]]; then
    cancel_target=3
    force_cancel=true
  fi

  local -a SHUFFLED_CANCEL_INDICES=()
  mapfile -t SHUFFLED_CANCEL_INDICES < <(seq 0 $(( ${#BOT_TOKENS[@]} - 1 )) | shuf)
  local cancels_done=0
  for b_pos in "${SHUFFLED_CANCEL_INDICES[@]}"; do
    if (( cancels_done >= cancel_target )); then break; fi
    local b_tok="${BOT_TOKENS[$b_pos]}"
    local b_num=$(( b_pos + 1 ))
    if [[ -n "$b_tok" ]] && operate_p2p_cancellations "$b_tok" "Bot #$b_num" "$force_cancel"; then
      cancelled_p2p=true
      cancels_done=$(( cancels_done + 1 ))
    fi
  done
  if [[ "$WITH_REAL_USERS" == "true" && -n "$yoel_token" && "$book_overloaded" == "false" ]]; then
    if operate_p2p_cancellations "$yoel_token" "Yoel" "false"; then
      cancelled_p2p=true
    fi
  fi
  if [[ "$cancelled_p2p" == "false" ]]; then
    echo -e "  ${CLR_DIM}○ [P2P GESTIÓN] Sin cancelaciones en este ciclo (órdenes activas preservadas en el libro).${CLR_RESET}"
  fi

  # 6. Compras Cruzadas en Mercado P2P (Absorción controlada)
  echo
  echo -e "${CLR_CYAN}--- 5. MERCADO P2P (COMPRAS CRUZADAS Y ABSORCIÓN) ---${CLR_RESET}"
  local p2p_trades_done=0
  local remaining_buys_target=$(( target_buys_this_cycle - COUNT_OFFICIAL_BUYS ))
  local max_p2p_trades=0
  if (( remaining_buys_target > 0 )); then
    max_p2p_trades=$remaining_buys_target
    if (( max_p2p_trades > 3 )); then max_p2p_trades=3; fi
  fi

  if (( max_p2p_trades > 0 )); then
    local -a SHUFFLED_P2P_BUYERS=()
    mapfile -t SHUFFLED_P2P_BUYERS < <(seq 0 $(( ${#BOT_TOKENS[@]} - 1 )) | shuf)
    for b_pos in "${SHUFFLED_P2P_BUYERS[@]}"; do
      if (( p2p_trades_done >= max_p2p_trades )); then break; fi
      local b_num=$(( b_pos + 1 ))
      local b_tok="${BOT_TOKENS[$b_pos]}"
      local b_uid="${BOT_IDS[$b_pos]:-0}"
      if [[ -n "$b_tok" ]] && operate_p2p_buy "$b_tok" "Bot #$b_num" "$b_uid"; then
        p2p_trades_done=$(( p2p_trades_done + 1 ))
      fi
    done

    if [[ "$WITH_REAL_USERS" == "true" && -n "$yoel_token" ]] && (( p2p_trades_done < max_p2p_trades )); then
      if operate_p2p_buy "$yoel_token" "Yoel" "$yoel_id"; then
        p2p_trades_done=$(( p2p_trades_done + 1 ))
      fi
    fi
    if [[ "$WITH_REAL_USERS" == "true" && -n "$nicolas_token" ]] && (( p2p_trades_done < max_p2p_trades )); then
      if operate_p2p_buy "$nicolas_token" "Nicolas" "$nicolas_id"; then
        p2p_trades_done=$(( p2p_trades_done + 1 ))
      fi
    fi
  fi
  if (( p2p_trades_done == 0 )); then
    echo -e "  ${CLR_DIM}○ [P2P TRADES] Sin compras P2P en este turno (ofertas activas permanecen en cartelera).${CLR_RESET}"
  fi

  # 7. Compensación activa para garantizar EXACTAMENTE TARGET_TRADES_PER_CYCLE transacciones
  if (( CYCLE_TRADES < TARGET_TRADES_PER_CYCLE )); then
    local missing=$(( TARGET_TRADES_PER_CYCLE - CYCLE_TRADES ))
    echo
    echo -e "${CLR_CYAN}--- 6. BALANCE Y CUOTA (COMPLETANDO HASTA EXACTAMENTE $TARGET_TRADES_PER_CYCLE TRADES: $target_buys_this_cycle COMPRAS / $target_sells_this_cycle VENTAS) ---${CLR_RESET}"
    echo -e "  ⚖ [CUOTA] Ejecutadas $CYCLE_TRADES de $TARGET_TRADES_PER_CYCLE (Compras: $(( COUNT_OFFICIAL_BUYS + COUNT_P2P_TRADES )), Ventas: $COUNT_OFFICIAL_SELLS). Completando $missing transacción(es)..."

    local comp_round=1
    while (( CYCLE_TRADES < TARGET_TRADES_PER_CYCLE && comp_round <= 15 )); do
      local comp_bot_pos=$(( RANDOM % ${#BOT_TOKENS[@]} ))
      local comp_bot_idx=$(( comp_bot_pos + 1 ))
      local comp_token="${BOT_TOKENS[$comp_bot_pos]}"
      local comp_uid="${BOT_IDS[$comp_bot_pos]:-0}"
      if [[ -n "$comp_token" ]]; then
        ensure_liquidity "$comp_token" "eng_bot_${comp_bot_idx}@example.test" "Bot #$comp_bot_idx"
        if (( COUNT_OFFICIAL_SELLS < target_sells_this_cycle )); then
          if ! operate_official_sell "$comp_token" "Bot #$comp_bot_idx"; then
            ensure_bot_inventory "$comp_token" "Bot #$comp_bot_idx" 2
            operate_official_sell "$comp_token" "Bot #$comp_bot_idx" \
              || operate_official_buys "$comp_token" "Bot #$comp_bot_idx" "$(( round_num + comp_round + 20 ))" \
              || true
          fi
        else
          # Alternar entre compra P2P y compra oficial cuando faltan compras
          if (( (comp_round % 2) == 0 )) && operate_p2p_buy "$comp_token" "Bot #$comp_bot_idx" "$comp_uid"; then
            :
          else
            operate_official_buys "$comp_token" "Bot #$comp_bot_idx" "$(( round_num + comp_round + 20 ))" || true
          fi
        fi
      fi
      comp_round=$(( comp_round + 1 ))
    done
    if (( CYCLE_TRADES >= TARGET_TRADES_PER_CYCLE )); then
      echo -e "  ${CLR_GREEN}✔ [CUOTA ALCANZADA] Objetivo de $TARGET_TRADES_PER_CYCLE transacciones cumplido exitosamente.${CLR_RESET}"
    fi
  fi

  # 8. Recálculo bursátil de cotizaciones (Máximo 4 al día)
  operate_quote_recalculation

  # 9. Mantenimiento de logs
  operate_maintenance

  # 10. Balance y Resumen Final Detallado del Ciclo
  echo
  echo -e "${CLR_CYAN}==============================================================================${CLR_RESET}"
  echo -e "${CLR_BOLD}📊 RESUMEN DETALLADO DEL CICLO #${round_num}${CLR_RESET}"
  echo -e "${CLR_CYAN}==============================================================================${CLR_RESET}"
  local cuota_badge="${CLR_GREEN}[100% Cuota cumplida]${CLR_RESET}"
  if (( CYCLE_TRADES < TARGET_TRADES_PER_CYCLE )); then
    cuota_badge="${CLR_YELLOW}[Parcial: $CYCLE_TRADES/$TARGET_TRADES_PER_CYCLE]${CLR_RESET}"
  fi
  local total_buys=$(( COUNT_OFFICIAL_BUYS + COUNT_P2P_TRADES ))
  local buy_pct=0 sell_pct=0
  if (( CYCLE_TRADES > 0 )); then
    buy_pct=$(( (total_buys * 100) / CYCLE_TRADES ))
    sell_pct=$(( (COUNT_OFFICIAL_SELLS * 100) / CYCLE_TRADES ))
  fi
  local bias_label="${CLR_DIM}NEUTRAL${CLR_RESET}"
  if (( total_buys > COUNT_OFFICIAL_SELLS )); then
    bias_label="${CLR_GREEN}BULLISH (Alcista)${CLR_RESET}"
  elif (( total_buys < COUNT_OFFICIAL_SELLS )); then
    bias_label="${CLR_RED}BEARISH (Bajista)${CLR_RESET}"
  fi
  echo -e "  🤝 Transacciones confirmadas: ${CLR_BOLD}${CLR_GREEN}$CYCLE_TRADES de $TARGET_TRADES_PER_CYCLE${CLR_RESET} $cuota_badge"
  echo -e "     • Balance de Sentimiento:            ${CLR_BOLD}${CLR_GREEN}$total_buys Compras ($buy_pct%)${CLR_RESET} | ${CLR_BOLD}${CLR_YELLOW}$COUNT_OFFICIAL_SELLS Ventas ($sell_pct%)${CLR_RESET} [Sesgo: $bias_label]"
  echo -e "     • Compras Oficiales (Casa):          ${CLR_BOLD}$COUNT_OFFICIAL_BUYS${CLR_RESET} transacciones"
  echo -e "     • Liquidaciones Inmediatas (Casa):   ${CLR_BOLD}$COUNT_OFFICIAL_SELLS${CLR_RESET} transacciones"
  echo -e "     • Trades P2P cruzados entre partes:  ${CLR_BOLD}$COUNT_P2P_TRADES${CLR_RESET} transacciones"
  echo -e "  💰 Volumen total transaccionado:        ${CLR_BOLD}$(format_currency "$CYCLE_VOLUME")${CLR_RESET}"
  echo -e "  📋 Actividad de órdenes P2P:            ${CLR_BOLD}$COUNT_P2P_LISTINGS${CLR_RESET} publicadas | ${CLR_BOLD}$COUNT_P2P_CANCELS${CLR_RESET} retiradas"

  local ending_active_p2p=0
  if [[ -n "${BOT_TOKENS[0]:-}" ]]; then
    ending_active_p2p="$(get_total_active_p2p "${BOT_TOKENS[0]}")"
  fi
  echo -e "  📦 Órdenes P2P activas en cartelera:    ${CLR_BOLD}${CLR_GREEN}$ending_active_p2p ofertas vivas disponibles${CLR_RESET}"
  echo

  if [[ "$WITH_REAL_USERS" == "true" ]]; then
    if [[ -n "$yoel_token" ]]; then
      print_user_portfolio_card "Yoel" "$YOEL_EMAIL" "$yoel_token"
    fi
    if [[ -n "$nicolas_token" ]]; then
      print_user_portfolio_card "Nicolas" "$NICOLAS_EMAIL" "$nicolas_token"
    fi
  fi
  echo -e "${CLR_BOLD}==============================================================================${CLR_RESET}"
  echo
}

# -----------------------------------------------------------------------------
# Temporizador con Cuenta Regresiva Dinámica para Consola en Vivo
# -----------------------------------------------------------------------------
wait_with_countdown() {
  local remaining="$1"
  local next_cycle="${2:-}"
  if [[ -t 1 ]]; then
    while (( remaining > 0 )); do
      local mins=$(( remaining / 60 ))
      local secs=$(( remaining % 60 ))
      local cycle_msg=""
      if [[ -n "$next_cycle" ]]; then
        cycle_msg=" (#$next_cycle)"
      fi
      printf "\r  ${CLR_YELLOW}⏳ Próximo ciclo de mercado%s en %02d:%02d...${CLR_RESET} ${CLR_DIM}(consola en vivo activa | Presiona Ctrl+C para detener)${CLR_RESET}   " "$cycle_msg" "$mins" "$secs"
      sleep 1
      remaining=$(( remaining - 1 ))
    done
    printf "\r%-85s\r" ""
  else
    echo "Próximo ciclo en $remaining segundos..."
    sleep "$remaining"
  fi
}

# -----------------------------------------------------------------------------
# Bucle de Control Principal
# -----------------------------------------------------------------------------
wait_for_backend
load_cache_data

# Si se solicitó ráfaga inicial (--burst), ejecutar 3 ciclos rápidos
if (( BURST_INITIAL_ROUNDS > 0 )); then
  echo -e "${CLR_MAGENTA}⚡ [BURST] Disparando ráfaga inicial de $BURST_INITIAL_ROUNDS ciclos para poblar el mercado...${CLR_RESET}"
  for (( burst_idx=1; burst_idx<=BURST_INITIAL_ROUNDS; burst_idx++ )); do
    run_single_market_cycle "BURST-$burst_idx"
    sleep 3
  done
  echo -e "${CLR_GREEN}✔ Ráfaga inicial completada. Continuando con intervalo estándar de ${INTERVAL_SECONDS}s.${CLR_RESET}"
fi

case "$MODE" in
  inject_p2p)
    inject_p2p_batch "$INJECT_P2P_COUNT"
    ;;
  once)
    run_single_market_cycle 1
    ;;
  rounds)
    for (( r=1; r<=TOTAL_ROUNDS; r++ )); do
      run_single_market_cycle "$r"
      if (( r < TOTAL_ROUNDS )); then
        wait_with_countdown "$INTERVAL_SECONDS" "$(( r + 1 ))"
      fi
    done
    ;;
  loop)
    echo -e "${CLR_BOLD}Iniciando bucle de mercado continuo ($TARGET_TRADES_PER_CYCLE transacciones cada $INTERVAL_SECONDS segundos). Presiona Ctrl+C para detener.${CLR_RESET}"
    round=1
    while true; do
      run_single_market_cycle "$round"
      wait_with_countdown "$INTERVAL_SECONDS" "$(( round + 1 ))"
      round=$(( round + 1 ))
    done
    ;;
esac
