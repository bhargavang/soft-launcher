package com.bhargavangadi.soft.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class Weather(val temp: Int, val code: Int, val hi: Int, val lo: Int, val at: Long)

/**
 * Weather from Open-Meteo (free, no key). Only a rounded location (about 10 km) leaves the phone.
 * Any failure returns null and the tile says so; it never blocks the home screen.
 */
object WeatherRepo {
    private const val KEY = "weather"

    fun cached(prefs: SharedPreferences): Weather? = try {
        prefs.getString(KEY, null)?.let {
            val j = JSONObject(it)
            Weather(j.getInt("t"), j.getInt("c"), j.getInt("h"), j.getInt("l"), j.getLong("at"))
        }
    } catch (e: Exception) {
        null
    }

    fun save(prefs: SharedPreferences, w: Weather) {
        val j = JSONObject().put("t", w.temp).put("c", w.code).put("h", w.hi).put("l", w.lo).put("at", w.at)
        prefs.edit().putString(KEY, j.toString()).apply()
    }

    suspend fun fetch(context: Context): Weather? = withContext(Dispatchers.IO) {
        if (context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return@withContext null
        }
        val loc = location(context) ?: return@withContext null
        val lat = (loc.latitude * 10).roundToInt() / 10.0
        val lon = (loc.longitude * 10).roundToInt() / 10.0
        val url = URL(
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min" +
                "&timezone=auto&forecast_days=1"
        )
        try {
            val con = url.openConnection() as HttpURLConnection
            con.connectTimeout = 8_000
            con.readTimeout = 8_000
            con.setRequestProperty("User-Agent", "SoftLauncher/1.0")
            try {
                if (con.responseCode != 200) return@withContext null
                val j = JSONObject(con.inputStream.bufferedReader().use { it.readText() })
                val cur = j.getJSONObject("current")
                val daily = j.getJSONObject("daily")
                Weather(
                    temp = cur.getDouble("temperature_2m").roundToInt(),
                    code = cur.getInt("weather_code"),
                    hi = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt(),
                    lo = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt(),
                    at = System.currentTimeMillis(),
                )
            } finally {
                con.disconnect()
            }
        } catch (e: Exception) {
            null
        }
    }

    @SuppressLint("MissingPermission") // checked in fetch()
    private suspend fun location(context: Context): Location? {
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        val last = lm.getProviders(true)
            .mapNotNull { p -> try { lm.getLastKnownLocation(p) } catch (e: Exception) { null } }
            .maxByOrNull { it.time }
        if (last != null) return last
        if (Build.VERSION.SDK_INT < 30) return null
        // Nothing saved yet (new phone, or no app has asked lately): ask for one fresh fix.
        // Fused is best (Android 12+), then network, then GPS; all of them work with approximate permission.
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= 31) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }
        val enabled = candidates.filter { p -> try { lm.isProviderEnabled(p) } catch (e: Exception) { false } }
        // Try each in turn: on phones with only GPS on, fused and network never answer.
        for (provider in enabled) {
            val fix = withTimeoutOrNull(10_000) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val signal = CancellationSignal()
                    cont.invokeOnCancellation { signal.cancel() }
                    try {
                        lm.getCurrentLocation(provider, signal, context.mainExecutor) { cont.resume(it) }
                    } catch (e: Exception) {
                        cont.resume(null)
                    }
                }
            }
            if (fix != null) return fix
        }
        return null
    }

    fun describe(code: Int): String = when (code) {
        0 -> "Clear"
        1 -> "Mostly clear"
        2 -> "Partly cloudy"
        3 -> "Cloudy"
        45, 48 -> "Fog"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
        71, 73, 75, 77, 85, 86 -> "Snow"
        95, 96, 99 -> "Thunderstorm"
        else -> "Weather"
    }
}
