package alsistemas.uaisentinela.launcher

/** Pure policy: sizes are cache budgets, not limits on the process or visible views. */
internal object LauncherMemoryPolicy {
    const val MIB = 1024 * 1024
    const val RUNNING_LOW = 10
    const val RUNNING_CRITICAL = 15
    const val UI_HIDDEN = 20
    const val BACKGROUND = 40
    fun iconBudget(memoryClass: Int, lowRam: Boolean): Int = when {
        lowRam || memoryClass in 1..128 -> MIB
        memoryClass in 129..256 -> 2 * MIB
        else -> 4 * MIB
    }
    fun stoppedBudget(base: Int): Int = minOf(base, maxOf(1, base / 4))
    fun evictOnPressure(level: Int): Boolean = level in RUNNING_CRITICAL until UI_HIDDEN || level >= BACKGROUND
    fun pressureBudget(base: Int, level: Int): Int? = when {
        level >= UI_HIDDEN -> MIB / 4
        level >= RUNNING_CRITICAL -> MIB / 2
        level >= RUNNING_LOW -> minOf(base, MIB)
        else -> null
    }
}
