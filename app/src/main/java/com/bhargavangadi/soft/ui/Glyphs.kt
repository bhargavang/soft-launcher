package com.bhargavangadi.soft.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Monoline 24x24 drawings, the same set as the design kit. Names say what an app does, never a brand. */
object Glyphs {
    private class P(val d: String, val w: Float = 1.7f)

    private fun circle(cx: Float, cy: Float, r: Float) =
        P("M${cx - r},$cy a$r,$r 0 1,0 ${2 * r},0 a$r,$r 0 1,0 ${-2 * r},0")

    private fun rect(x: Float, y: Float, w: Float, h: Float, r: Float) = P(
        "M${x + r},$y h${w - 2 * r} a$r,$r 0 0 1 $r,$r v${h - 2 * r} a$r,$r 0 0 1 ${-r},$r " +
            "h${-(w - 2 * r)} a$r,$r 0 0 1 ${-r},${-r} v${-(h - 2 * r)} a$r,$r 0 0 1 $r,${-r} z"
    )

    private val paths: Map<String, List<P>> = mapOf(
        "phone" to listOf(P("M6.5 3.5h3l1.5 4.5-2 1.3a11 11 0 0 0 5.7 5.7l1.3-2 4.5 1.5v3a2 2 0 0 1-2 2A16 16 0 0 1 4.5 5.5a2 2 0 0 1 2-2z")),
        "messages" to listOf(P("M20 12a8 8 0 0 1-11.6 7.1L4 20l1-4.2A8 8 0 1 1 20 12z")),
        "chat" to listOf(P("M4 6.5A2.5 2.5 0 0 1 6.5 4h11A2.5 2.5 0 0 1 20 6.5v8a2.5 2.5 0 0 1-2.5 2.5H10l-4.5 3.5V17A2.5 2.5 0 0 1 4 14.5z"), P("M8 9h8M8 12.5h5")),
        "browser" to listOf(circle(12f, 12f, 8.5f), P("M15.5 8.5l-2 5-5 2 2-5z")),
        "camera" to listOf(P("M4 8.5a2 2 0 0 1 2-2h2l1.5-2h5l1.5 2h2a2 2 0 0 1 2 2V17a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2z"), circle(12f, 12.5f, 3.5f)),
        "mail" to listOf(rect(3f, 5f, 18f, 14f, 3f), P("M4 7.5l8 6 8-6")),
        "calendar" to listOf(rect(3.5f, 5f, 17f, 15f, 3f), P("M3.5 10h17M8 3v4M16 3v4")),
        "photos" to listOf(rect(3.5f, 4.5f, 17f, 15f, 3f), circle(9f, 9.5f, 1.6f), P("M4 17l5-5 4 4 3-3 4 4")),
        "maps" to listOf(P("M12 21s-6.5-5.6-6.5-11a6.5 6.5 0 0 1 13 0c0 5.4-6.5 11-6.5 11z"), circle(12f, 10f, 2.3f)),
        "music" to listOf(P("M9 18V6l10-2v12"), circle(6.5f, 18f, 2.5f), circle(16.5f, 16f, 2.5f)),
        "video" to listOf(rect(3f, 5.5f, 18f, 13f, 3.5f), P("M10.5 9.5v5l4.2-2.5z")),
        "notes" to listOf(rect(5f, 3.5f, 14f, 17f, 2.5f), P("M8.5 8.5h7M8.5 12h7M8.5 15.5h4")),
        "clock" to listOf(circle(12f, 12f, 8.5f), P("M12 7.5V12l3 2")),
        "settings" to listOf(P("M4 7h10M18 7h2M4 17h4M12 17h8"), circle(16f, 7f, 2f), circle(10f, 17f, 2f)),
        "files" to listOf(P("M3.5 7.5a2 2 0 0 1 2-2h4l2 2h7a2 2 0 0 1 2 2v7.5a2 2 0 0 1-2 2h-13a2 2 0 0 1-2-2z")),
        "calculator" to listOf(rect(5f, 3f, 14f, 18f, 3f), P("M8.5 7.5h7"), P("M8.7 12h0.01M12 12h0.01M15.3 12h0.01M8.7 16h0.01M12 16h0.01M15.3 16h0.01", 2.6f)),
        "wallet" to listOf(P("M4 7.5A2.5 2.5 0 0 1 6.5 5H17v3"), rect(4f, 8f, 16f, 11f, 2.5f), P("M16 13.5h0.01", 2.6f)),
        "shop" to listOf(P("M5.5 8h13l-1 11.5a1.5 1.5 0 0 1-1.5 1.5H8a1.5 1.5 0 0 1-1.5-1.5z"), P("M9 10V7a3 3 0 0 1 6 0v3")),
        "food" to listOf(P("M4 12h16a8 8 0 0 1-16 0z"), P("M9 8.5c0-1.5 1.5-1.5 1.5-3.5M13.5 8.5c0-1.5 1.5-1.5 1.5-3.5")),
        "ride" to listOf(P("M4.5 16.5V12l2-5h11l2 5v4.5z"), P("M4.5 12h15"), circle(8f, 16.5f, 1.8f), circle(16f, 16.5f, 1.8f)),
        "code" to listOf(P("M8.5 8l-4 4 4 4M15.5 8l4 4-4 4M13.5 5.5l-3 13")),
        "work" to listOf(rect(3.5f, 7.5f, 17f, 12f, 2.5f), P("M9 7.5V6a1.5 1.5 0 0 1 1.5-1.5h3A1.5 1.5 0 0 1 15 6v1.5M3.5 12.5h17")),
        "book" to listOf(P("M5 5.5A1.5 1.5 0 0 1 6.5 4H19v14H6.5A1.5 1.5 0 0 0 5 19.5z"), P("M5 19.5A1.5 1.5 0 0 0 6.5 21H19v-3")),
        "contacts" to listOf(circle(12f, 8.5f, 3.5f), P("M5 19.5a7 7 0 0 1 14 0")),
        "health" to listOf(P("M12 19.5s-7-4.2-7-9.5A3.8 3.8 0 0 1 12 8a3.8 3.8 0 0 1 7 2c0 5.3-7 9.5-7 9.5z")),
        "downloads" to listOf(P("M12 4v11M7.5 10.5L12 15l4.5-4.5M5 19.5h14")),
        "apps" to listOf(rect(4f, 4f, 6.5f, 6.5f, 2f), rect(13.5f, 4f, 6.5f, 6.5f, 2f), rect(4f, 13.5f, 6.5f, 6.5f, 2f), rect(13.5f, 13.5f, 6.5f, 6.5f, 2f)),
        "weather" to listOf(circle(9f, 8f, 3f), P("M9 2.5v1M3.5 8h1M5.1 4.1l0.7 0.7M12.9 4.1l-0.7 0.7"), P("M8.5 20h8a3.5 3.5 0 0 0 0-7 5 5 0 0 0-9.4 1.6A2.8 2.8 0 0 0 8.5 20z")),
        "search" to listOf(circle(11f, 11f, 6.5f), P("M16 16l4 4")),
        "plus" to listOf(P("M12 6v12M6 12h12")),
        "up" to listOf(P("M6 14l6-6 6 6", 2f)),
    )

    private val cache = HashMap<String, ImageVector>()

    fun get(name: String): ImageVector = cache.getOrPut(name) {
        val parts = paths[name] ?: paths.getValue("apps")
        ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .apply {
                for (p in parts) {
                    addPath(
                        pathData = addPathNodes(p.d),
                        fill = null,
                        stroke = SolidColor(Color.Black),
                        strokeLineWidth = p.w,
                        strokeLineCap = StrokeCap.Round,
                        strokeLineJoin = StrokeJoin.Round,
                    )
                }
            }
            .build()
    }
}

@Composable
fun Glyph(name: String, size: Dp, tint: Color, modifier: Modifier = Modifier) {
    Image(
        painter = rememberVectorPainter(Glyphs.get(name)),
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tint),
    )
}
