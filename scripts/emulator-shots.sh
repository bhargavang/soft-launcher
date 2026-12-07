#!/usr/bin/env bash
# Installs an APK on the running emulator (Pixel 7 size, 1080x2400), makes Soft the home app, switches the
# emulator to 3-button navigation (to check the buttons get hidden), and saves screenshots into docs/screenshots/.
# Usage: scripts/emulator-shots.sh app/build/outputs/apk/release/app-release.apk
set -euo pipefail
APK="$1"
ADB="${ANDROID_HOME:-$HOME/Library/Android/sdk}/platform-tools/adb"
OUT="$(cd "$(dirname "$0")/.." && pwd)/docs/screenshots"
PKG=com.bhargavangadi.soft
mkdir -p "$OUT"

shot() { "$ADB" exec-out screencap -p > "$OUT/$1.png"; echo "saved $1.png"; }
pause() { "$ADB" shell sleep "$1"; }

"$ADB" install -r "$APK" >/dev/null
"$ADB" shell cmd role add-role-holder android.app.role.HOME "$PKG" >/dev/null 2>&1 || true
"$ADB" shell cmd overlay enable com.android.internal.systemui.navbar.threebutton >/dev/null 2>&1 || true
"$ADB" shell pm grant "$PKG" android.permission.ACCESS_COARSE_LOCATION || true
"$ADB" shell pm grant "$PKG" android.permission.READ_CALENDAR || true
"$ADB" shell settings put system time_12_24 12 || true
# skip Android's one-time "Viewing full screen" notice (a real phone shows it once; tap Got it)
"$ADB" shell settings put secure immersive_mode_confirmations confirmed || true

"$ADB" shell cmd uimode night no
"$ADB" shell am force-stop "$PKG"
"$ADB" shell input keyevent KEYCODE_HOME
# the app asks for a fresh location on start; feed the emulator's GPS a few fixes while it waits
for i in $(seq 1 14); do "$ADB" emu geo fix 77.5946 12.9716 >/dev/null 2>&1 || true; pause 2; done
pause 3
shot home-light

"$ADB" shell cmd uimode night yes
pause 3
shot home-dark

# page 2: swipe left
"$ADB" shell input swipe 900 1500 150 1500 250
pause 2
shot page2-dark
"$ADB" shell input keyevent KEYCODE_HOME
pause 2

# search: swipe down in the middle of the screen
"$ADB" shell input swipe 540 900 540 1600 250
pause 2
shot search-dark
# Home closes search (Back would only close the keyboard first)
"$ADB" shell input keyevent KEYCODE_HOME
pause 1

"$ADB" shell cmd uimode night no
pause 2
# app options: long-press the first app on page 1
"$ADB" shell input swipe 175 1040 175 1040 900
pause 2
shot actions-light
"$ADB" shell input keyevent KEYCODE_BACK
pause 1

# settings: long-press the empty space right of the clock
"$ADB" shell input swipe 900 300 900 300 900
pause 2
shot settings-light
"$ADB" shell input keyevent KEYCODE_BACK
