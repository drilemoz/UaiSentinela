package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.meucelular.BatteryTimeEstimate
import java.util.Locale

/** Presentation only: no synthetic readings or assumed battery capacity. */
internal class LauncherEnergyReading(private val snapshot: Map<String, Any?>?) {
    private val locale = Locale("pt", "BR")
    private fun number(key: String) = (snapshot?.get(key) as? Number)?.toDouble()?.takeIf { it.isFinite() }
    val percent = number("levelPercent")?.takeIf { it in 0.0..100.0 }?.toInt()
    val temperature = number("temperatureC")?.takeIf { it in -20.0..90.0 }
    val current = number("currentMa")?.takeIf { it in -30_000.0..30_000.0 }
    private val voltage = number("voltageMv")?.takeIf { it in 2000.0..6000.0 }?.div(1000.0)
    private val power = number("batteryNetPowerW")?.takeIf { it in -180.0..180.0 }
    private fun format(value: Double?, pattern: String) = value?.let { String.format(locale, pattern, it) } ?: "Indisponível"
    val estimate: String
        get() {
            val target = snapshot?.get("estimateTarget") as? String
            val minutes = number("estimateMinutes")?.takeIf { it in 0.0..10_080.0 }?.toInt()
            return if (target != null && target in setOf("FULL", "CHARGE", "DISCHARGE") && minutes != null) {
                BatteryTimeEstimate.Estimate(target, minutes).label()
            } else "Previsão indisponível"
        }
    val connected = number("pluggedCode")?.let { it > 0 } == true
    val charging = snapshot?.get("chargingIndicator") == true && number("statusCode") == 2.0
    val full = snapshot?.get("full") == true && connected
    val chargeStatus: String get() = when {
        full -> "Carga completa"
        charging && current != null && current < 0 -> "Conectado · saída líquida"
        charging -> "Carregando"
        connected -> "Conectado · sem carga confirmada"
        else -> (snapshot?.get("state") as? String) ?: "Estado indisponível"
    }
    val currentLabel: String get() = current?.let { format(it, "%+.0f mA") } ?: "Corrente indisponível"
    val temperatureLabel: String get() = temperature?.let { format(it, "%.1f °C") } ?: "—"
    val powerLabel: String get() = power?.let { format(it, "%+.2f W") } ?: "—"
    val homeChargingSummary: String? get() {
        if (!charging && !connected) return null
        val level = percent?.let { "$it%" } ?: "—%"
        val target = snapshot?.get("estimateTarget")
        return when {
            full -> "✓ $level · Carga completa"
            charging && (current == null || current >= 0) -> listOfNotNull("ϟ $level", current?.let { currentLabel },
                if (target == "CHARGE") estimate else "Estimando…").joinToString(" · ")
            else -> "$level · Conectado · ${current?.let { currentLabel } ?: "Sem leitura"}"
        }
    }
    val summary: String get() = listOfNotNull(percent?.let { "$it%" }, temperature?.let { format(it, "%.1f °C") },
        current?.let { format(it, "%+.0f mA") }).joinToString(" · ").ifBlank { "Sem leitura" }
    val widgetSummary: String get() = "Energia · $summary\n" +
        (power?.let { "${format(it, "%+.2f W")} · " } ?: "") + estimate
    val flow: String get() = when {
        current == null -> "Fluxo desconhecido"
        current > 0 -> "Entrada líquida"
        current < 0 -> "Saída líquida"
        else -> "Corrente líquida zero"
    }
    val details: List<Pair<String, String>> get() = listOf(
        "Carga" to (percent?.let { "$it%" } ?: "Indisponível"),
        "Estado Android" to ((snapshot?.get("state") as? String) ?: "Desconhecido"),
        "Alimentação" to ((snapshot?.get("powerSource") as? String) ?: if (number("pluggedCode") == 0.0) "Desconectada" else "Desconhecida"),
        "Corrente líquida" to format(current, "%+.0f mA"),
        "Fluxo" to flow,
        "Temperatura" to format(temperature, "%.1f °C"),
        "Tensão" to format(voltage, "%.3f V"),
        "Potência líquida da bateria" to format(power, "%+.2f W"),
        "Autonomia estimada" to estimate,
        "Origem da corrente" to when (snapshot?.get("currentSource")) {
            "NOW" -> "Instantânea do Android"
            "AVERAGE" -> "Média do hardware"
            "COUNTER" -> "Variação do contador de carga"
            else -> "Indisponível"
        }
    )
    val sensorDiagnostic: String? get() = (snapshot?.get("currentDiagnostic") as? String)?.takeIf { it.isNotBlank() }
    val warning: String? get() = snapshot?.get("currentWarning") as? String
}
