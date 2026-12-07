package com.bhargavangadi.soft.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The Soft palette. [hi] and [lo] are the two shadows that make a tile look raised. */
@Immutable
data class SoftColors(
    val ground: Color,
    val ink: Color,
    val muted: Color,
    val hi: Color,
    val lo: Color,
    val accent: Color,
    val glow: Color,
    val shade: Color,
    val dark: Boolean,
)

val LightSoft = SoftColors(
    ground = Color(0xFFE9E5DF),
    ink = Color(0xFF22314F),
    muted = Color(0xFF4F586B),
    hi = Color(0xE6FFFFFF),
    lo = Color(0x2B22314F),
    accent = Color(0xFFC98D5C),
    glow = Color(0x47FFFFFF),
    shade = Color(0x0D22314F),
    dark = false,
)

val DarkSoft = SoftColors(
    ground = Color(0xFF252C3A),
    ink = Color(0xFFEEF0F4),
    muted = Color(0xFFA7AEBD),
    hi = Color(0x0FFFFFFF),
    lo = Color(0x80000000),
    accent = Color(0xFFD9A77D),
    glow = Color(0x09FFFFFF),
    shade = Color(0x2E000000),
    dark = true,
)

val LocalSoft = staticCompositionLocalOf { LightSoft }

/** Every colour eases to the new palette when light/dark changes, so the switch feels like a fade, not a cut. */
@Composable
fun animatedSoft(dark: Boolean, durationMs: Int): SoftColors {
    val t = if (dark) DarkSoft else LightSoft
    val spec = tween<Color>(durationMs)
    return SoftColors(
        ground = animateColorAsState(t.ground, spec, label = "ground").value,
        ink = animateColorAsState(t.ink, spec, label = "ink").value,
        muted = animateColorAsState(t.muted, spec, label = "muted").value,
        hi = animateColorAsState(t.hi, spec, label = "hi").value,
        lo = animateColorAsState(t.lo, spec, label = "lo").value,
        accent = animateColorAsState(t.accent, spec, label = "accent").value,
        glow = animateColorAsState(t.glow, spec, label = "glow").value,
        shade = animateColorAsState(t.shade, spec, label = "shade").value,
        dark = dark,
    )
}

/** Text drawn straight on the wallpaper (clock, app names): dark on light wallpapers, white with a soft shadow on the rest. */
@Immutable
data class WallText(val main: Color, val soft: Color, val shadow: androidx.compose.ui.graphics.Shadow?)

val LocalWallText = staticCompositionLocalOf { WallText(LightSoft.ink, LightSoft.muted, null) }
