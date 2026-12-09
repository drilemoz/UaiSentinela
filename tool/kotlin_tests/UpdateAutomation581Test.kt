package alsistemas.uaisentinela.launcher

fun main() {
    val p = UpdateAutomationPolicy
    var count = 0
    fun expect(value: Boolean) { check(value); count++ }
    for (wifiOnly in listOf(false, true)) for (validated in listOf(false, true))
        for (notRoaming in listOf(false, true)) for (dataSaver in listOf(false, true))
            for (metered in listOf(false, true)) for (wifi in listOf(false, true)) {
                val expected = if (!validated || !notRoaming || dataSaver) false else if (wifiOnly) wifi && !metered else true
                expect(p.networkAllowed(wifiOnly, validated, notRoaming, dataSaver, metered, wifi) == expected)
            }
    val reserve = 64L * 1024 * 1024
    expect(p.enoughSpace(reserve + 1, 1))
    expect(!p.enoughSpace(reserve, 1))
    expect(!p.enoughSpace(Long.MAX_VALUE, Long.MAX_VALUE))
    expect(!p.enoughSpace(reserve, 0))
    for (attempt in 1..3) {
        val delay = 1_800_000L * (1L shl attempt)
        expect(!p.retryAllowed(true, true, attempt, delay - 1))
        expect(p.retryAllowed(true, true, attempt, delay))
        expect(!p.retryAllowed(true, false, attempt, delay))
        expect(!p.retryAllowed(false, true, attempt, delay))
    }
    expect(!p.retryAllowed(true, true, 0, Long.MAX_VALUE))
    expect(!p.retryAllowed(true, true, 4, Long.MAX_VALUE))
    println("UpdateAutomation581: $count verificações aprovadas")
}
