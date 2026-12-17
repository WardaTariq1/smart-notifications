#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
gradle wrapper --gradle-version 8.9
./gradlew assembleDebug testDebugUnitTest
