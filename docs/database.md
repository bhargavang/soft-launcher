# Database

No database. SharedPreferences file `soft`:

| Key | Value |
|---|---|
| `dock` | The 4 dock apps as `|`-separated component names |
| `order` | Order of every other app across the home pages (new apps go at the end) |
| `background` | `wallpaper` (your wallpaper) or `soft` (plain Soft ground) |
| `hideNav` | Hide ◁ ○ □ on the home screen (default on) |
| `theme` | `auto`, `light` or `dark` |
| `wallSync`, `wallMode` | Lock screen wallpaper sync on/off, and which mode was last applied |
| `hintSeen` | Hides the first-run gesture hint |
| `weather` | Last weather JSON with timestamp |

Backups: Android Auto Backup (`allowBackup=true`) restores these on a new phone signed into the same Google account. Pins that point to apps not installed show as empty spots.
