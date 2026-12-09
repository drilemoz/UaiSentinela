package alsistemas.uaisentinela.launcher

fun main() {
    var checks = 0
    for (w in listOf(0, 320, 432, 800)) for (h in listOf(0, 200, 600, 1200))
        for (size in listOf(32, 64, 112)) for (x in listOf(0, 500, 1000)) for (y in 0..1000 step 50) {
            val config = LauncherClockConfig(x, y, size)
            val layout = LauncherClockPolicy.layout(w, h, LauncherClockPolicy.requestedWidthDp(config), LauncherClockPolicy.requestedHeightDp(config), config)
            check(layout.grid == LauncherClockPolicy.Bounds(0, 0, w, h))
            check(layout.clock.left >= 0 && layout.clock.left + layout.clock.width <= w)
            check(layout.clock.top >= 0 && layout.clock.top + layout.clock.height <= h)
            checks += 3
        }
    println("$checks verificações de geometria estável aprovadas")
}
