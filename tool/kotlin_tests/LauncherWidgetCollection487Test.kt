package alsistemas.uaisentinela.launcher
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as P
fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok); count++ }
    fun pending(id: Int) = P.State(pending=id, stage=P.Stage.BIND, provider="pkg/Widget$id", height=180)
    fun active(id: Int) = P.activate(pending(id))
    verify(P.migrate(P.State()) == P.Collection())
    verify(P.migrate(active(1)).widgets == listOf(active(1)))
    verify(P.migrate(pending(1)).transaction == pending(1))
    verify(!P.Collection(listOf(active(1),active(1))).valid())
    verify(!P.Collection(listOf(active(1)),pending(1)).valid())
    verify(!P.Collection(listOf(pending(1))).valid())
    verify(!P.Collection(transaction=active(1)).valid())
    verify(!P.Collection((1..5).map(::active)).valid())
    for (size in 0..P.MAX_WIDGETS) {
        val records = (1..size).map(::active)
        val state = P.Collection(records)
        verify(state.valid()); verify(state.canAdd() == (size < P.MAX_WIDGETS))
        val owned = (1..7).toList().toIntArray()
        verify(P.orphans(owned,state) == (size+1..7).toList())
        if (state.canAdd()) {
            val transaction = state.copy(transaction=pending(size+1))
            verify(transaction.valid()); verify(!transaction.canAdd())
            verify(P.orphans(owned,transaction) == (size+2..7).toList())
            verify(transaction.copy(transaction=P.State()) == state)
            verify(transaction.complete().widgets == records + active(size+1))
            verify(transaction.complete().transaction == P.State())
        }
        for (id in 0..6) {
            val removed = state.remove(id)
            verify(removed.valid()); verify(removed.widgets == records.filterNot { it.active == id })
            for (height in listOf(-1,0,63,64,90,180,300,480,481,999)) {
                val resized = state.resize(id,height)
                verify(resized.valid()); verify(resized.widgets.map { it.active } == records.map { it.active })
                verify(resized.widgets.all { it.height == if (it.active == id) P.height(height) else 180 })
            }
            for (delta in -2..2) {
                val moved = state.move(id,delta)
                verify(moved.valid()); verify(moved.widgets.toSet() == records.toSet())
                val index = records.indexOfFirst { it.active == id }
                if (index >= 0 && delta in listOf(-1,1) && index+delta in records.indices) {
                    verify(moved.widgets[index+delta].active == id)
                    verify(moved.move(id,-delta) == state)
                } else verify(moved == state)
            }
        }
    }
    verify(P.orphans(intArrayOf(1,2),P.Collection(listOf(active(1),active(1)))).isEmpty())
    println("$count verificações Kotlin de coleção de widgets aprovadas")
}
