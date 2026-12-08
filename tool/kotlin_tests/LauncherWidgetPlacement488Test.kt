package alsistemas.uaisentinela.launcher
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as P
fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok); checks++ }
    val a = P.State(active=1, provider="pkg/A")
    val b = P.State(active=2, provider="pkg/B", page=1)
    val base = P.Collection(listOf(a,b))
    verify(base.valid()); verify(a.page == P.ALL_PAGES && a.widthPercent == 100 && a.alignment == "center")
    for (count in 1..5) for (page in 0 until count) for (target in -1..4) {
        val placed = base.place(1,target,60,"end")
        val record = placed.record(1)!!
        verify(placed.valid()); verify(placed.record(2) == b)
        verify(P.visible(record,page,count) == (target == -1 || page == target.coerceIn(0,count-1)))
        verify(P.visible(a,page,count)); verify(record.widthPercent == 60 && record.alignment == "end")
        verify(placed.resize(1,210).record(1) == record.copy(height=210))
        verify(placed.move(1,1).record(1) == record)
        verify(P.orphans(intArrayOf(1,2,3),placed) == listOf(3))
    }
    verify(base.place(1,-99,0,"bad").record(1) == a.copy(widthPercent=25))
    verify(base.place(1,99,999,"start").record(1) == a.copy(page=4,alignment="start"))
    verify(base.place(999,1,50,"end") == base)
    verify(!a.copy(page=5).valid()); verify(!a.copy(widthPercent=24).valid()); verify(!a.copy(alignment="bad").valid())
    for (available in listOf(0,1,30,120,240,360,720,1200)) for (pct in listOf(-5,25,50,75,100,200))
        for (min in listOf(0,60,150,400,1500)) for (max in listOf(0,50,200,600,1500)) {
            val w = P.widthFor(available,pct,min,max,true)
            verify(w in 0..available)
            verify(P.widthFor(available,pct,min,max,false) == available)
            if (available > 0) {
                val low = min.coerceIn(1,available)
                val high = if(max>0) max.coerceIn(low,available) else available
                verify(w in low..high)
                verify(P.widthFor(available,pct+1,min,max,true) >= w)
            }
        }
    verify(P.widthFor(360,50,100,300,true) == 180)
    verify(P.widthFor(360,25,140,300,true) == 140)
    verify(P.widthFor(360,100,100,250,true) == 250)
    println("$checks verificações de posicionamento e largura aprovadas")
}
