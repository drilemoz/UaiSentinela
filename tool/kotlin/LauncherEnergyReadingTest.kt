package alsistemas.uaisentinela.launcher

fun main() {
    val empty = LauncherEnergyReading(null)
    check(empty.summary == "Sem leitura")
    check(empty.estimate == "Previsão indisponível")
    check(empty.flow == "Fluxo desconhecido")
    val negative = LauncherEnergyReading(mapOf("levelPercent" to 42, "temperatureC" to 40.2, "currentMa" to -500.0, "voltageMv" to 4000, "batteryNetPowerW" to -2.0, "powerSource" to "USB", "state" to "Carregando", "currentSource" to "NOW", "estimateTarget" to "DISCHARGE", "estimateMinutes" to 120))
    check(negative.flow == "Saída líquida")
    check(negative.details.toMap()["Estado Android"] == "Carregando")
    check(negative.details.toMap()["Alimentação"] == "USB")
    check(negative.details.toMap()["Potência líquida da bateria"] == "-2,00 W")
    check(negative.details.toMap()["Tensão"] == "4,000 V")
    check(negative.estimate == "Até 0%: ~2h 0min")
    check(negative.summary == "42% · 40,2 °C · -500 mA")
    val positive = LauncherEnergyReading(mapOf("currentMa" to 450.0, "estimateTarget" to "CHARGE", "estimateMinutes" to 35))
    check(positive.flow == "Entrada líquida")
    check(positive.estimate == "Até 100%: ~35 min")
    check(LauncherEnergyReading(mapOf("currentMa" to 0)).flow == "Corrente líquida zero")
    check(LauncherEnergyReading(mapOf("currentMa" to Double.NaN, "levelPercent" to 101)).summary == "Sem leitura")
    check(LauncherEnergyReading(mapOf("estimateTarget" to "UNKNOWN", "estimateMinutes" to 20)).estimate == "Previsão indisponível")
    check(LauncherEnergyReading(mapOf("pluggedCode" to 0)).details.toMap()["Alimentação"] == "Desconectada")
    println("16 verificações Kotlin de apresentação de energia aprovadas")
}
