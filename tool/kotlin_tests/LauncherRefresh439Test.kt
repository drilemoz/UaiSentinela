package alsistemas.uaisentinela.launcher

fun main() {
    var cases = 0
    for (active in listOf(false,true)) for (clock in listOf(false,true))
        for (battery in listOf(false,true)) for (widget in listOf(null, 30_000L, 60_000L))
            for (wall in listOf(-60_001L,-1L,0L,1L,15_000L,30_000L,59_999L,60_000L,1_800_000_000_000L)) {
                val expected = mutableListOf<Long>()
                if (clock) expected += 60_000L - ((wall % 60_000L + 60_000L) % 60_000L)
                if (battery) expected += 15_000L
                if (widget != null) expected += widget
                check(LauncherRefreshPolicy.nextDelay(active,clock,battery,widget,wall) == if(active) expected.minOrNull() else null)
                cases++
            }
    for (interval in listOf(15_000L,30_000L,60_000L)) for (last in listOf(null, 100_000L))
        for (now in listOf(0L,99_999L,100_000L,100_001L,100_000L+interval-1,100_000L+interval,100_000L+interval+1)) {
            check(LauncherRefreshPolicy.due(last,now,interval) == (last == null || now < last || now >= last+interval))
            check(LauncherRefreshPolicy.remaining(last, now, interval) == if(last == null || now < last || now >= last+interval) 1L else interval-(now-last))
            cases += 2
        }
    println("$cases casos de agendamento aprovados")
}
