package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherClockPolicy
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    verify(p.normalize(-1, 1200, 200) == LauncherClockConfig(0,1000,112))
    verify(p.normalize(500, 0, 1) == LauncherClockConfig(500,0,32))
    verify(p.position(50f, 100, 0) == 500)
    verify(p.position(-30f, 100, 0) == 0)
    verify(p.position(130f, 100, 0) == 1000)
    verify(p.position(10f, 0, 420) == 420)
    verify(p.position(Float.NaN, 100, 650) == 650)
    verify(p.layout(400, 800, 200, 100, LauncherClockConfig()).clock == LauncherClockPolicy.Bounds(100,0,200,100))
    verify(p.layout(400, 800, 200, 100, LauncherClockConfig()).grid == LauncherClockPolicy.Bounds(0,100,400,700))
    verify(p.layout(400,800,200,100,LauncherClockConfig(1000,1000)).grid == LauncherClockPolicy.Bounds(0,0,400,700))
    verify(p.layout(400,800,200,100,LauncherClockConfig(1000,1000)).clock == LauncherClockPolicy.Bounds(200,700,200,100))
    verify(p.layout(0,0,300,300,LauncherClockConfig()).grid == LauncherClockPolicy.Bounds(0,0,0,0))
    for (w in listOf(0,100,400,900)) for (h in listOf(0,50,400,1000)) for (x in listOf(0,500,1000)) for (y in listOf(0,250,500,750,1000)) {
        val (c,g) = p.layout(w,h,256,104,LauncherClockConfig(x,y,64))
        verify(c.left >= 0 && c.top >= 0 && c.left+c.width <= w && c.top+c.height <= h)
        verify(g.top >= 0 && g.top+g.height <= h && (g.top+g.height <= c.top || g.top >= c.top+c.height))
    }
    val b=LauncherBackupPolicy
    verify(b.validScalar("launcher_names","clock_x",1000))
    verify(!b.validScalar("launcher_names","clock_y",-1))
    verify(!b.validScalar("launcher_names","clock_size",113))
    verify(b.validScalar("launcher_names","clock_size",112))
    verify(b.validScalar("launcher_names","clock_size",89))
    verify(b.validScalar("launcher_names","clock_size",64))
    verify(!b.validScalar("launcher_names","clock_size","64"))
    println("$n casos Kotlin/JVM aprovados")
}
