package alsistemas.uaisentinela.launcher

fun main() {
    var checks=0
    fun verify(b:Boolean) { check(b) { "check ${checks+1}" }; checks++ }
    // A drawer that recovers the two 48dp rows never has fewer automatic or manual rows.
    for (height in 200..800 step 20) for (requested in LauncherGridPolicy.rows) for (icon in LauncherGridPolicy.sizes) {
        fun plan(h:Int)=LauncherGridPolicy.drawerRows(requested,h,4,icon,32,17,2,48)
        verify(plan(height+96).rows>=plan(height).rows)
    }
    val p=LauncherWidgetGridPolicy
    val cells=(0 until 24).associateWith { i -> val x=(i%4)*80; val y=(5-i/4)*80; LauncherWidgetGridPolicy.Rect(x,y,x+80,y+80) }
    val viewport=LauncherWidgetGridPolicy.Rect(0,0,320,480)
    val candidates=(1..4).flatMap { w -> (1..4).flatMap { h -> p.choices(setOf(3,7),4,w,h) } }.mapNotNull { c -> p.rectangle(p.slots(c,4)!!,cells,viewport)?.let { c to it } }.toMap()
    val initial=LauncherWidgetGridPolicy.Cell(0,4,1,1);val origin=candidates.getValue(initial)
    verify(p.snap(initial,origin,candidates,80f,-80f,false,false)==LauncherWidgetGridPolicy.Cell(5,4,1,1))
    verify(p.snap(initial,origin,candidates,80f,0f,true,false)==LauncherWidgetGridPolicy.Cell(0,4,2,1))
    verify(p.snap(initial,origin,candidates,0f,-80f,false,true)==LauncherWidgetGridPolicy.Cell(0,4,1,2))
    verify(p.snap(initial,origin,candidates,80f,-80f,true,true)==LauncherWidgetGridPolicy.Cell(0,4,2,2))
    for (dx in -320..320 step 40) for(dy in -480..480 step 40) for(r in listOf(false,true)) for(t in listOf(false,true)) {
        val c=p.snap(initial,origin,candidates,dx.toFloat(),dy.toFloat(),r,t)
        verify(c in candidates)
        verify(p.slots(c,4)!!.none{it in setOf(3,7)})
        verify(if(r||t) c.slot==initial.slot else c.wide==initial.wide&&c.tall==initial.tall)
        if(r&&!t)verify(c.tall==initial.tall)
        if(t&&!r)verify(c.wide==initial.wide)
    }
    verify(p.snap(initial,origin,candidates,Float.NaN,0f,false,false)==initial)
    println("$checks verificações de capacidade e edição de widgets aprovadas")
}
