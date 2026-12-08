package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherGridPolicy
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "Case ${checks + 1}" }; checks++ }
    for (old in -5..30) {
        val migrated = p.migrateHomeGap(old)
        for (fallback in listOf(4, 8)) verify(p.homeSpacing(migrated, fallback) == p.spacing(old, fallback))
    }
    for (gap in -5..30) for (fallback in listOf(4, 8)) {
        verify(p.homeSpacing(gap, fallback) == if (gap in p.homeGaps && gap >= 0) gap else fallback)
        for (key in listOf("homeHorizontalGap", "homeVerticalGap")) {
            verify(LauncherBackupPolicy.validScalar("launcher_appearance", key, gap) == (gap in p.homeGaps))
            verify(!LauncherBackupPolicy.allowed("launcher_names", key))
            verify(!LauncherBackupPolicy.validScalar("launcher_appearance", key, gap.toString()))
        }
    }
    for (mode in p.homeDistributions + "bad") {
        verify(LauncherBackupPolicy.validScalar("launcher_appearance", "homeDistribution", mode) == (mode in p.homeDistributions))
        for (columns in 1..6) for (height in listOf(0, 30, 120, 240, 320, 400, 600, 850, 1300))
            for (gap in listOf(0, 4, 12, 24)) for (minimum in listOf(48, 70, 96, 128)) for (rows in p.rows) {
                val legacy = minimum + 12
                val actual = p.homeRowHeight(mode, rows, height, gap, 24, columns, minimum, legacy)
                verify(actual >= minimum)
                when (mode) {
                    "compact" -> verify(actual == minimum)
                    "fit" -> {
                        val total = (24 + columns - 1) / columns
                        val capacity = ((height + gap) / (minimum + gap)).coerceAtLeast(1)
                        val target = minOf(total, capacity, if (rows == 0) total else rows)
                        if (height >= minimum) {
                            val used = actual * target + gap * (target - 1)
                            verify(used <= height && height - used < target)
                        } else verify(actual == minimum)
                    }
                    else -> verify(actual == if (rows > 0 && height > 0) maxOf(legacy, (height - gap * (rows - 1)) / rows) else legacy)
                }
            }
    }
    for (columns in 1..6) {
        val slots = (0 until p.paddedCount(24, columns)).map { p.logical(it, 24, columns) }.filter { it >= 0 }
        verify(slots.sorted() == (0 until 24).toList())
    }
    println("$checks verificações Kotlin/JVM aprovadas")
}
