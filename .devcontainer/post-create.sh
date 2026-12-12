#!/usr/bin/env bash
set -euo pipefail
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle wrapper will be generated on first build."
fi
if [ ! -f gradle/wrapper/gradle-wrapper.jar ]; then
  echo "Wrapper JAR is absent from the source archive. Generating Gradle 8.9 wrapper..."
  curl -fL https://services.gradle.org/distributions/gradle-8.9-bin.zip -o /tmp/gradle.zip
  unzip -q /tmp/gradle.zip -d /tmp
  /tmp/gradle-8.9/bin/gradle wrapper --gradle-version 8.9
fi
echo "Codespace ready. Build with: ./gradlew assembleDebug"
