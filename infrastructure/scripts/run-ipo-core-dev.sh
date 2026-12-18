#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SERVICE_DIR="$ROOT_DIR/services/ipo-core-service"
ENV_FILE="$ROOT_DIR/.env"

if [[ ! -f "$ENV_FILE" ]]; then
    echo "[ERROR] Root .env file not found"
    exit 1
fi

# Read simple KEY=value entries without executing .env
load_variable() {
    local key="$1"
    local value

    value=$(grep -m1 "^${key}=" "$ENV_FILE" | cut -d= -f2-)

    # Handle Windows-style line endings
    value="${value%$'\r'}"

    if [[ -z "$value" ]]; then
        echo "[ERROR] Missing variable: $key" >&2
        return 1
    fi

    printf -v "$key" '%s' "$value"
    export "$key"
}

load_variable IPO_CORE_DB
load_variable IPO_CORE_APP_USER
load_variable IPO_CORE_APP_PASSWORD

export IPO_CORE_DB_URL="jdbc:postgresql://127.0.0.1:5432/${IPO_CORE_DB}?ApplicationName=ipo-core-service"
export SPRING_PROFILES_ACTIVE=dev
export SERVER_ADDRESS=127.0.0.1
export SERVER_PORT=8080

echo "========================================"
echo " Starting IPOFrame Core Service"
echo "========================================"
echo "Profile: $SPRING_PROFILES_ACTIVE"
echo "Database: $IPO_CORE_DB"
echo "Database user: $IPO_CORE_APP_USER"
echo "Server: http://127.0.0.1:$SERVER_PORT"
echo "========================================"

cd "$SERVICE_DIR"


export IPO_INGESTION_TOKEN="$(
    grep '^IPO_INGESTION_TOKEN=' /run/media/falcon/Local/IPOFrame/.env |
    cut -d= -f2-
)"

exec bash mvnw spring-boot:run
