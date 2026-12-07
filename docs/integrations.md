# Integrations

| Service | Used for | If it fails |
|---|---|---|
| Open-Meteo API | Weather tile | Shows last good weather, or "Can't load weather". Retries at most every 5 minutes. |
| Android LocationManager | Rough location for weather | No location → weather shows "Can't load weather". |
| CalendarContract | Next two events | No permission → "Tap to show your next event"; error → empty. |
| LauncherApps | App list and launching | An app that won't open triggers a list reload. |
| WallpaperManager | Reads wallpaper colours (text colour), scrolls it with pages, optional Soft lock screen | Fails quietly; text falls back to white with a shadow. |
| navigation_mode setting | Shows the gesture-navigation tip only on phones with buttons | If a phone hides it, the tip is skipped. |
