#!/usr/bin/env bash
set -euo pipefail

echo "== Ponsiv Android bootstrap =="
if [ ! -f "./gradlew" ]; then
  echo "Gradle wrapper no encontrado. Ejecuta 'gradle wrapper' o instala Android Studio para generarlo."
fi

echo "Descargando dependencias…"
./gradlew --no-daemon tasks >/dev/null || true
