package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherIconRasterPolicy
    var cases = 0
    fun verify(ok: Boolean) { check(ok) { "case ${cases + 1}" }; cases++ }
    verify(p.fit(512, 512, 144) == LauncherIconRasterPolicy.Bounds(0, 0, 144, 144))
    verify(p.fit(512, 256, 144) == LauncherIconRasterPolicy.Bounds(0, 36, 144, 72))
    verify(p.fit(256, 512, 144) == LauncherIconRasterPolicy.Bounds(36, 0, 72, 144))
    verify(p.fit(-1, -1, 144) == LauncherIconRasterPolicy.Bounds(0, 0, 144, 144))
    for (w in listOf(1, 32, 96, 192, 512, 1024, 2048, 4096, 16384, Int.MAX_VALUE))
        for (h in listOf(1, 32, 96, 192, 512, 1024, 2048, 4096, 16384, Int.MAX_VALUE))
            for (px in listOf(0, 1, 48, 96, 108, 144, 192, 256, 384, 512, 1024)) {
                val side = p.size(px)
                val b = p.fit(w,h,px)
                verify(b.width in 1..side && b.height in 1..side && maxOf(b.width,b.height)==side)
                verify(b.left >= 0 && b.top >= 0 && b.left+b.width<=side && b.top+b.height<=side)
                verify(kotlin.math.abs(b.width - w.toDouble()*side/maxOf(w,h)) <= 1.0)
                verify(kotlin.math.abs(b.height - h.toDouble()*side/maxOf(w,h)) <= 1.0)
                val sample = p.sampleSize(w,h,px)
                verify(sample > 0 && sample and (sample-1) == 0)
                verify(maxOf(w,h)/sample <= p.MAX_DECODE_SIDE)
                verify(sample == 1 || maxOf(w,h)/sample >= side)
                verify(maxOf(w,h)>p.MAX_DECODE_SIDE || sample==1)
            }
    for (px in listOf(96,144,192,256,384,512)) {
        val budget = LauncherMemoryPolicy.iconBudget(128, true)
        verify(LauncherMemoryPolicy.warmCapacity(budget, px).toLong()*px*px*4 <= budget)
    }
    println("$cases verificações de geometria e orçamento de ícones aprovadas")
}
