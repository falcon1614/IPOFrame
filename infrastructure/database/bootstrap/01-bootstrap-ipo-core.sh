#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../.." && pwd)"
cd "$ROOT_DIR"

echo "[INFO] Initializing IPO Core database"

docker compose exec -T postgres sh -eu -c '
    export PGPASSWORD="$POSTGRES_PASSWORD"
    exec psql -U "$POSTGRES_USER" \
        -d postgres \
        -v ON_ERROR_STOP=1
' <<'SQL'

SELECT 'CREATE ROLE ipo_core_owner NOLOGIN'
WHERE NOT EXISTS (
    SELECT 1 FROM pg_roles
    WHERE rolname = 'ipo_core_owner'
)
\gexec

SELECT 'CREATE ROLE ipo_core_migrator LOGIN NOINHERIT'
WHERE NOT EXISTS (
    SELECT 1 FROM pg_roles
    WHERE rolname = 'ipo_core_migrator'
)
\gexec

SELECT 'CREATE ROLE ipo_core_app LOGIN NOINHERIT'
WHERE NOT EXISTS (
    SELECT 1 FROM pg_roles
    WHERE rolname = 'ipo_core_app'
)
\gexec

SELECT 'CREATE DATABASE ipo_core_db OWNER ipo_core_owner TEMPLATE template0 ENCODING ''UTF8'''
WHERE NOT EXISTS (
    SELECT 1 FROM pg_database
    WHERE datname = 'ipo_core_db'
)
\gexec

GRANT ipo_core_owner TO ipo_core_migrator
WITH SET TRUE, INHERIT FALSE;

REVOKE ALL ON DATABASE ipo_core_db FROM PUBLIC;

GRANT CONNECT ON DATABASE ipo_core_db
TO ipo_core_migrator, ipo_core_app;

\connect ipo_core_db

CREATE SCHEMA IF NOT EXISTS reference
AUTHORIZATION ipo_core_owner;

CREATE SCHEMA IF NOT EXISTS core
AUTHORIZATION ipo_core_owner;

CREATE SCHEMA IF NOT EXISTS audit
AUTHORIZATION ipo_core_owner;

CREATE SCHEMA IF NOT EXISTS migration
AUTHORIZATION ipo_core_owner;

GRANT USAGE ON SCHEMA reference, core
TO ipo_core_app;

ALTER DEFAULT PRIVILEGES
FOR ROLE ipo_core_owner
IN SCHEMA reference
GRANT SELECT ON TABLES TO ipo_core_app;

ALTER DEFAULT PRIVILEGES
FOR ROLE ipo_core_owner
IN SCHEMA core
GRANT SELECT, INSERT, UPDATE
ON TABLES TO ipo_core_app;

REVOKE ALL ON SCHEMA audit, migration
FROM PUBLIC, ipo_core_app;

SQL

echo "[SUCCESS] Database bootstrap completed"
echo "[INFO] Newly created login roles require password configuration."

