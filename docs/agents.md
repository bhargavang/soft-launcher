# Agents

**For AI coding agents**
- Kotlin + Compose only; no Material library. Use `SoftTile`, `softRaised`, `T`, `Glyph` from `ui/Soft.kt` and `ui/Glyphs.kt` for anything new.
- Colours only from `SoftColors` (`ui/Theme.kt`). Keep light and dark in step.
- Never block the main thread: IO goes through `HomeModel` with `Dispatchers.IO`.
- Every system call must fail quietly (see `SystemBits`); a launcher that crashes leaves the user without a home screen.
- Ask before any commit, push or release. Never commit `keystore/`.

**In the product:** no AI features.
