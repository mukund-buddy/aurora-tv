#!/usr/bin/env bash
set -euo pipefail

# Recovers the original Android TV launcher safely.
if ! command -v adb >/dev/null 2>&1; then
  echo "ERROR: adb is not installed or not in PATH."
  exit 1
fi

echo "Available HOME launchers on device:"
adb shell cmd package query-activities --brief -c android.intent.category.HOME -a android.intent.action.MAIN | tr -d '\r' || true

echo ""
echo "Opening Android Home chooser settings on TV..."
adb shell am start -a android.settings.HOME_SETTINGS || adb shell am start -a android.settings.SETTINGS

echo ""
echo "Optional: to uninstall Aurora TV completely and revert to stock launcher:"
echo "  adb uninstall com.auroratv.launcher"
