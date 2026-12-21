#!/usr/bin/env bash
set -euo pipefail

# Helper script for Tiles emulator workflow.
# Usage:
#   ./scripts/emulator-shot.sh [avd_name] [out_png] [optional_apk_path] [optional_component]
# Example:
#   ./scripts/emulator-shot.sh Medium_Phone_API_37.0 /tmp/shot.png
#   ./scripts/emulator-shot.sh Medium_Phone_API_37.0 ./shot.png app/build/outputs/apk/debug/app-debug.apk com.tiles.app/.MainActivity

SDK_ROOT="${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}"
EMULATOR="$SDK_ROOT/emulator/emulator"
ADB="${ADB:-$SDK_ROOT/platform-tools/adb}"

AVD_NAME="${1:-Medium_Phone_API_37.0}"
OUT_PNG="${2:-$(pwd)/emulator-shot.png}"
APK_PATH="${3:-}"
COMPONENT="${4:-}"

if ! command -v "$ADB" >/dev/null 2>&1; then
  echo "adb not found at $ADB" >&2
  exit 1
fi

EMULATOR_SERIAL="$("$ADB" devices | awk '/^emulator-[0-9]+[[:space:]]+device$/{print $1; exit}')"

if [ -z "$EMULATOR_SERIAL" ]; then
  echo "No running emulator found. Starting AVD: $AVD_NAME"
  "$EMULATOR" -avd "$AVD_NAME" -no-snapshot-load -no-audio >/tmp/tiles-emulator.log 2>&1 &
  echo "Waiting for emulator to appear in adb..."
  for _ in $(seq 1 90); do
    EMULATOR_SERIAL="$("$ADB" devices | awk '/^emulator-[0-9]+[[:space:]]+device$/{print $1; exit}')"
    if [ -n "$EMULATOR_SERIAL" ]; then
      break
    fi
    sleep 2
  done
  if [ -z "$EMULATOR_SERIAL" ]; then
    echo "Timed out waiting for emulator. Check /tmp/tiles-emulator.log" >&2
    exit 1
  fi
fi

echo "Using emulator: $EMULATOR_SERIAL"
echo "Waiting for boot completion..."
until [ "$("$ADB" -s "$EMULATOR_SERIAL" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
  sleep 2
done

if [ -n "$APK_PATH" ]; then
  echo "Installing APK: $APK_PATH"
  "$ADB" -s "$EMULATOR_SERIAL" install -r "$APK_PATH"
fi

if [ -n "$COMPONENT" ]; then
  echo "Launching component: $COMPONENT"
  "$ADB" -s "$EMULATOR_SERIAL" shell am start -W -n "$COMPONENT"
  sleep 2
fi

mkdir -p "$(dirname "$OUT_PNG")"
"$ADB" -s "$EMULATOR_SERIAL" exec-out screencap -p > "$OUT_PNG"
echo "Saved screenshot: $OUT_PNG"
