package alsistemas.uaisentinela.launcher

/** Pure policy: sizes are cache budgets, not limits on the process or visible views. */
internal object LauncherMemoryPolicy {
    const val ICON_IDLE_SECONDS = 15L
    const val ICON_QUEUE_LIMIT = 128
    const val WARM_DELAY_MS = 400L
    const val WARM_BATCH_LIMIT = 48
    fun shouldPrewarm(active: Boolean, drawer: Boolean, searching: Boolean, loaded: Boolean, pressured: Boolean): Boolean =
        active && drawer && !searching && loaded && !pressured
    fun warmBatch(budget: Int, pixels: Int): Int = minOf(WARM_BATCH_LIMIT, warmCapacity(budget, pixels))
    const val MIB = 1024 * 1024
    const val RUNNING_LOW = 10
    const val RUNNING_CRITICAL = 15
    const val UI_HIDDEN = 20
    const val BACKGROUND = 40
    const val PICKER_BUDGET = 2 * MIB
    fun clearQueryCache(active: Boolean, level: Int): Boolean =
        level in RUNNING_CRITICAL until UI_HIDDEN || (!active && level >= UI_HIDDEN)
    fun iconBudget(memoryClass: Int, lowRam: Boolean): Int = when {
        lowRam || memoryClass in 1..128 -> 2 * MIB
        memoryClass in 129..256 -> 8 * MIB
        memoryClass > 256 -> 12 * MIB
        else -> 4 * MIB
    }
    fun warmCapacity(budget: Int, pixels: Int): Int = (budget.coerceAtLeast(0).toLong() / (pixels.coerceIn(1, 512).toLong() * pixels.coerceIn(1, 512) * 4L)).coerceAtMost(128L).toInt()
    fun stoppedBudget(base: Int): Int = minOf(base, maxOf(1, base * 3 / 4))
    fun evictOnPressure(level: Int): Boolean = level in RUNNING_CRITICAL until UI_HIDDEN || level >= BACKGROUND
    fun pressureBudget(base: Int, level: Int): Int? = when {
        level >= BACKGROUND -> MIB / 4
        level >= UI_HIDDEN -> stoppedBudget(base)
        level >= RUNNING_CRITICAL -> MIB / 2
        level >= RUNNING_LOW -> minOf(base, MIB)
        else -> null
    }
}
