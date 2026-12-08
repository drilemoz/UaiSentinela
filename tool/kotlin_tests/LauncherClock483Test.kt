package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherClockPolicy
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    for (w in listOf(200,360,800)) for (h in listOf(200,600,900)) for (size in listOf(32,64,88,112)) for (x in listOf(0,123,500,1000)) for (y in listOf(0,321,500,1000)) {
        val initial = LauncherClockConfig(x,y,size)
        fun b(c: LauncherClockConfig) = p.layout(w,h,p.requestedWidthDp(c),p.requestedHeightDp(c),c).clock
        val drag = LauncherClockEditGesture(initial,w,h,b(initial),10f,20f,0f)
        verify(drag.move(10f,20f) == initial)
        val shifted = drag.move(10000f,-10000f)
        verify(shifted.size == size && shifted.y == 0 && shifted.x == if (b(initial).width == w) x else 1000)
        val pinch = LauncherClockEditGesture(shifted,w,h,b(shifted),10f,20f,100f)
        for (span in listOf(1f,50f,100f,200f,10000f,Float.NaN,0f)) {
            val resized = pinch.resize(span)
            verify(resized.x == shifted.x && resized.y == shifted.y && resized.size in 32..112)
            verify(resized.size == p.scaledSize(size,span/100f))
            val rebase = LauncherClockEditGesture(resized,w,h,b(resized),90f,50f,0f)
            verify(rebase.move(90f,50f)==resized)
            verify(rebase.resize(200f)==resized)
        }
    }
    println("$n verificações Kotlin/JVM aprovadas")
}
