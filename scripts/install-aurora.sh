#!/usr/bin/env bash
set -euo pipefail

# Safely installs Aurora TV as a normal user APK (no root, no system changes).
APK_PATH="${1:-app/build/outputs/apk/debug/app-debug.apk}"

if ! command -v adb >/dev/null 2>&1; then
  echo "ERROR: adb is not installed or not in PATH."
  exit 1
fi

if [ ! -f "$APK_PATH" ]; then
  echo "ERROR: APK not found at: $APK_PATH"
  echo "Build it first with: ./gradlew assembleDebug  (or gradle assembleDebug)"
  exit 1
fi

echo "Installing $APK_PATH ..."
adb install -r "$APK_PATH"

echo ""
echo "Launching Aurora TV preview..."
adb shell am start -n com.auroratv.launcher/.MainActivity

echo ""
echo "Done. To make Aurora TV the default launcher:"
echo "  1. Open Settings -> System -> Set Default Home Launcher inside Aurora TV, OR"
echo "  2. Press HOME on your remote and select 'Aurora TV' -> 'Always'."
echo "Your original Kodak launcher remains installed and untouched."
