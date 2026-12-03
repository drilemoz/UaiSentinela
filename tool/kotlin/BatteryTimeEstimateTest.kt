package alsistemas.uaisentinela.meucelular

fun main() {
    fun estimate(percent: Int?, counter: Int?, current: Double?, avg: Double? = null,
        observed: Double? = null, full: Boolean = false, os: Long? = null) =
        BatteryTimeEstimate.calculate(percent, counter, current, avg, observed, full, os)
    check(estimate(48, 2_400_000, -632.0)?.minutes == 228)
    check(estimate(48, 2_400_000, -632.0, -500.0)?.minutes == 288)
    check(estimate(48, 2_400_000, -632.0, 500.0, -600.0)?.minutes == 240)
    check(estimate(48, 2_400_000, -632.0, os = 60_000)?.target == "DISCHARGE")
    check(estimate(48, 2_400_000, 1000.0)?.minutes == 156)
    check(estimate(48, null, 1000.0, os = 3_600_001)?.minutes == 61)
    check(estimate(48, null, 1000.0, os = -1) == null)
    check(estimate(48, null, -632.0) == null)
    check(estimate(48, 2_400_000, 0.0) == null)
    check(estimate(48, 2_400_000, Double.NaN) == null)
    check(estimate(100, null, null, full = true)?.target == "FULL")
    check(estimate(100, 5_000_000, -500.0, full = true)?.target == "DISCHARGE")
    check(estimate(0, 0, -500.0)?.minutes == 0)
    check(estimate(0, 0, 500.0) == null)
    check(estimate(null, 2_400_000, -632.0) == null)
    check(estimate(48, 2_400_000, -632.0)?.label() == "Até 0%: ~3h 48min")
    println("16 verificações de estimativa aprovadas")
}
