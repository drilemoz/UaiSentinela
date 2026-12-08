package alsistemas.uaisentinela.launcher

fun main() {
    var cases = 0
    for (icon in 32..192) for (line in 8..48) for (pad in 0..8) {
        val plan = LauncherGridPolicy.searchRows(icon, line, pad, 48)
        check(plan.icon == icon && plan.lines == 2 && plan.padding == pad)
        check(plan.height >= icon + 2 * line + 2 * pad && plan.height >= 48)
        cases++
    }
    for (heap in listOf(64, 128, 192, 256, 512)) for (low in listOf(false, true)) {
        val budget = LauncherMemoryPolicy.iconBudget(heap, low)
        for (px in 32..256) {
            val count = LauncherMemoryPolicy.warmCapacity(budget, px)
            check(count in 0..128)
            check(count.toLong() * px * px * 4 <= budget)
            cases++
        }
        check(LauncherMemoryPolicy.stoppedBudget(budget) == budget * 3 / 4)
    }
    println("$cases verificações de gaveta 500 aprovadas")
}
