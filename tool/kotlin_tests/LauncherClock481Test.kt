package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherClockPolicy
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    for (d in listOf(false,true)) for (drawer in listOf(false,true)) for (compact in listOf(false,true)) {
        verify(LauncherLayoutPolicy.horizontalMargin(d,drawer,compact) == if(d && !drawer) 4 else if(compact) 12 else 16)
    }
    for (size in 32..112) for (factor in listOf(0.1f,0.5f,1f,1.5f,2f,100f,Float.NaN,Float.POSITIVE_INFINITY,-1f,0f)) {
        val next = p.scaledSize(size,factor)
        verify(next in 32..112)
        if (factor == 1f || !factor.isFinite() || factor <= 0) verify(next == size)
    }
    for (w in listOf(200,360,420,800)) for (h in listOf(200,600,900)) for (size in listOf(32,64,88,112)) for (x in listOf(0,500,1000)) for (y in listOf(0,500,1000)) {
        val config = LauncherClockConfig(x,y,size)
        val (c,g) = p.layout(w,h,p.requestedWidthDp(config),p.requestedHeightDp(config),config)
        verify(c.left >= 0 && c.top >= 0 && c.left+c.width <= w && c.top+c.height <= h)
        verify(g.top >= 0 && g.top+g.height <= h && (g.top+g.height <= c.top || g.top >= c.top+c.height))
        val moved = p.move(config,9999f,-9999f,w,h,c)
        verify(moved.x == if(w == c.width) x else 1000)
        verify(moved.y == if(h == c.height) y else 0)
        verify(moved.size == size)
    }
    println("$n verificações Kotlin/JVM aprovadas")
}
