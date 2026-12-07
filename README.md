# Soft

A calm home screen for Android, two ways:

- **Soft clock widget** (for phones that should keep swipe gestures, like Xiaomi): a big centred clock and date on an otherwise empty home screen. Swipe up for all apps, no buttons.
- **Soft home screen** (style 2): an empty home with a centred date and clock on your wallpaper; swipe up for a dark app menu with real icons and search at the bottom. Installing an update changes it straight away.

![Soft home: centred clock, swipe-up app menu, settings](docs/screenshots/v13-all.png)

![Soft home screen, light and dark](docs/screenshots/home-both.png)

More: [all screens](docs/screenshots/all-screens.png) · [animation clip](docs/screenshots/animation.mp4)

- Clock, weather and your next calendar event
- Every app on swipeable pages with its name, like iPhone, plus a dock of 4
- No ◁ ○ □ buttons on the home screen, and a shortcut to swipe gestures everywhere
- Your wallpaper stays; text adapts to light or dark wallpapers
- Swipe down to search; hold an icon to move it, dock it or uninstall it
- Follows your phone's light/dark mode, with smooth colour fades
- Works with any app: well-known apps get matching Soft glyphs, the rest use their own one-colour icons
- No ads, no accounts, no tracking. The only network call is the weather (location rounded to ~10 km)

Built for Android 8 and newer; tested on Android 16 so far. iPhone doesn't allow replacing the home screen, so there's no iOS version.

## Install

Download `Soft-1.3.apk` (1.1 MB) from [Releases](https://github.com/bhargavang/soft-launcher/releases/latest), open it on your phone, allow the install, then press Home and choose **Soft → Always**. Full steps: [docs/setup.md](docs/setup.md).

## Build

```bash
./gradlew assembleRelease
```

## Docs

[PRD](docs/prd.md) · [Design](docs/design.md) · [Architecture](docs/architecture.md) · [Database](docs/database.md) · [API](docs/api.md) · [Agents](docs/agents.md) · [Plan](docs/plan.md) · [Setup](docs/setup.md) · [Features](docs/features.md) · [Security](docs/security.md) · [MCP](docs/mcp.md) · [Integrations](docs/integrations.md) · [Testing](docs/testing.md) · [Debugging](docs/debugging.md)

Weather data by [Open-Meteo.com](https://open-meteo.com) (CC BY 4.0).
