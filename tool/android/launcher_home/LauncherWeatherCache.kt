package alsistemas.uaisentinela.launcher

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.PowerManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.net.HttpURLConnection
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import kotlin.math.roundToInt

internal data class LauncherWeatherHour(val time: Long, val temperature: Double?, val code: Int, val rain: Double?)
internal data class LauncherWeatherSnapshot(val temperature: Double, val code: Int, val updated: Long, val hours: List<LauncherWeatherHour>)

/** Uses MapWeatherService's version-2 cache. No GPS, Flutter engine, alarm or background service. */
internal class LauncherWeatherCache(context: Context) {
    private val app = context.applicationContext
    private val file = File(app.filesDir, "map_weather_cache.json")
    private val marker = File(app.filesDir, "launcher_weather_public.enabled")
    private var lastAttempt: Long? = null
    private fun locationAllowed(): Boolean =
        app.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
        app.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    private fun date(text: String): Long = runCatching { Instant.parse(text).toEpochMilli() }.getOrElse {
        runCatching { LocalDateTime.parse(text).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrDefault(0L)
    }
    private fun json(): JSONObject? = runCatching {
        if (!file.isFile || file.length() !in 1L..524288L) null else JSONObject(file.readText())
    }.getOrNull()
    private fun online(): Boolean = runCatching {
        val cm = app.getSystemService(ConnectivityManager::class.java)
        cm?.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }.getOrDefault(false)
    private fun saving(): Boolean = app.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true ||
        runCatching { JSONObject(File(app.filesDir, "data_usage.json").readText()).optBoolean("dataSaverEnabled") }.getOrDefault(false)
    fun readLabel(): String {
        val cached = json() ?: return "Clima · abrir para atualizar"
        val temp = cached.optDouble("temperatureC", Double.NaN)
        val updated = date(cached.optString("updatedAt"))
        if (!temp.isFinite() || temp !in -100.0..70.0 || updated <= 0) return "Clima · abrir para atualizar"
        val code = LauncherWeatherPolicy.condition(cached.optInt("weatherCode", -1))
        val time = java.text.SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")).format(java.util.Date(updated))
        return "$code ${temp.roundToInt()}°C · ${if (LauncherWeatherPolicy.stale(updated, System.currentTimeMillis())) "cache " else ""}$time".trim()
    }
    fun readSnapshot(): LauncherWeatherSnapshot? {
        val cached = json() ?: return null
        val temp = cached.optDouble("temperatureC", Double.NaN)
        val updated = date(cached.optString("updatedAt"))
        if (!temp.isFinite() || temp !in -100.0..70.0 || updated <= 0) return null
        val now = System.currentTimeMillis()
        if (now < updated || now - updated > 48 * LauncherWeatherPolicy.HOUR) return null
        val entries = cached.optJSONArray("hourlyForecast")
        val hours = (0 until (entries?.length() ?: 0).coerceAtMost(48)).mapNotNull { i ->
            val item = entries?.optJSONObject(i) ?: return@mapNotNull null
            val time = date(item.optString("time"))
            if (time <= now) return@mapNotNull null
            LauncherWeatherHour(time, item.optDouble("temperatureC", Double.NaN).takeIf { it.isFinite() && it in -100.0..70.0 },
                item.optInt("weatherCode", -1), item.optDouble("precipitationProbabilityPercent", Double.NaN).takeIf { it.isFinite() && it in 0.0..100.0 })
        }.sortedBy { it.time }.take(6)
        return LauncherWeatherSnapshot(temp, cached.optInt("weatherCode", -1), updated, hours)
    }
    /** Renew the last queried location only. Public endpoint eligibility is written by the shared Dart service. */
    fun refreshIfDue(force: Boolean = false) {
        val now = System.currentTimeMillis()
        val elapsed = android.os.SystemClock.elapsedRealtime()
        if (!marker.isFile || !LauncherWeatherPolicy.retryDue(lastAttempt, elapsed) || !online() || !locationAllowed()) return
        val cached = json() ?: return
        val updated = date(cached.optString("updatedAt"))
        if (!force && !LauncherWeatherPolicy.due(updated, now, saving())) return
        val lat = cached.optDouble("latitude", Double.NaN)
        val lon = cached.optDouble("longitude", Double.NaN)
        if (!lat.isFinite() || !lon.isFinite() || lat !in -90.0..90.0 || lon !in -180.0..180.0) return
        lastAttempt = elapsed
        val current = linkedMapOf("temperatureC" to "temperature_2m", "humidityPercent" to "relative_humidity_2m", "apparentTemperatureC" to "apparent_temperature", "precipitationMm" to "precipitation", "rainMm" to "rain", "weatherCode" to "weather_code", "surfacePressureHpa" to "surface_pressure", "windSpeedKmh" to "wind_speed_10m", "windDirectionDegrees" to "wind_direction_10m")
        val hourly = linkedMapOf("temperatureC" to "temperature_2m", "apparentTemperatureC" to "apparent_temperature", "precipitationProbabilityPercent" to "precipitation_probability", "precipitationMm" to "precipitation", "weatherCode" to "weather_code", "windSpeedKmh" to "wind_speed_10m", "windGustKmh" to "wind_gusts_10m", "windDirectionDegrees" to "wind_direction_10m", "uvIndex" to "uv_index", "shortwaveRadiationWm2" to "shortwave_radiation")
        val coords = String.format(Locale.US, "latitude=%.5f&longitude=%.5f", lat, lon)
        val url = URL("https://api.open-meteo.com/v1/forecast?$coords&current=${current.values.joinToString(",")}&hourly=${hourly.values.joinToString(",")}&forecast_hours=48&timezone=GMT")
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 5000; connection.readTimeout = 8000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "UaiSentinela/1.0.526 (weather)")
            if (connection.responseCode != 200) return
            val bytes = connection.inputStream.use { input ->
                val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192)
                while (true) { val count = input.read(buffer); if (count < 0) break; if (out.size() + count > 524288) return; out.write(buffer, 0, count) }
                out.toByteArray()
            }
            if (Thread.currentThread().isInterrupted) return
            val response = JSONObject(bytes.toString(Charsets.UTF_8))
            val values = response.getJSONObject("current")
            if (!values.optDouble("temperature_2m", Double.NaN).isFinite()) return
            fun utc(text: String): String = LocalDateTime.parse(text).toInstant(ZoneOffset.UTC).toString()
            val output = JSONObject().put("version", 2).put("latitude", lat).put("longitude", lon)
                .put("updatedAt", Instant.now().toString()).put("observedAt", utc(values.getString("time")))
            current.forEach { (key, api) -> output.put(key, values.opt(api) ?: JSONObject.NULL) }
            val forecast = response.getJSONObject("hourly"); val times = forecast.getJSONArray("time")
            val list = JSONArray(); var probability: Double? = null
            for (i in 0 until minOf(times.length(), 48)) {
                val entry = JSONObject().put("time", utc(times.getString(i)))
                hourly.forEach { (key, api) -> entry.put(key, forecast.optJSONArray(api)?.opt(i) ?: JSONObject.NULL) }
                entry.optDouble("precipitationProbabilityPercent", Double.NaN).takeIf { it.isFinite() && it in 0.0..100.0 }?.let { probability = maxOf(probability ?: it, it) }
                list.put(entry)
            }
            output.put("hourlyForecast", list).put("precipitationProbabilityPercent", probability ?: JSONObject.NULL)
            // Don't replace a cache updated by Mapas during the request. Unique temp + atomic rename.
            if (!marker.isFile || !locationAllowed() || Thread.currentThread().isInterrupted || json()?.optString("updatedAt") != cached.optString("updatedAt")) return
            val temp = File.createTempFile("weather-launcher-", ".tmp", app.filesDir)
            try {
                temp.writeText(output.toString())
                if (!Thread.currentThread().isInterrupted && marker.isFile && locationAllowed() && json()?.optString("updatedAt") == cached.optString("updatedAt"))
                    Files.move(temp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } finally { temp.delete() }
        } finally { connection.disconnect() }
    }
}
