# Design

Soft = neumorphism kept quiet: tiles are the same colour as the ground, lifted by a light shadow up-left and a dark shadow down-right. Same look as `phone-ui/home-screen/soft-kit`.

| Token | Light | Dark |
|---|---|---|
| Ground | `#E9E5DF` | `#252C3A` |
| Ink (text, glyphs) | `#22314F` | `#EEF0F4` |
| Muted text | `#4F586B` | `#A7AEBD` |
| Highlight shadow | white 90% | white 6% |
| Dark shadow | navy 17% | black 50% |
| Accent (event dot, cursor) | `#C98D5C` | `#D9A77D` |

**Type:** the phone's own sans font (Roboto, One UI Sans, etc.). Clock 76sp Light; tiles 12.5–17sp; nothing below 11sp.

**Shapes:** icons are squircles at 32% radius; widgets 28dp; pills fully round; dock 32dp.

**Motion** (all off when the phone's animator scale is 0)
- Settle-in: each element fades and rises 18dp, 45ms apart, 620ms, ease-out. Plays on cold start and on returning home from an app.
- Press: tile shrinks to 94% and sinks (shadows flatten, slight darkening), springy release.
- Search: fades in and drops down a tenth of the screen, 360ms.
- Pages: swipe left/right; the wallpaper scrolls a little with them.
- Light/dark: every colour cross-fades over 700ms.

**On your wallpaper (default):** tiles keep their Soft fill but drop the white highlight (it looks like a glow on photos) and use a soft black drop shadow. Text drawn straight on the wallpaper (clock, app names) is navy on light wallpapers and white with a soft shadow on dark ones, picked from the wallpaper's colours. App names are 11.5sp under each icon.

**Screens:** home pages (page 1 has clock and widgets), search (also the dock picker), app options sheet, settings sheet. Touch targets are at least 44dp; tiles have spoken labels for TalkBack.
