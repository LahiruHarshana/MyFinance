#!/usr/bin/env bash
set -euo pipefail

APP_ID="com.example.myfinance"
MAIN_ACTIVITY=".ui.MainActivity"
DEFAULT_AVD="MyFinanceEmu"

usage() {
  cat <<'EOF'
Run the MyFinance Android app with one command.

Usage:
  scripts/run_android.sh              # uses MyFinanceEmu if available
  scripts/run_android.sh <AVD_NAME>   # run a specific AVD

What it does:
  1) Ensures Android SDK paths
  2) Starts an emulator if none is running
  3) Waits for boot
  4) Installs debug build
  5) Launches the app
EOF
}

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
  usage
  exit 0
fi

ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
export ANDROID_SDK_ROOT
export PATH="$ANDROID_SDK_ROOT/emulator:$ANDROID_SDK_ROOT/platform-tools:$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$PATH"

require_cmd() {
  command -v "$1" >/dev/null 2>&1 || {
    echo "Missing command: $1"
    echo "ANDROID_SDK_ROOT is: $ANDROID_SDK_ROOT"
    exit 1
  }
}

require_cmd adb
require_cmd emulator

pick_avd() {
  local requested="${1:-}"
  local avds
  avds="$(emulator -list-avds || true)"

  if [[ -n "$requested" ]]; then
    echo "$requested"
    return 0
  fi

  if echo "$avds" | grep -qx "$DEFAULT_AVD"; then
    echo "$DEFAULT_AVD"
    return 0
  fi

  if [[ -n "$avds" ]]; then
    echo "$avds" | head -n 1
    return 0
  fi

  echo "No AVDs found. Create one first, e.g.:" >&2
  echo "  sdkmanager \"system-images;android-34;google_apis;arm64-v8a\"" >&2
  echo "  avdmanager create avd -n $DEFAULT_AVD -k \"system-images;android-34;google_apis;arm64-v8a\" -d pixel_7" >&2
  exit 1
}

start_emulator_if_needed() {
  # If any emulator device is already connected, reuse it.
  local existing
  existing="$(adb devices | awk 'NR>1 && $2=="device" && $1 ~ /^emulator-/ {print $1; exit}')"
  if [[ -n "$existing" ]]; then
    echo "$existing"
    return 0
  fi

  local avd="$1"
  echo "Starting emulator: $avd" >&2
  adb start-server >/dev/null 2>&1 || true

  local log_file="/tmp/myfinance-emulator.log"
  nohup emulator -avd "$avd" -netdelay none -netspeed full -no-snapshot -gpu swiftshader_indirect >"$log_file" 2>&1 & disown
  echo "Emulator logs: $log_file" >&2

  echo "Waiting for emulator to appear in adb..." >&2
  for _ in $(seq 1 90); do
    existing="$(adb devices | awk 'NR>1 && $2=="device" && $1 ~ /^emulator-/ {print $1; exit}')"
    if [[ -n "$existing" ]]; then
      echo "$existing"
      return 0
    fi
    sleep 2
  done

  echo "Emulator did not appear in adb devices. Check logs: $log_file" >&2
  exit 1
}

wait_for_boot() {
  local serial="$1"
  echo "Waiting for Android to boot on $serial..." >&2
  adb -s "$serial" wait-for-device
  for _ in $(seq 1 120); do
    local boot
    boot="$(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
    if [[ "$boot" == "1" ]]; then
      echo "Boot complete" >&2
      return 0
    fi
    sleep 2
  done
  echo "Timed out waiting for boot" >&2
  exit 1
}

main() {
  local avd
  avd="$(pick_avd "${1:-}")"

  local serial
  serial="$(start_emulator_if_needed "$avd")"

  wait_for_boot "$serial"

  echo "Installing debug build..." >&2
  (cd "$(dirname "$0")/.." && ./gradlew :app:installDebug)

  echo "Launching app..." >&2
  adb -s "$serial" shell am start -n "$APP_ID/$MAIN_ACTIVITY" >/dev/null

  echo "Done. App should be visible on the emulator." >&2
}

main "${1:-}"
