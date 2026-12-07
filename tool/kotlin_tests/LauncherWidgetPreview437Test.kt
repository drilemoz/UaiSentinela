package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherWidgetPreviewPolicy
    var n=0
    fun verify(ok:Boolean) { check(ok) { "case ${n+1}" }; n++ }
    verify(p.label(null)=="Widget")
    verify(p.label("   ")=="Widget")
    verify(p.label(" Relógio ")=="Relógio")
    verify(p.fit(800,400)==LauncherWidgetPreviewPolicy.Size(256,128))
    verify(p.fit(400,800)==LauncherWidgetPreviewPolicy.Size(128,256))
    verify(p.fit(0,100)==LauncherWidgetPreviewPolicy.Size(256,256))
    for (w in listOf(-1,0,1,10,100,1000,Int.MAX_VALUE)) for (h in listOf(-1,0,1,10,100,1000,Int.MAX_VALUE)) for (limit in listOf(1,96,256,1000)) {
        val size=p.fit(w,h,limit)
        verify(size.width in 1..limit.coerceAtMost(256) && size.height in 1..limit.coerceAtMost(256))
        if (w>0 && h>0) verify(maxOf(size.width,size.height)==limit.coerceAtMost(256))
    }
    println("$n casos Kotlin/JVM aprovados")
}
