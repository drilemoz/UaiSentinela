package alsistemas.uaisentinela.launcher

fun main() {
    var cases = 0
    for (loaded in listOf(false,true)) for (dirty in listOf(false,true)) for (registered in listOf(false,true)) {
        val interval = if (registered) 300_000L else 60_000L
        for (last in listOf(0L,100_000L,1_000_000L)) for (delta in listOf(-1L,0L,1L,59_999L,60_000L,299_999L,300_000L,interval+1)) {
            val expected = loaded && !dirty && delta >= 0 && delta < interval
            check(LauncherRefreshPolicy.catalogFresh(loaded,dirty,registered,last,last+delta) == expected); cases++
        }
    }
    for (active in listOf(false,true)) for (clock in listOf(false,true)) for (battery in listOf(false,true))
        for (widget in listOf(null,1L,30_000L,60_000L)) for (wall in listOf(0L,59999L,60000L,1780000000000L))
            for (delay in listOf(-1L,0L,1L,100L,5000L,14999L,15000L,30000L)) {
                val expected = listOfNotNull(if(clock) 60000L-wall%60000L else null,if(battery) delay.coerceIn(1L,15000L) else null,widget).minOrNull()
                check(LauncherRefreshPolicy.nextDelay(active,clock,battery,widget,wall,delay) == if(active) expected else null); cases++
            }
    check(LauncherMemoryPolicy.ICON_IDLE_SECONDS == 15L); cases++
    check(LauncherMemoryPolicy.ICON_QUEUE_LIMIT == 128); cases++
    println("$cases verificações de desempenho 498 aprovadas")
}
