#!/usr/bin/env bash

set -euo pipefail
umask 077

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
cd "$ROOT_DIR"

BACKUP_DIR="${IPOFRAME_BACKUP_DIR:-$HOME/.local/share/ipoframe/backups}"
TIMESTAMP="$(date -u +%Y%m%d_%H%M%S_%N)"
BACKUP_FILE="$BACKUP_DIR/ipo_core_db_${TIMESTAMP}.dump"

mkdir -p "$BACKUP_DIR"
chmod 700 "$BACKUP_DIR"

trap 'rm -f "$BACKUP_FILE.partial"' EXIT

echo "[INFO] Creating PostgreSQL backup"

docker compose exec -T postgres sh -eu -c '
    export PGPASSWORD="$POSTGRES_PASSWORD"
    exec pg_dump \
        -U "$POSTGRES_USER" \
        -d ipo_core_db \
        --format=custom \
        --compress=6
' > "$BACKUP_FILE.partial"

mv "$BACKUP_FILE.partial" "$BACKUP_FILE"

sha256sum "$BACKUP_FILE" > "$BACKUP_FILE.sha256"

echo "[SUCCESS] Backup created"
echo "[FILE] $BACKUP_FILE"

du -h "$BACKUP_FILE"

