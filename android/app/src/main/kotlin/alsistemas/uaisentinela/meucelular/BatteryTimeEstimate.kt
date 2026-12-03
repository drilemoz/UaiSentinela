package alsistemas.uaisentinela.meucelular

import kotlin.math.abs
import kotlin.math.ceil

/** Projection from net battery flow, never from a guessed nominal capacity. */
internal object BatteryTimeEstimate {
    data class Estimate(val target: String, val minutes: Int) {
        fun label(): String = when (target) {
            "FULL" -> "Carga completa"
            "CHARGE" -> "Até 100%: ~${duration()}"
            else -> "Até 0%: ~${duration()}"
        }
        private fun duration(): String = if (minutes < 60) "${minutes} min"
            else "${minutes / 60}h ${minutes % 60}min"
    }

    fun calculate(percent: Int?, counterMicroAh: Int?, currentMa: Double?,
        hardwareMeanMa: Double?, counterMeanMa: Double?, full: Boolean,
        androidChargeTimeMs: Long?): Estimate? {
        if (percent == null || percent !in 0..100) return null
        val current = currentMa?.takeIf { it.isFinite() && abs(it) <= 30_000.0 }
        if (percent == 100 && full && (current == null || current >= 0)) return Estimate("FULL", 0)
        if (current == null || abs(current) < 50.0) return null
        val charging = current > 0
        val target = if (charging) "CHARGE" else "DISCHARGE"
        if (charging && percent == 100 || !charging && percent == 0) return Estimate(target, 0)
        if (charging && androidChargeTimeMs != null && androidChargeTimeMs in 1..604_800_000L) {
            return Estimate(target, ceil(androidChargeTimeMs / 60_000.0).toInt())
        }
        val remaining = counterMicroAh?.takeIf { it in 1..30_000_000 }?.div(1000.0) ?: return null
        if (percent < 1) return null
        val capacity = remaining * 100.0 / percent
        if (capacity !in 500.0..30_000.0) return null
        // Prefer observed averages only when they agree with current direction.
        val mean = listOf(counterMeanMa, hardwareMeanMa, current).filterNotNull().firstOrNull {
            it.isFinite() && abs(it) in 50.0..30_000.0 && (it > 0) == charging
        } ?: return null
        val amount = if (charging) capacity - remaining else remaining
        val minutes = ceil(amount / abs(mean) * 60.0)
        if (!minutes.isFinite() || minutes !in 0.0..10_080.0) return null
        return Estimate(target, minutes.toInt())
    }
}
