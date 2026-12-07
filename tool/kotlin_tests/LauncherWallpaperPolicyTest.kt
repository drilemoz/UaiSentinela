package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherWallpaperPolicy
    check(p.visible(true, true, false))
    check(!p.visible(true, true, true))
    check(!p.visible(false, true, false))
    check(!p.visible(true, false, false))
    check(!p.visible(false, false, true))
    check(p.normalize(null) == 55)
    check(p.normalize(-1) == 55)
    check(p.normalize(100) == 55)
    check(p.normalize(36) == 55)
    check(p.shades.all { p.normalize(it) == it })
    check(p.scrim(0) == 0)
    check(p.scrim(20) == 0x33000000)
    check(p.scrim(35) == 0x59000000)
    check(p.scrim(55) == 0x8C000000.toInt())
    check(p.scrim(70) == 0xB3000000.toInt())
    check(p.scrim(100) == p.scrim(55))
    check(p.dockColor() == 0x66000000)
    println("17 checks passed")
}
