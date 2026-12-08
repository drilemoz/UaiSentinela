package alsistemas.uaisentinela.launcher
import alsistemas.uaisentinela.launcher.LauncherWidgetGridPolicy as G
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as P
fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok); checks++ }
    for (columns in 1..12) for (slot in -1..24) for (wide in 0..5) for (tall in 0..5) {
        val cell = G.Cell(slot, columns, wide, tall)
        val expected = slot in 0..23 && wide in 1..4 && tall in 1..4 && slot % columns + wide <= columns && slot + (tall-1)*columns + wide <= 24
        val slots = G.slots(cell,columns)
        verify((slots != null) == expected)
        verify(cell.valid() == expected)
        if (slots != null) {
            verify(slots.size == wide*tall && slots.all { it in 0..23 })
            verify(G.resolve(emptySet(),columns,listOf(1 to cell))[1] == slots)
            verify(G.resolve(setOf(slots.last()),columns,listOf(1 to cell)).isEmpty())
            verify(G.resolve(emptySet(),columns,listOf(1 to cell, 2 to cell)).keys == setOf(1))
            verify(G.slots(cell,columns+1) == null)
            verify(cell in G.choices(emptySet(),columns,wide,tall))
        }
    }
    val cell = G.Cell(1,4,2,2)
    val other = G.Cell(3,4,1,2)
    val slots = G.slots(cell,4)!!
    verify(slots == setOf(1,2,5,6))
    verify(G.resolve(setOf(5),4,listOf(1 to cell,2 to other)).keys == setOf(2))
    verify(G.resolve(emptySet(),4,listOf(1 to cell,2 to other)).keys == setOf(1,2))
    val viewport = G.Rect(0,0,400,600)
    val visible = (0..23).associateWith { i -> G.Rect((i%4)*100,(5-i/4)*100,(i%4+1)*100,(6-i/4)*100) }
    verify(G.rectangle(slots,visible,viewport) == G.Rect(100,400,300,600))
    verify(G.rectangle(slots,visible-2,viewport) == null)
    verify(G.rectangle(slots,visible,G.Rect(0,0,400,599)) == null)
    verify(G.rectangle(emptySet(),visible,viewport) == null)
    verify(G.fits(200,200,100,100,0,0)); verify(!G.fits(200,200,201,100,0,0))
    verify(!G.fits(200,200,100,100,199,0)); verify(!G.fits(200,200,100,100,0,199))
    val a=P.State(active=1,provider="pkg/A"); val b=P.State(active=2,provider="pkg/B",page=1)
    val base=P.Collection(listOf(a,b))
    verify(base.valid()); verify(a.cell == null)
    val placed=base.placeCell(1,1,cell)
    verify(placed.valid()); verify(placed.record(1) == a.copy(page=1,cell=cell)); verify(placed.record(2) == b)
    verify(!a.copy(cell=cell).valid()); verify(!a.copy(page=1,cell=cell.copy(wide=9)).valid())
    verify(placed.place(1,0,100,"center").record(1) == a.copy(page=0))
    verify(placed.placeCell(1,0,null).record(1) == a.copy(page=1))
    verify(placed.remove(2).record(1) == placed.record(1))
    verify(placed.resize(1,220).record(1)?.cell == cell)
    verify(P.orphans(intArrayOf(1,2,3),placed) == listOf(3))
    verify(P.migrate(a).record(1)?.cell == null)
    verify(placed.move(1,1).record(1) == placed.record(1))
    println("$checks verificações de ocupação, retângulos e persistência lógica aprovadas")
}
