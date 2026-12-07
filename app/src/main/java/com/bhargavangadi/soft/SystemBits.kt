package com.bhargavangadi.soft

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import androidx.compose.ui.graphics.toArgb
import com.bhargavangadi.soft.ui.DarkSoft
import com.bhargavangadi.soft.ui.LightSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/** Small jobs that talk to the rest of the phone. Every call fails quietly instead of crashing the home screen. */
object SystemBits {
    fun isDefaultHome(context: Context): Boolean {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName == context.packageName
    }

    fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }

    fun openClock(context: Context) = start(context, Intent(AlarmClock.ACTION_SHOW_ALARMS))

    fun openCalendar(context: Context, at: Long = System.currentTimeMillis()) {
        val uri = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").appendPath(at.toString()).build()
        start(context, Intent(Intent.ACTION_VIEW, uri))
    }

    fun webSearch(context: Context, query: String) {
        val ok = start(context, Intent(Intent.ACTION_WEB_SEARCH).putExtra("query", query))
        if (!ok) start(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))))
    }

    fun appInfo(context: Context, pkg: String) =
        start(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))

    fun homeSettings(context: Context) {
        if (!start(context, Intent(Settings.ACTION_HOME_SETTINGS))) start(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun uninstall(context: Context, pkg: String) =
        start(context, Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")))

    /**
     * True when the phone already uses swipe gestures (no ◁ ○ □ buttons).
     * Android stores this as navigation_mode (0 = 3 buttons, 1 = 2 buttons, 2 = gestures).
     * If a phone hides that value, assume gestures so we don't nag.
     */
    fun usesGestureNavigation(context: Context): Boolean = try {
        Settings.Secure.getInt(context.contentResolver, "navigation_mode", 2) == 2
    } catch (e: Exception) {
        true
    }

    /** Opens the phone's navigation settings where it can, else the main Settings screen. */
    fun openNavigationSettings(context: Context) {
        val tries = listOf(
            Intent().setClassName("com.android.settings", "com.android.settings.Settings\$SystemNavigationGestureSettingsActivity"),
            Intent().setClassName("com.android.settings", "com.android.settings.Settings\$NavigationBarSettingsActivity"),
            Intent("android.settings.GESTURE_SETTINGS"),
            Intent(Settings.ACTION_DISPLAY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        for (i in tries) if (start(context, i)) return
    }

    /** Draws the Soft ground (with its faint top-left light) at screen size and sets it for home and lock screen. */
    suspend fun applyWallpaper(context: Context, dark: Boolean): Boolean = withContext(Dispatchers.Default) {
        try {
            val dm = Resources.getSystem().displayMetrics
            val w = dm.widthPixels.coerceAtLeast(720)
            val h = dm.heightPixels.coerceAtLeast(1280)
            val c = if (dark) DarkSoft else LightSoft
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            canvas.drawColor(c.ground.toArgb())
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            val big = max(w, h).toFloat()
            p.shader = RadialGradient(0f, 0f, big * 0.95f, c.glow.toArgb(), c.glow.copy(alpha = 0f).toArgb(), Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
            p.shader = RadialGradient(w.toFloat(), h.toFloat(), big * 0.9f, c.shade.toArgb(), c.shade.copy(alpha = 0f).toArgb(), Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
            WallpaperManager.getInstance(context)
                .setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
            bmp.recycle()
            true
        } catch (e: Exception) {
            false
        }
    }
}
