package alsistemas.uaisentinela.meucelular

fun main() {
    var count = 0
    val values = listOf(false, true)
    for (stop in values) for (restarted in values) for (test in values) for (requested in values) for (active in values) {
        val result = BatteryWatchPolicy.decide(stop, restarted, test, requested, active)
        val expected = when {
            stop -> BatteryWatchPolicy.Start.STOP
            active -> BatteryWatchPolicy.Start.IGNORE
            requested && !test -> BatteryWatchPolicy.Start.CONTINUOUS
            !requested && test && !restarted -> BatteryWatchPolicy.Start.TEST
            else -> BatteryWatchPolicy.Start.IGNORE
        }
        check(result == expected); count++
        if (result == BatteryWatchPolicy.Start.CONTINUOUS) check(requested && !test && !stop && !active)
        if (result == BatteryWatchPolicy.Start.TEST) check(!restarted && !requested && !active && !stop)
    }
    for (continuous in values) for (requested in values) for (visible in values) {
        check(BatteryWatchPolicy.sticky(continuous, requested, visible) == (continuous && requested && visible)); count++
    }
    println("$count casos de política de monitoramento aprovados")
}
