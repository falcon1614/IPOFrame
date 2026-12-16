#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SERVICE_DIR="$ROOT_DIR/services/ipo-core-service"

cd "$SERVICE_DIR"

echo "========================================"
echo " IPOFrame Spring Boot Version Repair"
echo "========================================"

if [[ ! -f pom.xml ]]; then
    echo "[ERROR] pom.xml not found"
    exit 1
fi

REPO="https://repo.maven.apache.org/maven2"
ARTIFACT="$REPO/org/springframework/boot/spring-boot-starter-parent"

TEMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TEMP_DIR"' EXIT

echo "[INFO] Fetching Maven Central metadata"

curl -fsSL \
    --retry 2 \
    --max-time 60 \
    "$ARTIFACT/maven-metadata.xml" \
    -o "$TEMP_DIR/metadata.xml"

BOOT_VERSION=$(
    python3 - "$TEMP_DIR/metadata.xml" <<'PY'
import sys
import re
import xml.etree.ElementTree as ET

root = ET.parse(sys.argv[1]).getroot()

versions = [
    node.text
    for node in root.findall("./versioning/versions/version")
    if node.text and re.fullmatch(r"4\.\d+\.\d+", node.text)
]

if not versions:
    raise SystemExit("No stable Spring Boot 4.x version found")

versions.sort(key=lambda v: tuple(map(int, v.split("."))))

print(versions[-1])
PY
)

echo "[INFO] Available Spring Boot version: $BOOT_VERSION"

PARENT_URL="$ARTIFACT/$BOOT_VERSION/spring-boot-starter-parent-$BOOT_VERSION.pom"

echo "[INFO] Verifying parent POM availability"

curl -fsSL \
    --max-time 60 \
    "$PARENT_URL" \
    -o "$TEMP_DIR/parent.pom"

echo "[SUCCESS] Parent POM exists in Maven Central"

echo "[INFO] Updating project pom.xml"

python3 - "$BOOT_VERSION" <<'PY'
from pathlib import Path
import re
import sys

path = Path("pom.xml")
version = sys.argv[1]
content = path.read_text()

pattern = (
    r"(<parent>\s*"
    r"<groupId>org\.springframework\.boot</groupId>\s*"
    r"<artifactId>spring-boot-starter-parent</artifactId>\s*"
    r"<version>)[^<]+(</version>)"
)

updated, count = re.subn(
    pattern,
    lambda m: m.group(1) + version + m.group(2),
    content,
    count=1
)

if count != 1:
    raise SystemExit("Spring Boot parent block not found")

path.write_text(updated)

print("Updated Spring Boot parent:", version)
PY

echo "[INFO] Compiling application"

bash mvnw -U clean compile

echo "========================================"
echo " SUCCESS: Spring Boot version repaired"
echo "========================================"

