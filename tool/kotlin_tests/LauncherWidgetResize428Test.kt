package alsistemas.uaisentinela.launcher
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as P
fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok); count++ }
    val normal = P.heightBounds(180, 90, 300, true)
    verify(normal.minimum == 90); verify(normal.maximum == 300); verify(normal.initial == 180)
    verify(normal.adjustable); verify(normal.clamp(20) == 90); verify(normal.clamp(600) == 300)
    verify(P.heightBounds(180, 200, 120, true) == P.HeightBounds(180, 480, 180))
    verify(P.heightBounds(180, 0, 0, true) == P.HeightBounds(180, 480, 180))
    verify(P.heightBounds(180, 90, 300, false) == P.HeightBounds(180, 180, 180))
    verify(!P.heightBounds(180, 90, 300, false).adjustable)
    verify(P.heightBounds(20, 10, 50, true) == P.HeightBounds(64, 64, 64))
    verify(P.heightBounds(900, 700, 1200, true) == P.HeightBounds(480, 480, 480))
    verify(P.heightBounds(0, 0, 0, false).initial == 180)
    val old = P.State(active=1, provider="pkg/Widget", height=300)
    verify(old.valid()); verify(old.copy(height=450).valid()); verify(!old.copy(height=481).valid())
    verify(!old.copy(height=63).valid()); verify(old.copy(height=64).valid())
    verify(normal.clamp(old.height) == 300)
    println("$count verificações Kotlin de redimensionamento aprovadas")
}
