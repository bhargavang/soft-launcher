package com.bhargavangadi.soft.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract

data class CalEvent(val title: String, val begin: Long, val end: Long)

/** Reads the next two timed events from the phone's calendars. All-day items (birthdays, holidays) are skipped. */
object CalendarRepo {
    private const val DAY = 24L * 60 * 60 * 1000

    fun next(context: Context, count: Int = 2): List<CalEvent> {
        if (context.checkSelfPermission(Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) return emptyList()
        val now = System.currentTimeMillis()
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().also {
            ContentUris.appendId(it, now - DAY)
            ContentUris.appendId(it, now + 7 * DAY)
        }.build()
        val cols = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
        )
        val out = mutableListOf<CalEvent>()
        try {
            context.contentResolver.query(uri, cols, null, null, "${CalendarContract.Instances.BEGIN} ASC")?.use { c ->
                while (c.moveToNext() && out.size < count) {
                    val end = c.getLong(2)
                    if (c.getInt(3) == 1 || end <= now) continue
                    out += CalEvent(c.getString(0)?.takeIf { it.isNotBlank() } ?: "(No title)", c.getLong(1), end)
                }
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return out
    }
}
