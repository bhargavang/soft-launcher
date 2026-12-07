# PRD: Soft launcher

**Problem:** making an Android phone look calm and consistent takes hours of manual setup (wallpaper, icon packs, KWGT widgets), and it breaks when you switch light/dark mode or change phones.

**Users:** Android owners who want a quiet, minimal home screen without tinkering. First user: Bhargav.

**Goal:** install one app, pick it as the home app, and the whole home screen turns into the Soft design. It follows the phone's light/dark mode on its own.

**In scope (v1)**
- iPhone-style home: every app is on the home pages with its name (swipe left/right), a dock of 4, page dots. Page 1 also has the clock, weather and next event.
- Your own wallpaper stays; Soft draws its tiles and widgets on top (or a plain Soft background if you prefer).
- Android's ◁ ○ □ buttons are hidden on the home screen, plus a shortcut to turn on gesture navigation everywhere.
- Swipe down to search apps; web search when no app matches.
- Any app works: well-known apps get a Soft glyph, others use their own themed (one-colour) icon or first letter.
- Hold an icon: move to page 1, put in dock, app info, uninstall. Hold an empty spot for settings.
- Light/dark follows the system (or forced), with smooth colour transitions.
- Optional: lock screen wallpaper that follows light/dark.
- Motion: settle-in on return home, press-to-sink icons, drawer slide, colour fade. Off when the phone's animations are off.

**Non-goals (v1):** iPhone (iOS doesn't allow replacing the home screen), widgets from other apps, folders, drag-and-drop arranging, notification badges, Play Store listing, work-profile apps.

**v1.3 (2026-11-28):** after updating to 1.2 nothing changed on his phone (Soft was still the home app, and 1.2 only added the widget). So Soft's own home screen is now style 2 itself: empty, centred date and clock, swipe up for a dark menu with real icons, search at the bottom. The page grid, dock, tiles and hidden-button mode are gone. On Xiaomi the buttons stay with Soft as home.

**v1.2 (2026-11-28):** on his Xiaomi the buttons couldn't go away (HyperOS blocks gestures with any other home app) and the all-apps grid looked crowded. He chose an empty home screen with swipe-up for apps and gestures like iPhone, so Soft now also ships a **centred clock widget** (style 2) for Xiaomi's own home screen, plus an app screen with gesture steps. The Soft home screen stays for phones that allow gestures.

**v1.1 (2026-11-28):** Bhargav asked for no visible buttons (like iPhone), every app visible, and his own wallpaper kept with Soft's UI on top.
