#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
cd "$ROOT_DIR"

BACKUP_FILE="${1:?Usage: restore.sh /path/to/backup.dump}"

if [[ ! -f "$BACKUP_FILE" ]]; then
    echo "[ERROR] Backup file not found"
    exit 1
fi

sha256sum -c "$BACKUP_FILE.sha256"

RESTORE_DB="ipo_core_restore_$(date -u +%Y%m%d_%H%M%S_%N)"

echo "[INFO] Creating restore test database: $RESTORE_DB"

docker compose exec -T postgres \
    createdb -U ipoframe \
    -O ipo_core_owner \
    -T template0 \
    "$RESTORE_DB"

docker compose exec -T postgres \
    psql -U ipoframe -d postgres \
    -v ON_ERROR_STOP=1 \
    -c "REVOKE CONNECT ON DATABASE \"$RESTORE_DB\" FROM PUBLIC;"

echo "[INFO] Restoring backup"

docker compose exec -T postgres \
    pg_restore \
    -U ipoframe \
    -d "$RESTORE_DB" \
    --exit-on-error \
    < "$BACKUP_FILE"

echo "[INFO] Verifying restored database"

docker compose exec -T postgres \
    psql -U ipoframe \
    -d "$RESTORE_DB" \
    -v ON_ERROR_STOP=1 \
    -c "SELECT COUNT(*) FROM reference.countries;" \
    -c "SELECT version, success
        FROM migration.flyway_schema_history
        ORDER BY installed_rank;"

echo "[SUCCESS] Restore verification completed"
echo "[DATABASE] $RESTORE_DB"
echo "[INFO] Original database remains untouched."

