package com.bhargavangadi.soft.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * The raised look: the surface is the same colour as the ground, with a light shadow up-left and a dark one down-right.
 * [press] (0..1) flattens it, so a tapped tile looks pushed into the surface.
 * Android 8.x can't draw these shadows on shapes, so there it gets a thin outline instead.
 */
fun Modifier.softRaised(
    c: SoftColors,
    radius: Dp,
    depth: Dp = 7.dp,
    blur: Dp = 14.dp,
    press: Float = 0f,
): Modifier = drawBehind {
    val r = radius.toPx()
    val d = depth.toPx() * (1f - 0.8f * press)
    val b = (blur.toPx() * (1f - 0.5f * press)).coerceAtLeast(1f)
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.color = c.ground.toArgb()
        if (depth.value <= 0f) {
            // flat button (the dock): no shadows, only the pressed darkening
            if (press > 0f) {
                p.color = c.lo.copy(alpha = c.lo.alpha * 0.5f * press).toArgb()
                nc.drawRoundRect(0f, 0f, size.width, size.height, r, r, p)
            }
        } else if (Build.VERSION.SDK_INT >= 28) {
            p.setShadowLayer(b, -d, -d, c.hi.toArgb())
            nc.drawRoundRect(0f, 0f, size.width, size.height, r, r, p)
            p.setShadowLayer(b, d, d, c.lo.toArgb())
            nc.drawRoundRect(0f, 0f, size.width, size.height, r, r, p)
            p.clearShadowLayer()
            if (press > 0f) {
                p.color = c.lo.copy(alpha = c.lo.alpha * 0.35f * press).toArgb()
                nc.drawRoundRect(0f, 0f, size.width, size.height, r, r, p)
            }
        } else {
            nc.drawRoundRect(0f, 0f, size.width, size.height, r, r, p)
            p.style = android.graphics.Paint.Style.STROKE
            p.strokeWidth = 1.dp.toPx()
            p.color = c.lo.toArgb()
            nc.drawRoundRect(0f, 0f, size.width, size.height, r, r, p)
        }
    }
}

/** A raised, tappable tile that sinks and shrinks a little while pressed. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SoftTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    radius: Dp,
    depth: Dp = 7.dp,
    blur: Dp = 14.dp,
    label: String? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = LocalSoft.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
        label = "press",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                val s = 1f - 0.06f * press
                scaleX = s
                scaleY = s
            }
            .softRaised(c, radius, depth, blur, press)
            .clip(RoundedCornerShape(radius))
            .combinedClickable(
                interactionSource = source,
                indication = null,
                role = Role.Button,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** Text without Material: one line by default, cut with … when it doesn't fit. */
@Composable
fun T(
    text: String,
    size: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal,
    maxLines: Int = 1,
    align: TextAlign = TextAlign.Start,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    shadow: Shadow? = null,
) {
    BasicText(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            color = color,
            fontSize = size,
            fontWeight = weight,
            textAlign = align,
            letterSpacing = letterSpacing,
            lineHeight = lineHeight,
            shadow = shadow,
        ),
    )
}

/** A row of choices inside one raised pill; the chosen one fills with ink. */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalSoft.current
    Row(
        modifier = modifier
            .softRaised(c, 16.dp, depth = 4.dp, blur = 10.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val isOn = i == selected
            val bg by animateColorAsState(if (isOn) c.ink else Color.Transparent, tween(220), label = "seg")
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .selectable(selected = isOn, role = Role.RadioButton, onClick = { onSelect(i) })
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                T(label, 15.sp, if (isOn) c.ground else c.muted, weight = FontWeight.Medium)
            }
        }
    }
}

private val Settle = CubicBezierEasing(0.2f, 0.75f, 0.2f, 1f)

/**
 * The "settle in" entrance: fades in and rises 18dp, staggered by [index]. Replays whenever [key] changes.
 * ModulateAlpha keeps the tile shadows from being clipped while it fades.
 */
@Composable
fun Modifier.rise(index: Int, key: Int, enabled: Boolean): Modifier {
    val p = remember { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(key, enabled) {
        if (!enabled) {
            p.snapTo(1f)
            return@LaunchedEffect
        }
        p.snapTo(0f)
        delay(index * 45L)
        p.animateTo(1f, tween(620, easing = Settle))
    }
    return this.graphicsLayer {
        alpha = p.value
        translationY = (1f - p.value) * 18.dp.toPx()
        val s = 0.97f + 0.03f * p.value
        scaleX = s
        scaleY = s
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }
}
