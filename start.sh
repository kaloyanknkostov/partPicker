#!/usr/bin/env bash
#
# start.sh — Start the PCPartPicker BG application
#
# Usage:
#   ./start.sh              Start PostgreSQL + Spring Boot
#   ./start.sh --build-css  Also rebuild Tailwind CSS before starting
#   ./start.sh --stop       Stop PostgreSQL and exit
#

set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$PROJECT_DIR"

# Avoid clashing with a system PostgreSQL on 5432 / another app on 8080.
POSTGRES_HOST_PORT="${POSTGRES_HOST_PORT:-5433}"
APP_PORT="${APP_PORT:-8080}"
export POSTGRES_HOST_PORT
export SPRING_DATASOURCE_URL="${SPRING_DATASOURCE_URL:-jdbc:postgresql://localhost:${POSTGRES_HOST_PORT}/pcpartpicker_bg}"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

log()   { echo -e "${GREEN}[✓]${NC} $*"; }
warn()  { echo -e "${YELLOW}[!]${NC} $*"; }
err()   { echo -e "${RED}[✗]${NC} $*" >&2; }
info()  { echo -e "${CYAN}[→]${NC} $*"; }

# ─── Handle --stop ────────────────────────────────────────────
if [[ "${1:-}" == "--stop" ]]; then
    info "Stopping PostgreSQL container..."
    docker compose down
    log "Stopped."
    exit 0
fi

# ─── Pre-flight checks ───────────────────────────────────────
check_command() {
    if ! command -v "$1" &>/dev/null; then
        err "$1 is not installed. Please install it first."
        exit 1
    fi
}

echo ""
echo -e "${CYAN}╔═══════════════════════════════════════╗${NC}"
echo -e "${CYAN}║     🖥️  PCPartPicker BG  Launcher     ║${NC}"
echo -e "${CYAN}╚═══════════════════════════════════════╝${NC}"
echo ""

info "Checking prerequisites..."
check_command docker
check_command mvn
check_command java

JAVA_VERSION=$(java -version 2>&1 | head -1 | awk -F '"' '{print $2}' | cut -d. -f1)
if [[ -n "$JAVA_VERSION" ]] && [[ "$JAVA_VERSION" -lt 21 ]]; then
    err "Java 21+ is required (found Java $JAVA_VERSION)"
    exit 1
fi
log "Java $JAVA_VERSION, Maven, and Docker are available."

# ─── Start PostgreSQL ────────────────────────────────────────
info "Starting PostgreSQL via Docker Compose..."
docker compose up -d

info "Waiting for PostgreSQL to be healthy..."
RETRIES=30
until docker compose exec -T postgres pg_isready -U pcpartpicker -d pcpartpicker_bg &>/dev/null; do
    RETRIES=$((RETRIES - 1))
    if [[ $RETRIES -le 0 ]]; then
        err "PostgreSQL did not become ready in time."
        exit 1
    fi
    sleep 1
done
log "PostgreSQL is ready."

# ─── Optional: Rebuild Tailwind CSS ──────────────────────────
if [[ "${1:-}" == "--build-css" ]]; then
    info "Rebuilding Tailwind CSS..."
    if ! command -v npm &>/dev/null; then
        warn "npm is not installed — skipping CSS build."
    else
        if [[ ! -d "node_modules" ]]; then
            info "Installing npm dependencies..."
            npm install
        fi
        npm run build:css
        log "Tailwind CSS built successfully."
    fi
fi

# ─── Start Spring Boot ───────────────────────────────────────
echo ""
info "Starting Spring Boot application on port ${APP_PORT}..."
info "Postgres (Docker): localhost:${POSTGRES_HOST_PORT}"
info "Admin console:  http://localhost:${APP_PORT}/admin/imports"
info "Part catalog:   http://localhost:${APP_PORT}/parts"
info "Build list:     http://localhost:${APP_PORT}/list"
echo ""
log "Press Ctrl+C to stop the application."
echo ""

mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=${APP_PORT}"
