package alsistemas.uaisentinela.meucelular

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock

object BatteryReader {
    private val counterTracker = BatteryCounterMeanTracker()
    private val recent = RecentTelemetry<Map<String, Any?>>(1_000L, SystemClock::elapsedRealtime)

    /** Explicit readings (laboratory, alerts, sharing) always sample the hardware. */
    @Synchronized
    fun snapshot(context: Context, event: Intent? = null): Map<String, Any?> {
        if (event != null) {
            recent.clear()
            return read(context, event)
        }
        return recent.read(force = true) { read(context, null) }
    }

    /** UI summaries may share a recent real sample without changing its timestamps. */
    @Synchronized
    fun sharedSnapshot(context: Context): Map<String, Any?> = recent.read { read(context, null) }

    private fun read(context: Context, event: Intent?): Map<String, Any?> {
        val intent = event ?: context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = BatteryTelemetry.percentage(level, scale)
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
        val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val temperatureTenth = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1000) ?: -1000
        val current = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val average = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE)
        val chargeCounter = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        // CURRENT_NOW/AVERAGE são µA. Um estado CHARGING pode coexistir com descarga
        // líquida quando o consumo excede a potência efetivamente recebida.
        val counterMean = counterTracker.observe(
            chargeCounter.takeIf { it in 0..100_000_000 }, status, SystemClock.elapsedRealtime())
        val currentReading = BatteryCurrentMath.select(current, average, counterMean, status)
        val selected = currentReading.ma
        val source = currentReading.source

        val estimate = BatteryTimeEstimate.calculate(percent, chargeCounter, selected,
            currentReading.averageMa, counterMean, status == BatteryManager.BATTERY_STATUS_FULL,
            if (plugged > 0 && selected != null && selected > 0) {
                runCatching { manager.computeChargeTimeRemaining() }.getOrNull()
            } else null)

        return buildMap<String, Any?> {
            put("estimateTarget", estimate?.target)
            put("estimateMinutes", estimate?.minutes)
            put("levelPercent", percent)
            put("state", BatteryTelemetry.state(status))
            put("healthCode", intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)?.takeIf { it in 1..7 })
            put("technology", intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY))
            put("statusCode", if (status in 1..5) status else null)
            put("powerSource", BatteryTelemetry.powerSource(plugged))
            put("pluggedCode", if (plugged >= 0) plugged else null)
            put("chargingIndicator", BatteryTelemetry.showChargingIndicator(status, plugged))
            // Campos legados permanecem para consumidores existentes do snapshot.
            put("charging", status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL)
            put("full", status == BatteryManager.BATTERY_STATUS_FULL)
            put("temperatureC", if (temperatureTenth in -200..900) temperatureTenth / 10.0 else null)
            put("voltageMv", if (voltageMv in 2000..6000) voltageMv else null)
            put("currentMa", selected)
            put("currentSource", source)
            put("currentDiagnostic", currentReading.diagnostic)
            put("currentWarning", currentReading.warning)
            put("currentQuality", currentReading.quality)
            put("instantMa", currentReading.nowMa)
            put("counterMeanMa", counterMean)
            put("counterWindowMs", counterTracker.windowMs)
            put("averageMa", currentReading.averageMa)
            put("rawNowMicroA", if (currentReading.nowMa != null) current else null)
            put("rawAverageMicroA", if (currentReading.averageMa != null) average else null)
            put("chargeCounterMicroAh", if (chargeCounter in 0..100_000_000) chargeCounter else null)
            // Potência líquida no terminal da bateria, NÃO potência gerada pelo painel solar.
            put("batteryNetPowerW", BatteryCurrentMath.batteryPowerWatts(voltageMv, selected))
            put("updatedMs", System.currentTimeMillis())
            put("elapsedMs", SystemClock.elapsedRealtime())
            put("device", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
            put("androidSdk", Build.VERSION.SDK_INT)
        }
    }
}
