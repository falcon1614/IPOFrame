#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
cd "$ROOT_DIR"

TEST_DIR="$ROOT_DIR/infrastructure/database/tests"

echo "========================================"
echo " IPOFrame Database Integration Tests"
echo "========================================"

passed=0

for test_file in "$TEST_DIR"/*.sql; do

    echo
    echo "[RUNNING] $(basename "$test_file")"

    docker compose exec -T postgres sh -eu -c '
        export PGPASSWORD="$POSTGRES_PASSWORD"
        exec psql -U "$POSTGRES_USER" \
            -d ipo_core_db \
            -v ON_ERROR_STOP=1
    ' < "$test_file"

    passed=$((passed + 1))

    echo "[PASSED] $(basename "$test_file")"

done

echo
echo "========================================"
echo " Test files passed: $passed"
echo "========================================"

