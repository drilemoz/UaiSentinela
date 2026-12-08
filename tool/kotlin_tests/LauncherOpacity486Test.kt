package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherOpacityPolicy
    var cases = 0
    fun verify(ok: Boolean) { check(ok) { "Caso ${cases + 1}" }; cases++ }
    val surface = 0xFFFFFFFF.toInt()
    val raised = 0xFFEAF1F8.toInt()
    for (i in -10..110) {
        val color = p.withOpacity(raised, i)
        verify(color and 0xFFFFFF == raised and 0xFFFFFF)
        verify(color ushr 24 == ((i.coerceIn(0,100)*255+50)/100))
        for (desktop in listOf(false,true)) for (wallpaper in listOf(false,true)) for (drawer in listOf(false,true)) {
            verify(p.drawerWallpaper(desktop,wallpaper,drawer,i) == (desktop && wallpaper && drawer && i in p.drawer && i < 100))
            for (occupied in listOf(false,true)) {
                val expected = if (drawer || !occupied || i !in p.home || i == 0) 0 else p.withOpacity(if (wallpaper) 0xFF000000.toInt() else raised,i)
                verify(p.homeColor(i,wallpaper,raised,occupied,drawer) == expected)
            }
        }
        for (wallpaper in listOf(false,true)) {
            val expected = if (i !in p.dock || i == p.AUTO) { if(wallpaper) LauncherWallpaperPolicy.dockColor() else surface }
                else p.withOpacity(if(wallpaper) 0xFF000000.toInt() else surface,i)
            verify(p.dockColor(i,wallpaper,surface) == expected)
        }
        verify(p.folderColor(surface,i) == p.withOpacity(surface,if(i in p.folder) i else 100))
        for ((key,values) in mapOf("homeTileOpacity" to p.home,"dockOpacity" to p.dock,"drawerOpacity" to p.drawer,"folderOpacity" to p.folder)) {
            verify(LauncherBackupPolicy.validScalar("launcher_appearance",key,i) == (i in values))
            verify(!LauncherBackupPolicy.validScalar("launcher_appearance",key,i.toString()))
            verify(!LauncherBackupPolicy.allowed("launcher_home",key))
        }
    }
    val original = LauncherAppearance(homeTileOpacity=40,folderOpacity=85,dockOpacity=20,drawerOpacity=70,homeRows=8,drawerRows=7)
    verify(LauncherAppearanceScope.restore(original,LauncherAppearanceScope.Scope.HOME) == original.copy(homeTileOpacity=0,folderOpacity=100,homeRows=0))
    verify(LauncherAppearanceScope.restore(original,LauncherAppearanceScope.Scope.DRAWER) == original.copy(drawerOpacity=100,drawerRows=0))
    verify(LauncherAppearanceScope.restore(original,LauncherAppearanceScope.Scope.DOCK) == original.copy(dockOpacity=p.AUTO))
    verify(LauncherAppearanceScope.restore(original,LauncherAppearanceScope.Scope.ICONS) == original)
    verify(p.dockColor(p.AUTO,true,surface) == 0x66000000)
    println("$cases verificações de opacidade, backup e restauração aprovadas")
}
