# Architecture

Single-activity Android app in Kotlin with Jetpack Compose (no Material library).

```
MainActivity  (HOME + LAUNCHER intent filters, handles uiMode itself so theme changes animate)
 └─ SoftApp (Compose)          ui/HomeScreen.kt
     ├─ Home                   HorizontalPager of all apps (page 1 adds clock + Weather/Next), page-dot pill, dock
     ├─ Drawer (Search)        ui/Drawer.kt   all apps + search, also the "choose an app for the dock" picker
     ├─ ActionsSheet           hold an icon: page 1 / dock / app info / uninstall
     └─ SettingsSheet          ui/SettingsSheet.kt
HomeModel                       state holder (Compose state), runs work on lifecycleScope
 ├─ AppRepo / GlyphMap          data/Apps.kt      LauncherApps list, launch, first-run defaults
 ├─ WeatherRepo                 data/Weather.kt   Open-Meteo over HTTPS, 30-min cache in SharedPreferences
 ├─ CalendarRepo                data/Calendar.kt  CalendarContract.Instances, next 2 timed events
 └─ SystemBits                  intents, default-home check, notification shade, wallpaper bitmap
```

**Widget:** `SoftClockWidget` (AppWidgetProvider) with two RemoteViews layouts (white text with a dark shadow, or navy text). Two `TextClock`s keep the time live without any updates; the widget only refreshes every 30 minutes or when the Soft screen opens, to re-pick the text colour from `WallpaperColors`. `SetupActivity` is the app-list entry; `MainActivity` (the home screen) only has the HOME intent filter.

**Window:** transparent with `windowShowWallpaper`, so the phone's wallpaper shows through; the navigation bar is hidden with `WindowInsetsControllerCompat` (swipe from the edge shows it for a moment).

**Data flow:** `onResume` → refresh permissions, default-home state, apps, events, weather (if stale). A `LauncherApps.Callback` reloads the app list on install/uninstall. Pins and settings live in SharedPreferences.

**Hosting/scaling:** none. Runs on the phone; the only network call is the weather request.
