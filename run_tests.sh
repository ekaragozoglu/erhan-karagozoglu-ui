#!/usr/bin/env bash
set -euo pipefail

# Usage:
#   ./run_tests.sh              # Chrome (default)
#   BROWSER=firefox ./run_tests.sh
#   ./run_tests.sh firefox
#   HEADLESS=true ./run_tests.sh
#
# Or: mvn clean test -Dbrowser=chrome allure:report

cd "$(dirname "$0")"

BROWSER_NAME="${1:-${BROWSER:-chrome}}"
HEADLESS_MODE="${HEADLESS:-false}"

echo "Running UI tests with browser: ${BROWSER_NAME} (headless=${HEADLESS_MODE})"
mvn clean test "-Dbrowser=${BROWSER_NAME}" "-Dheadless=${HEADLESS_MODE}"

echo "Generating Allure report..."
mvn allure:report

REPORT_PATH="$(pwd)/target/site/allure-maven-plugin/index.html"
echo "Opening Allure report: ${REPORT_PATH}"

if command -v open >/dev/null 2>&1; then
  open "${REPORT_PATH}"
elif command -v xdg-open >/dev/null 2>&1; then
  xdg-open "${REPORT_PATH}"
elif command -v start >/dev/null 2>&1; then
  start "${REPORT_PATH}"
else
  echo "Could not auto-open browser. Open manually: ${REPORT_PATH}"
fi

echo "Done. On failure, screenshots are under target/screenshots/"
