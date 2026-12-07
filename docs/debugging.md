# Debugging

- **"Add to home screen" does nothing:** that home screen doesn't accept add requests from apps. Hold an empty spot → Widgets → Soft → Soft clock.
- **Clock text hard to read:** open Soft → Text colour → White or Dark (Auto re-checks the wallpaper every 30 minutes and whenever you open Soft).
- **See logs:** `adb logcat | grep -i soft`
- **Stuck with Soft as home and want out:** Settings → Apps → Default apps → Home app → pick your old launcher. Or long-press Soft's home screen → Change home app.
- **Weather says "Can't load weather":** location permission off, location turned off, or no internet. Tap the tile to retry.
- **Icons show letters instead of drawings:** the app has no Soft glyph and no themed icon (or the phone is older than Android 13). Add its package to `GlyphMap` in `data/Apps.kt`.
- **"Viewing full screen" message the first time:** Android shows it once when an app hides the buttons. Tap **Got it**.
- **Buttons show while typing in search:** Android brings them back with the keyboard; they hide again when you close search.
- **Clock or names hard to read:** your wallpaper is mixed light and dark. Hold an empty spot → Background → **Soft**, or pick a calmer wallpaper.
- **Notifications:** swipe down from the very top edge (swiping down in the middle opens search).
- **No shadows on Android 8.x:** expected; those versions can't draw shadows on shapes, so tiles get a thin outline.
- **Update won't install over the old version:** it was signed with a different key. Always build releases with the key in `keystore/`.
