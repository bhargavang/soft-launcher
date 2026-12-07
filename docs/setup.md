# Setup

## Xiaomi / Redmi / POCO: clock widget with gestures (recommended there)

Xiaomi turns swipe gestures off whenever another app is the home screen, so on these phones keep Xiaomi's home and add the Soft clock:

1. Install `Soft-1.3.apk` from [Releases](https://github.com/bhargavang/soft-launcher/releases/latest) (allow installs from Files/Drive when asked).
2. Settings → Apps → Default apps → Home app → **System launcher**.
3. Settings → Home screen → System navigation → **Gestures**.
4. Settings → Home screen → Home screen → **With app drawer** (swipe up opens all apps).
5. Hold each icon on the home screen → **Remove** (apps stay in the drawer).
6. Open **Soft** from your apps → **Add to home screen**. Hold the clock to move it to the middle.

Menu names can differ a little between HyperOS versions. Soft's own screen lists these steps too.

## Install on a phone (no computer tools needed)

1. Download `Soft-1.3.apk` from [Releases](https://github.com/bhargavang/soft-launcher/releases/latest) and copy it to the phone (Google Drive, USB, or a chat with yourself).
2. Open it. Android asks to allow installs from that app (Files, Drive or Chrome): **Settings → Allow from this source**, then go back and tap **Install**.
3. Press the **Home** button. Android asks which home app to use: pick **Soft** → **Always**.
   (Or open Soft from the app list and tap **Make Soft your home screen**.)
4. Tap the weather and next-event tiles to allow location and calendar, if you want them.
5. The first time, Android says "Viewing full screen" (Soft hides the ◁ ○ □ buttons on home). Tap **Got it**.
6. Want no buttons in every app, like iPhone? Hold an empty spot → **Use swipe gestures everywhere** → choose Gesture navigation.

Updating from 1.0: just install 1.1 over it; your layout and settings stay.

To go back: long-press the Soft home screen → **Change home app**, or Settings → Apps → Default apps → Home app.

## Build it yourself (Mac)

Needs JDK 17+ and the Android SDK (`~/Library/Android/sdk`, with `platforms;android-36` and `build-tools;36.0.0`).

```bash
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties
./gradlew assembleRelease
```

The installer lands at `app/build/outputs/apk/release/app-release.apk`. It's signed with `keystore/soft-release.jks` when `keystore/keystore.properties` exists; otherwise with the debug key.

No environment variables or secrets are needed for a debug build. Never commit `keystore/`.
