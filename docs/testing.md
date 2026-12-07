# Testing

**v1.3 (2026-11-28):** emulator with Soft already the home app and 3-button navigation, updated over the old version: home switched to style 2 right after the update (centred clock on the sharp wallpaper); swipe up opened the menu with real icons; pulling the list down, Back and Home closed it; holding an empty spot opened settings. No crashes. Screenshots: `v13-all.png`.

**v1.2 (2026-11-28):** on the emulator with gesture navigation and the phone's own home screen: opened Soft, tapped Add to home screen, accepted the launcher's prompt; the centred clock shows on the sharp wallpaper in light and dark; tapping the time opened the Clock app. Screenshots: `widget-all.png`. Not yet tried on a real Xiaomi.

**v1.1 (2026-11-28):** on the emulator switched to 3-button navigation and the default photo wallpaper: buttons hidden on home and hidden again after search/settings; wallpaper shows through; text turns white on the dark wallpaper; all 19 apps across 2 pages with names; page swipe; swipe-down search; hold-an-icon sheet; settings with Background, Phone buttons and the gesture tip. No crashes. Screenshots and `animation.mp4` updated.

**Done for v1 (2026-11-28):** built release and debug APKs (release passes lint-vital and R8); installed on an Android 16 emulator (Pixel 7 size, 1080 × 2400); set as default home; checked home, drawer, settings, light and dark, live weather for a Bengaluru location, next events from a demo calendar, and the settle-in/drawer animations (`docs/screenshots/animation.mp4`). No crashes in logcat.

Found and fixed while testing: weather failed on a phone with no saved location (now asks fused, then network, then GPS); empty spots flashed a "+" before apps loaded; the Files app showed a letter.

The emulator draws without a GPU, so its recording is choppy (about 4 fps); smoothness still needs checking on a real phone. `scripts/emulator-shots.sh` repeats the screenshot run; `scripts/compose-shots.py` builds the overview images.

**How to test again**

```bash
./gradlew assembleRelease
scripts/emulator-shots.sh app/build/outputs/apk/release/app-release.apk   # or by hand:
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell cmd role add-role-holder android.app.role.HOME com.bhargavangadi.soft
adb shell cmd uimode night yes   # dark; "no" for light
```

**Not covered yet:** real phones from different brands (Samsung, Xiaomi, OnePlus skins), Android 8–12, tablets, TalkBack walk-through, unit tests.
