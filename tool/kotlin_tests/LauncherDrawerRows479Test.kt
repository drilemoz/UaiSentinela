package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherGridPolicy
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    fun plan(rows: Int, height: Int, gap: Int = 4, icon: Int = 48, line: Int = 17) =
        p.drawerRows(rows, height, gap, icon, 32, line, 2, 48)
    val eight = plan(8, 600)
    verify(eight.rows == 8 && eight.icon == 48 && eight.lines == 1)
    verify(p.pageCount(102, 4 * eight.rows) == 4)
    verify(plan(6, 600).lines == 2)
    val automatic = plan(0, 600)
    verify(automatic.rows == 6 && automatic.lines == 2 && automatic.icon == 48)
    verify(plan(8, 450).rows < 8)
    verify(plan(8, 520).icon < 48)
    verify(plan(8, 0).rows == 1)
    verify(plan(8, 600, line = 30).rows < 8 || plan(8, 600, line = 30).icon < 48)
    for (height in 100..900 step 25) for (rows in p.rows) for (gap in p.gaps) {
        val a = plan(rows, height, gap)
        verify(a.rows >= 1 && a.icon in 32..48 && a.lines in 1..2 && a.height >= 48)
        verify(a.height >= a.icon + 17 * a.lines + a.padding * 2)
        if (rows > 0) verify(a.rows <= rows)
        else verify(a.icon == 48 && a.lines == 2)
        verify(a.rows * a.height + (a.rows - 1) * gap <= height)
    }
    println("$n verificações de grade adaptativa aprovadas")
}
