package alsistemas.uaisentinela.launcher
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as P
fun main() {
    var count = 0
    fun verify(condition: Boolean) { check(condition); count++ }
    val empty = P.State()
    val bind = P.State(pending=10, stage=P.Stage.BIND, provider="pkg/Widget")
    val config = bind.copy(stage=P.Stage.CONFIG)
    val active = P.activate(config)
    verify(empty.valid()); verify(bind.valid()); verify(config.valid()); verify(active.valid())
    verify(active.active == 10 && active.pending == P.NONE && active.stage == P.Stage.NONE)
    verify(!bind.copy(active=2).valid()); verify(!bind.copy(provider="").valid())
    verify(!bind.copy(stage=P.Stage.NONE).valid()); verify(!empty.copy(provider="pkg/Widget").valid())
    verify(!empty.copy(height=301).valid()); verify(!empty.copy(active=0).valid())
    verify(P.accepts(bind,P.REQUEST_BIND,null)); verify(P.accepts(bind,P.REQUEST_BIND,10))
    verify(!P.accepts(bind,P.REQUEST_BIND,11)); verify(!P.accepts(bind,P.REQUEST_CONFIG,10))
    verify(P.accepts(config,P.REQUEST_CONFIG,10)); verify(!P.accepts(active,P.REQUEST_CONFIG,10))
    verify(!P.accepts(empty,P.REQUEST_BIND,null)); verify(!P.accepts(bind,405,10))
    verify(P.height(10)==120); verify(P.height(1000)==300); verify(P.height(180)==180)
    verify(P.orphans(intArrayOf(10,11,11,-1,0),bind)==listOf(11))
    verify(P.orphans(intArrayOf(10,11),active)==listOf(11)); verify(P.orphans(intArrayOf(10),empty)==listOf(10))
    println("$count verificações Kotlin aprovadas")
}
