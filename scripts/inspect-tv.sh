#!/usr/bin/env bash
set -euo pipefail

# Read-only hardware and Android TV inspection script for Kodak Android TV.
# Does not modify any TV settings, apps, or system partitions.

if ! command -v adb >/dev/null 2>&1; then
  echo "ERROR: adb is not installed or not in PATH."
  echo "Install Android platform-tools first (e.g. sudo apt install adb)."
  exit 1
fi

echo "== Connected ADB devices =="
adb devices -l

DEVICE_COUNT=$(adb devices | awk 'NR>1 && $2=="device" {count++} END {print count+0}')
if [ "$DEVICE_COUNT" -eq 0 ]; then
  echo ""
  echo "No authorized Android TV detected."
  echo "Enable Developer Options -> Network/USB Debugging on your Kodak TV, then run:"
  echo "  adb connect <TV_IP>:5555"
  exit 2
fi

echo ""
echo "== Device Identity =="
echo "Manufacturer: $(adb shell getprop ro.product.manufacturer | tr -d '\r')"
echo "Brand:        $(adb shell getprop ro.product.brand | tr -d '\r')"
echo "Model:        $(adb shell getprop ro.product.model | tr -d '\r')"
echo "Device:       $(adb shell getprop ro.product.device | tr -d '\r')"
echo "Android Ver:  $(adb shell getprop ro.build.version.release | tr -d '\r')"
echo "API Level:    $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
echo "CPU ABI(s):   $(adb shell getprop ro.product.cpu.abilist | tr -d '\r')"

echo ""
echo "== Display =="
adb shell wm size | tr -d '\r'
adb shell wm density | tr -d '\r'

echo ""
echo "== Memory =="
adb shell "grep -E 'MemTotal|MemAvailable|MemFree' /proc/meminfo" | tr -d '\r'

echo ""
echo "== Storage (/data) =="
adb shell df -h /data | tr -d '\r'

echo ""
echo "== Key Android TV Features =="
adb shell "pm list features | grep -E 'leanback|live_tv|hdmi|ethernet|wifi|gamepad'" | tr -d '\r' || true

echo ""
echo "== Current Default HOME Launcher =="
adb shell cmd package resolve-activity --brief -c android.intent.category.HOME -a android.intent.action.MAIN | tr -d '\r' || true

echo ""
echo "== All Installed HOME Launcher Candidates =="
adb shell cmd package query-activities --brief -c android.intent.category.HOME -a android.intent.action.MAIN | tr -d '\r' || true
