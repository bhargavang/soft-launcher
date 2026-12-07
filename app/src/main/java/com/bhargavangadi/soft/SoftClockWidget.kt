package com.bhargavangadi.soft

import android.app.PendingIntent
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.widget.RemoteViews
import androidx.core.graphics.ColorUtils

/**
 * Style 2 "Centered": the date and a big clock, centred, drawn straight on the wallpaper.
 * TextClock keeps the time live on its own, so the widget never needs to wake up every minute.
 * It only refreshes (every 30 min, or when Soft opens) to re-pick white or dark text for the wallpaper.
 */
class SoftClockWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        update(context, manager, id)
    }

    companion object {
        private const val PREFS = "soft"
        private const val KEY = "widgetText" // auto | light | dark

        fun provider(context: Context) = ComponentName(context, SoftClockWidget::class.java)

        fun count(context: Context): Int =
            AppWidgetManager.getInstance(context).getAppWidgetIds(provider(context)).size

        fun textMode(context: Context): String =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "auto") ?: "auto"

        fun setTextMode(context: Context, mode: String) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, mode).apply()
            updateAll(context)
        }

        fun updateAll(context: Context) {
            val m = AppWidgetManager.getInstance(context)
            m.getAppWidgetIds(provider(context)).forEach { update(context, m, it) }
        }

        /** Asks the home screen to add the widget (it shows its own "Add" prompt). False if this home screen can't. */
        fun requestPin(context: Context): Boolean {
            val m = AppWidgetManager.getInstance(context)
            return try {
                m.isRequestPinAppWidgetSupported && m.requestPinAppWidget(provider(context), null, null)
            } catch (e: Exception) {
                false
            }
        }

        private fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val darkText = when (textMode(context)) {
                "light" -> false
                "dark" -> true
                else -> wallpaperIsLight(context)
            }
            val views = RemoteViews(context.packageName, if (darkText) R.layout.widget_clock_dark else R.layout.widget_clock_light)
            views.setOnClickPendingIntent(R.id.time, open(context, 1, Intent(AlarmClock.ACTION_SHOW_ALARMS)))
            val calendar = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
            views.setOnClickPendingIntent(R.id.date, open(context, 2, Intent(Intent.ACTION_VIEW, calendar)))
            manager.updateAppWidget(id, views)
        }

        private fun open(context: Context, code: Int, intent: Intent): PendingIntent =
            PendingIntent.getActivity(
                context, code, intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

        /** True when the home wallpaper is light enough that dark text reads better than white. */
        fun wallpaperIsLight(context: Context): Boolean = try {
            if (Build.VERSION.SDK_INT < 27) false
            else {
                val colors = WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                when {
                    colors == null -> false
                    Build.VERSION.SDK_INT >= 31 -> colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
                    else -> ColorUtils.calculateLuminance(colors.primaryColor.toArgb()) > 0.6
                }
            }
        } catch (e: Exception) {
            false
        }
    }
}
