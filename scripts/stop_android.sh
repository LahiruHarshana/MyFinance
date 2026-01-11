#!/usr/bin/env bash
set -euo pipefail

ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
export ANDROID_SDK_ROOT
export PATH="$ANDROID_SDK_ROOT/platform-tools:$PATH"

if ! command -v adb >/dev/null 2>&1; then
  echo "adb not found. ANDROID_SDK_ROOT is: $ANDROID_SDK_ROOT"
  exit 1
fi

serials="$(adb devices | awk 'NR>1 && $2=="device" && $1 ~ /^emulator-/ {print $1}')"
if [[ -z "$serials" ]]; then
  echo "No running emulator devices found."
  exit 0
fi

for s in $serials; do
  echo "Stopping $s"
  adb -s "$s" emu kill || true
done
