#!/usr/bin/env bash
set -euo pipefail

if [ ! -f "./gradlew" ]; then
  echo "Gradle wrapper no encontrado. Ejecuta 'gradle wrapper' antes de verificar."
  exit 1
fi

./gradlew --no-daemon clean :app:assembleDebug :app:testDebug
