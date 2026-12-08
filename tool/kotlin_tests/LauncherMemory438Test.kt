package alsistemas.uaisentinela.launcher

fun main() {
    val mib = LauncherMemoryPolicy.MIB
    var cases = 0
    for (heap in listOf(-1, 0, 1, 64, 128, 129, 192, 256, 257, 512)) {
        for (low in listOf(false, true)) {
            val budget = LauncherMemoryPolicy.iconBudget(heap, low)
            val expected = if (low || heap in 1..128) 2*mib else if (heap in 129..256) 8*mib else if (heap > 256) 12*mib else 4*mib
            check(budget == expected); cases++
            for (level in listOf(-1, 0, 5, 9, 10, 14, 15, 19, 20, 39, 40, 60, 80)) {
                val actual = LauncherMemoryPolicy.pressureBudget(budget, level)
                val limit = when {
                    level < 10 -> null
                    level < 15 -> mib
                    level < 20 -> mib/2
                    level < 40 -> budget*3/4
                    else -> mib/4
                }
                check(actual == limit)
                check(actual == null || actual in 1..budget)
                cases++
            }
        }
    }
    println("$cases casos de política de memória aprovados")
}
