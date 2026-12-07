package com.bhargavangadi.soft

import android.Manifest
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.AdaptiveIconDrawable
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import com.bhargavangadi.soft.data.AppEntry
import com.bhargavangadi.soft.data.AppRepo
import com.bhargavangadi.soft.data.CalEvent
import com.bhargavangadi.soft.data.CalendarRepo
import com.bhargavangadi.soft.data.WeatherRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

enum class Overlay { None, Search, Settings }

/**
 * Everything the home screen shows, kept in one place. All slow work runs off the main thread.
 * Like an iPhone, every app lives on the home pages ([pageApps]); the 4 [dock] apps stay at the bottom.
 */
class HomeModel(private val context: Context, private val scope: CoroutineScope) {
    private val prefs = context.getSharedPreferences("soft", Context.MODE_PRIVATE)
    private val repo = AppRepo(context)
    private val icons = ConcurrentHashMap<String, Any>()
    private val none = Any()
    private var weatherTriedAt = 0L

    var apps by mutableStateOf<List<AppEntry>>(emptyList()); private set
    var dock by mutableStateOf<List<AppEntry?>>(List(4) { null }); private set
    var pageApps by mutableStateOf<List<AppEntry>>(emptyList()); private set
    var loaded by mutableStateOf(false); private set
    var weather by mutableStateOf(WeatherRepo.cached(prefs)); private set
    var weatherFailed by mutableStateOf(false); private set
    var events by mutableStateOf<List<CalEvent>>(emptyList()); private set
    var hasLocation by mutableStateOf(false); private set
    var hasCalendar by mutableStateOf(false); private set
    var isDefault by mutableStateOf(true); private set
    var themeMode by mutableStateOf(prefs.getString("theme", "auto") ?: "auto"); private set
    /** "wallpaper" shows the phone's own wallpaper behind Soft; "soft" draws the plain Soft ground. */
    var background by mutableStateOf(prefs.getString("background", "wallpaper") ?: "wallpaper"); private set
    var hideNav by mutableStateOf(false); private set
    var wallSync by mutableStateOf(prefs.getBoolean("wallSync", false)); private set
    var hintSeen by mutableStateOf(prefs.getBoolean("hintSeen", false)); private set
    /** True when the current wallpaper is light enough for dark text on top of it. */
    var wallpaperIsLight by mutableStateOf(false); private set
    var gestureNav by mutableStateOf(true); private set
    var riseKey by mutableIntStateOf(0); private set
    /** auto | light | dark, shared with the Soft clock widget. */
    var clockText by mutableStateOf(SoftClockWidget.textMode(context)); private set
    var goHomeKey by mutableIntStateOf(0); private set
    /** Bumps on every resume, so the nav buttons get hidden again after visiting another app. */
    var resumeKey by mutableIntStateOf(0); private set

    var overlay by mutableStateOf(Overlay.None)
    var searchFocus by mutableStateOf(false)
    /** Long-pressed app whose options sheet is open. */
    var actionsFor by mutableStateOf<AppEntry?>(null)
    /** App waiting to be dropped into a dock spot (after "Put in dock"). */
    var dockPick by mutableStateOf<AppEntry?>(null)
    /** Dock spot waiting for an app chosen in search (after long-pressing a dock icon). */
    var dockSlotPick by mutableStateOf<Int?>(null)

    /** Called on every resume. [cameBack] replays the settle-in animation when returning from another app. */
    fun onResume(cameBack: Boolean) {
        hasLocation = granted(Manifest.permission.ACCESS_COARSE_LOCATION)
        hasCalendar = granted(Manifest.permission.READ_CALENDAR)
        isDefault = SystemBits.isDefaultHome(context)
        gestureNav = SystemBits.usesGestureNavigation(context)
        readWallpaperBrightness()
        clockText = SoftClockWidget.textMode(context)
        reloadApps()
        refreshEvents()
        refreshWeather(force = false)
        if (cameBack) riseKey++
        resumeKey++
    }

    /** Pressing Home while already home: close everything and go back to page 1. */
    fun onHomePressed() {
        closeOverlays()
        goHomeKey++
    }

    fun reloadApps() {
        scope.launch {
            val list = withContext(Dispatchers.IO) { repo.load() }
            val byKey = list.associateBy { it.key }
            var dockKeys = prefs.getString("dock", null)?.split('|')
            if (dockKeys == null || dockKeys.size != 4) {
                val (d, g) = withContext(Dispatchers.IO) { repo.defaults(list) }
                dockKeys = d
                // first run: the common apps lead page 1, then everything else A to Z
                prefs.edit().putString("dock", d.joinToString("|")).putString("order", g.joinToString("|")).apply()
            }
            val dockSet = dockKeys.toSet()
            val saved = (prefs.getString("order", null) ?: prefs.getString("grid", null) ?: "")
                .split('|').filter { it.isNotEmpty() && it in byKey && it !in dockSet }.distinct()
            val savedSet = saved.toSet()
            val newOnes = list.filter { it.key !in savedSet && it.key !in dockSet }.map { it.key }
            val order = saved + newOnes
            if (newOnes.isNotEmpty()) prefs.edit().putString("order", order.joinToString("|")).apply()
            apps = list
            dock = dockKeys.map { byKey[it] }
            pageApps = order.mapNotNull { byKey[it] }
            loaded = true
        }
    }

    fun launch(app: AppEntry) {
        if (!repo.launch(app)) reloadApps()
    }

    fun openSearch() {
        searchFocus = true
        overlay = Overlay.Search
        if (!hintSeen) {
            hintSeen = true
            prefs.edit().putBoolean("hintSeen", true).apply()
        }
    }

