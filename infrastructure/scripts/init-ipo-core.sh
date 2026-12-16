#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SERVICE_DIR="$ROOT_DIR/services/ipo-core-service"
MIGRATION_DIR="$SERVICE_DIR/src/main/resources/db/migration"

echo "========================================"
echo " IPOFrame Spring Boot Initialization"
echo "========================================"

# Verify required tools
for tool in curl jq unzip java javac mvn sha256sum; do
    if ! command -v "$tool" >/dev/null 2>&1; then
        echo "[ERROR] Missing tool: $tool"
        exit 1
    fi
done

# Protect existing project
if [[ -e "$SERVICE_DIR/pom.xml" ]]; then
    echo "[ERROR] pom.xml already exists."
    echo "Existing project will not be overwritten."
    exit 1
fi

# Protect existing migrations
if [[ ! -d "$MIGRATION_DIR" ]]; then
    echo "[ERROR] Migration directory missing."
    exit 1
fi

# Create temporary workspace
TEMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TEMP_DIR"' EXIT

echo "[INFO] Recording migration checksums"

sha256sum "$MIGRATION_DIR"/*.sql \
    > "$TEMP_DIR/migrations.sha256"

echo "[INFO] Fetching Spring Initializr metadata"

curl -fsSL \
    --retry 2 \
    --connect-timeout 15 \
    --max-time 60 \
    -H 'Accept: application/json' \
    https://start.spring.io/metadata/client \
    -o "$TEMP_DIR/metadata.json"

BOOT_VERSION=$(
    jq -er '.bootVersion.default | select(type == "string" and length > 0)' "$TEMP_DIR/metadata.json"
)

if [[ -z "$BOOT_VERSION" ]]; then
    echo "[ERROR] No default Spring Boot version found."
    exit 1
fi

echo "[INFO] Spring Boot: $BOOT_VERSION"
echo "[INFO] Java version: 25"
echo "[INFO] Downloading project"

curl -fsSL --get \
    --retry 2 \
    --connect-timeout 15 \
    --max-time 120 \
    'https://start.spring.io/starter.zip' \
    --data-urlencode 'type=maven-project' \
    --data-urlencode 'language=java' \
    --data-urlencode "bootVersion=$BOOT_VERSION" \
    --data-urlencode 'groupId=com.ipoframe' \
    --data-urlencode 'artifactId=ipo-core-service' \
    --data-urlencode 'name=ipo-core-service' \
    --data-urlencode 'description=Global IPO domain microservice' \
    --data-urlencode 'packageName=com.ipoframe.ipocore' \
    --data-urlencode 'packaging=jar' \
    --data-urlencode 'javaVersion=25' \
    --data-urlencode 'dependencies=web,data-jpa,postgresql,validation,actuator' \
    -o "$TEMP_DIR/starter.zip"

echo "[INFO] Extracting project"

unzip -q "$TEMP_DIR/starter.zip" \
    -d "$TEMP_DIR/project"

# Verify generated project
for file in pom.xml mvnw mvnw.cmd; do
    if [[ ! -f "$TEMP_DIR/project/$file" ]]; then
        echo "[ERROR] Generated file missing: $file"
        exit 1
    fi
done

echo "[INFO] Copying project files"

cp -an "$TEMP_DIR/project/." "$SERVICE_DIR/"

echo "[INFO] Verifying migration integrity"

sha256sum -c "$TEMP_DIR/migrations.sha256"

echo "[INFO] Verifying Maven Wrapper"

cd "$SERVICE_DIR"

bash mvnw -version

echo "[INFO] Compiling Spring Boot application"

bash mvnw clean compile

echo "========================================"
echo " SUCCESS: IPO Core project initialized"
echo "========================================"

