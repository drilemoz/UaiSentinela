package alsistemas.uaisentinela.launcher

fun main() {
    val checks = listOf(
        LauncherLayoutPolicy.normalize(null) == "panel",
        LauncherLayoutPolicy.normalize("bad") == "panel",
        LauncherLayoutPolicy.normalize("panel") == "panel",
        LauncherLayoutPolicy.normalize("compact") == "compact",
        LauncherLayoutPolicy.compact("compact", 900),
        LauncherLayoutPolicy.compact("panel", 599),
        !LauncherLayoutPolicy.compact("panel", 600),
        !LauncherLayoutPolicy.compact("panel", 0),
        LauncherLayoutPolicy.controlLimit(1000, false) == 480,
        LauncherLayoutPolicy.controlLimit(1000, true) == 400,
        LauncherLayoutPolicy.controlLimit(0, true) == 0,
        LauncherLayoutPolicy.controlLimit(-1, false) == 0,
        LauncherLayoutPolicy.controlLimit(1, true) == 1,
        LauncherLayoutPolicy.controlLimit(Int.MAX_VALUE, false) == 1030792150,
    )
    checks.forEachIndexed { index, passed -> check(passed) { "check ${index + 1} failed" } }
    println("${checks.size} verificações LauncherLayoutPolicy aprovadas")
}
