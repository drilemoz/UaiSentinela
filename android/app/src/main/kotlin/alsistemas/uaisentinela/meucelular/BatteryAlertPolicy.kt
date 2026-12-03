package alsistemas.uaisentinela.meucelular

/** Emit only on entry into an alert state; hysteresis avoids oscillation. */
internal class BatteryAlertPolicy {
    private var low = false
    private var hot = false
    private var plugged: Boolean? = null
    fun evaluate(percent: Int?, temperature: Double?, connected: Boolean?, lowLimit: Int = 15, hotLimit: Int = 45): List<String> = buildList {
        if (percent != null) {
            if (!low && percent <= lowLimit) { low = true; add("Bateria baixa: $percent%") }
            else if (percent >= lowLimit + 5) low = false
        }
        if (temperature != null && temperature.isFinite()) {
            if (!hot && temperature >= hotLimit) { hot = true; add("Temperatura elevada: $temperature °C") }
            else if (temperature <= hotLimit - 3) hot = false
        }
        if (connected != null) {
            if (plugged == true && !connected) add("Alimentação externa desconectada")
            plugged = connected
        }
    }
}
