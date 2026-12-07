package com.bhargavangadi.soft.data

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.provider.MediaStore

/** One launchable app. [key] is its component name, which is what gets saved for pinned spots. */
class AppEntry(val key: String, val label: String, val pkg: String, val info: LauncherActivityInfo)

class AppRepo(private val context: Context) {
    private val launcher = context.getSystemService(LauncherApps::class.java)

    fun load(): List<AppEntry> =
        launcher.getActivityList(null, Process.myUserHandle())
            .filter { it.componentName.packageName != context.packageName }
            .map { AppEntry(it.componentName.flattenToString(), it.label.toString(), it.componentName.packageName, it) }
            .sortedBy { it.label.lowercase() }

    /** Returns false when the app is gone or refuses to start. */
    fun launch(app: AppEntry): Boolean = try {
        launcher.startMainActivity(app.info.componentName, app.info.user, null, null)
        true
    } catch (e: Exception) {
        false
    }

    /** First run: phone, messages, browser and camera in the dock; common apps in the grid; the rest A to Z. */
    fun defaults(apps: List<AppEntry>): Pair<List<String>, List<String>> {
        val pm = context.packageManager
        fun byIntent(i: Intent): AppEntry? =
            pm.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
                ?.let { p -> apps.firstOrNull { it.pkg == p } }
        fun byPkg(vararg p: String): AppEntry? = p.firstNotNullOfOrNull { pk -> apps.firstOrNull { it.pkg == pk } }

        val dock = listOf(
            byIntent(Intent(Intent.ACTION_DIAL)) ?: byPkg("com.google.android.dialer", "com.samsung.android.dialer", "com.android.dialer"),
            byIntent(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))) ?: byPkg("com.google.android.apps.messaging", "com.samsung.android.messaging"),
            byIntent(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.example.com"))) ?: byPkg("com.android.chrome", "org.mozilla.firefox", "com.sec.android.app.sbrowser"),
            byIntent(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)) ?: byPkg("com.google.android.GoogleCamera", "com.sec.android.app.camera", "com.android.camera2"),
        )
        val grid = mutableListOf(
            byPkg("com.google.android.gm", "com.microsoft.office.outlook", "com.samsung.android.email.provider"),
            byPkg("com.google.android.calendar", "com.samsung.android.calendar"),
            byPkg("com.google.android.apps.photos", "com.sec.android.gallery3d", "com.miui.gallery", "com.coloros.gallery3d", "com.oneplus.gallery"),
            byPkg("com.google.android.apps.maps"),
            byPkg("com.spotify.music", "com.google.android.apps.youtube.music", "com.jio.media.jiobeats"),
            byPkg("com.google.android.keep", "com.samsung.android.app.notes"),
            byPkg("com.whatsapp", "org.telegram.messenger"),
            byPkg("com.android.settings"),
        )
        val taken = (dock + grid).filterNotNull().map { it.key }.toMutableSet()
        val rest = apps.filter { it.key !in taken }.iterator()
        for (i in grid.indices) {
            if (grid[i] == null && rest.hasNext()) grid[i] = rest.next()
        }
        return dock.map { it?.key ?: "" } to grid.map { it?.key ?: "" }
    }
}

/** Well-known apps get a matching Soft glyph; everything else uses its own themed icon or its first letter. */
object GlyphMap {
    private val map: Map<String, String> = buildMap {
        fun add(glyph: String, vararg pkgs: String) = pkgs.forEach { put(it, glyph) }
        add("phone", "com.google.android.dialer", "com.android.dialer", "com.samsung.android.dialer", "com.oneplus.dialer")
        add("messages", "com.google.android.apps.messaging", "com.samsung.android.messaging", "com.android.mms")
        add("chat", "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger", "com.discord", "org.thoughtcrime.securesms")
        add("browser", "com.android.chrome", "org.mozilla.firefox", "com.brave.browser", "com.sec.android.app.sbrowser", "com.microsoft.emmx", "com.opera.browser", "com.duckduckgo.mobile.android")
        add("camera", "com.google.android.GoogleCamera", "com.android.camera", "com.android.camera2", "com.sec.android.app.camera", "com.oneplus.camera", "com.oplus.camera", "com.motorola.camera3", "com.nothing.camera", "com.snapchat.android")
        add("mail", "com.google.android.gm", "com.microsoft.office.outlook", "com.samsung.android.email.provider", "ch.protonmail.android")
        add("calendar", "com.google.android.calendar", "com.samsung.android.calendar")
        add("photos", "com.google.android.apps.photos", "com.sec.android.gallery3d", "com.miui.gallery", "com.oneplus.gallery", "com.coloros.gallery3d", "com.instagram.android")
        add("maps", "com.google.android.apps.maps")
        add("music", "com.spotify.music", "com.google.android.apps.youtube.music", "com.jio.media.jiobeats", "com.gaana")
        add("video", "com.google.android.youtube", "com.netflix.mediaclient", "in.startv.hotstar", "com.amazon.avod.thirdpartyclient")
        add("notes", "com.google.android.keep", "com.samsung.android.app.notes", "notion.id")
        add("clock", "com.google.android.deskclock", "com.sec.android.app.clockpackage", "com.android.deskclock")
        add("settings", "com.android.settings")
        add("files", "com.google.android.apps.nbu.files", "com.google.android.documentsui", "com.sec.android.app.myfiles", "com.android.documentsui")
        add("calculator", "com.google.android.calculator", "com.sec.android.app.popupcalculator", "com.android.calculator2")
        add("wallet", "com.google.android.apps.nbu.paisa.user", "com.phonepe.app", "net.one97.paytm", "in.org.npci.upiapp", "com.google.android.apps.walletnfcrel")
        add("shop", "in.amazon.mShop.android.shopping", "com.amazon.mShop.android.shopping", "com.flipkart.android", "com.myntra.android")
        add("food", "in.swiggy.android", "com.application.zomato")
        add("ride", "com.ubercab", "com.olacabs.customer", "com.rapido.passenger")
        add("code", "com.github.android", "com.termux")
        add("work", "com.linkedin.android", "com.microsoft.teams", "com.Slack")
        add("book", "com.amazon.kindle", "com.google.android.apps.books")
        add("contacts", "com.google.android.contacts", "com.samsung.android.app.contacts", "com.android.contacts")
        add("health", "com.google.android.apps.fitness", "com.sec.android.app.shealth")
        add("apps", "com.android.vending")
    }

    fun forPackage(pkg: String): String? = map[pkg]
}
