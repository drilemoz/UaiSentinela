package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Event
import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Surface

fun main() {
    val h = LauncherInteractionHistory(3) { 42L }
    check(h.snapshot().contains("Nenhuma interação"))
    h.record(Event.DOWN_APP, Surface.DRAWER)
    h.record(Event.UP, Surface.DRAWER)
    h.record(Event.GRID_CLICK_APP, Surface.DRAWER)
    val first = h.snapshot()
    check(first.contains("#1 42 DRAWER DOWN_APP"))
    check(first.indexOf("#1") < first.indexOf("#2"))
    check(first.indexOf("#2") < first.indexOf("#3"))
    h.record(Event.OPEN_FAILED)
    val next = h.snapshot()
    check(!next.contains("#1 "))
    check(next.contains("#2 42 DRAWER UP"))
    check(next.contains("#4 42 NONE OPEN_FAILED"))
    check(next.contains("UP não garante clique"))
    check(runCatching { LauncherInteractionHistory(0) }.isFailure)
    val concurrent = LauncherInteractionHistory(80) { 1L }
    val workers = (1..4).map { Thread { repeat(100) { concurrent.record(Event.OPEN_REQUEST) } }.apply { start() } }
    workers.forEach { it.join() }
    val lines = concurrent.snapshot().lines().filter { it.startsWith("#") }
    check(lines.size == 80)
    check(lines.first().startsWith("#321 "))
    check(lines.last().startsWith("#400 "))
    println("12 verificações do histórico de interação aprovadas")
}