    fun moveToFront(app: AppEntry) {
        saveOrder(listOf(app) + pageApps.filter { it.key != app.key })
        actionsFor = null
    }

    /** Puts [app] in dock spot [index]; the app that was there goes to the front of page 1. */
    fun putInDock(app: AppEntry, index: Int) {
        val old = dock[index]
        dock = dock.toMutableList().also { it[index] = app }
        prefs.edit().putString("dock", dock.joinToString("|") { it?.key ?: "" }).apply()
        val rest = pageApps.filter { it.key != app.key }
        saveOrder(if (old != null) listOf(old) + rest else rest)
        dockPick = null
        dockSlotPick = null
        closeOverlays()
    }

    private fun saveOrder(order: List<AppEntry>) {
        pageApps = order
        prefs.edit().putString("order", order.joinToString("|") { it.key }).apply()
    }

    fun closeOverlays() {
        overlay = Overlay.None
        searchFocus = false
        actionsFor = null
        dockPick = null
        dockSlotPick = null
    }

    fun setTheme(mode: String) {
        themeMode = mode
        prefs.edit().putString("theme", mode).apply()
    }

    fun chooseBackground(mode: String) {
        background = mode
        prefs.edit().putString("background", mode).apply()
        if (mode == "wallpaper" && wallSync) setWallpaperSync(false, false)
    }

    fun chooseHideNav(on: Boolean) {
        hideNav = on
        prefs.edit().putBoolean("hideNav", on).apply()
    }

    fun setWallpaperSync(on: Boolean, dark: Boolean) {
        wallSync = on
        prefs.edit().putBoolean("wallSync", on).remove("wallMode").apply()
        if (on) onDarkChanged(dark)
    }

    /** Keeps the system wallpaper in step with light/dark, only when the user turned that on. */
    fun onDarkChanged(dark: Boolean) {
        if (!wallSync || background != "soft") return
        val want = if (dark) "dark" else "light"
        if (prefs.getString("wallMode", null) == want) return
        scope.launch {
            if (SystemBits.applyWallpaper(context, dark)) prefs.edit().putString("wallMode", want).apply()
        }
    }

    /** Reads whether the wallpaper is light or dark, so text on top of it stays readable. */
    private fun readWallpaperBrightness() {
        scope.launch {
            wallpaperIsLight = withContext(Dispatchers.IO) {
                try {
                    if (Build.VERSION.SDK_INT < 27) return@withContext false
                    val colors = WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                        ?: return@withContext false
                    if (Build.VERSION.SDK_INT >= 31) {
                        colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
                    } else {
                        ColorUtils.calculateLuminance(colors.primaryColor.toArgb()) > 0.6
                    }
                } catch (e: Exception) {
                    false
                }
            }
        }
    }

    fun refreshEvents() {
        if (!hasCalendar) {
            events = emptyList()
            return
        }
        scope.launch { events = withContext(Dispatchers.IO) { CalendarRepo.next(context) } }
    }

    /** Fetches at most every 30 minutes, and never more than once every 5 minutes after a failure. */
    fun refreshWeather(force: Boolean) {
        if (!hasLocation) return
        val now = System.currentTimeMillis()
        val fresh = weather?.let { now - it.at < 30 * 60_000 } ?: false
        if (!force && (fresh || now - weatherTriedAt < 5 * 60_000)) return
        weatherTriedAt = now
        scope.launch {
            val w = WeatherRepo.fetch(context)
            if (w != null) {
                weather = w
                weatherFailed = false
                WeatherRepo.save(prefs, w)
            } else {
                weatherFailed = weather == null
            }
        }
    }

    fun cachedIcon(app: AppEntry): ImageBitmap? = icons[app.key] as? ImageBitmap
    fun iconChecked(app: AppEntry): Boolean = icons.containsKey(app.key)

    /**
     * The app's own one-colour "themed icon" (Android 13+), so any app fits the Soft look.
     * Returns null when the app has none; the tile then shows the app's first letter.
     */
    fun monochrome(app: AppEntry): ImageBitmap? {
        icons[app.key]?.let { return it as? ImageBitmap }
        val result: ImageBitmap? = try {
            if (Build.VERSION.SDK_INT < 33) null
            else {
                val mono = (app.info.getIcon(0) as? AdaptiveIconDrawable)?.monochrome
                if (mono == null) null
                else {
                    val s = (40 * context.resources.displayMetrics.density).toInt().coerceAtLeast(48)
                    val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
                    val pad = s / 4
                    mono.setBounds(-pad, -pad, s + pad, s + pad)
                    mono.draw(android.graphics.Canvas(bmp))
                    bmp.asImageBitmap()
                }
            }
        } catch (e: Exception) {
            null
        }
        icons[app.key] = result ?: none
        return result
    }

    fun chooseClockText(mode: String) {
        clockText = mode
        SoftClockWidget.setTextMode(context, mode)
    }

    private val fullIcons = ConcurrentHashMap<String, ImageBitmap>()

    fun cachedFullIcon(app: AppEntry): ImageBitmap? = fullIcons[app.key]

    /** The app's real icon, shaped by the phone (circle, squircle…), as a bitmap for the menu. */
    fun fullIcon(app: AppEntry): ImageBitmap? {
        fullIcons[app.key]?.let { return it }
        return try {
            val px = (52 * context.resources.displayMetrics.density).toInt().coerceAtLeast(96)
            val d = app.info.getIcon(context.resources.displayMetrics.densityDpi)
            d.toBitmap(px, px).asImageBitmap().also { fullIcons[app.key] = it }
        } catch (e: Exception) {
            null
        }
    }

    private fun granted(p: String) = context.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED
}
