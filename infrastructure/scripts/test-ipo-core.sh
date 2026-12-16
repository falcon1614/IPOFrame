#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SERVICE_DIR="$ROOT_DIR/services/ipo-core-service"
ENV_FILE="$ROOT_DIR/.env"

load_variable() {
    local key="$1"
    local value

    value=$(grep -m1 "^${key}=" "$ENV_FILE" | cut -d= -f2-)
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

if [[ "$IPO_CORE_DB" != "ipo_core_db" ]]; then
    echo "[ERROR] Unexpected database name"
    exit 1
fi

export IPO_CORE_DB_URL="jdbc:postgresql://127.0.0.1:5432/${IPO_CORE_DB}?ApplicationName=ipo-core-test"
export SPRING_PROFILES_ACTIVE=test

echo "========================================"
echo " IPOFrame Core Integration Tests"
echo "========================================"

cd "$SERVICE_DIR"

exec bash mvnw clean test
