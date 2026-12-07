package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(value: Boolean) { check(value) { "Caso ${count + 1}" }; count++ }
    val p = LauncherLayoutPolicy
    for (desktop in listOf(false,true)) for (drawer in listOf(false,true)) for (compact in listOf(false,true)) {
        for (requested in -4..30) {
            val manual = desktop && !drawer && requested in p.margins && requested != p.AUTO_MARGIN
            val horizontal = if (manual) requested else if (desktop && !drawer) 4 else if (compact) 12 else 16
            val vertical = if (manual) requested else if (compact) 6 else 10
            verify(p.horizontalMargin(desktop, drawer, compact, requested) == horizontal)
            verify(p.verticalMargin(desktop, drawer, compact, requested) == vertical)
        }
    }
    for (key in listOf("homeHorizontalMargin", "homeVerticalMargin")) {
        for (value in -4..30) verify(LauncherBackupPolicy.validScalar("launcher_appearance", key, value) == (value in p.margins))
        verify(!LauncherBackupPolicy.validScalar("launcher_appearance", key, "0"))
        verify(!LauncherBackupPolicy.allowed("launcher_home", key))
    }
    println("$count verificações de margens e backup aprovadas")
}
