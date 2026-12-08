package alsistemas.uaisentinela.launcher

fun main() {
    var cases = 0
    val flags = listOf(false, true)
    for (active in flags) for (drawer in flags) for (search in flags) for (loaded in flags) for (pressure in flags) {
        check(LauncherMemoryPolicy.shouldPrewarm(active, drawer, search, loaded, pressure) ==
            (active && drawer && !search && loaded && !pressure)); cases++
    }
    for (budget in listOf(-1, 0, 1, 1024, 262144, 524288, 1048576, 2097152, 8388608, 12582912)) {
        for (size in listOf(-1, 0, 1, 32, 48, 64, 96, 120, 128, 144, 192, 256, 512, 1024)) {
            val count = LauncherMemoryPolicy.warmBatch(budget, size)
            check(count in 0..24)
            val pixels = size.coerceIn(1,512).toLong()
            check(count * pixels * pixels * 4 <= budget.coerceAtLeast(0).toLong())
            check(count == minOf(24,LauncherMemoryPolicy.warmCapacity(budget,size))); cases++
        }
    }
    check(LauncherMemoryPolicy.WARM_DELAY_MS == 400L); cases++
    println("$cases casos de desempenho aprovados")
}
