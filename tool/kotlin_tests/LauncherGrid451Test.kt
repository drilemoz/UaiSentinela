package alsistemas.uaisentinela.launcher

fun main() {
    val p = LauncherGridPolicy
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    for (columns in 1..8) {
        val count = p.paddedCount(24, columns)
        val logical = (0 until count).map { p.logical(it, 24, columns) }
        verify(logical.filter { it >= 0 }.sorted() == (0..23).toList())
        verify(logical.takeLast(columns) == (0 until columns).toList())
        verify(p.logical(-1,24,columns) == -1)
        verify(p.logical(count,24,columns) == -1)
        for (total in 0..200) {
            val size = p.pageSize(columns, 400, 80, 4)
            val pages = p.pageCount(total,size)
            verify(pages >= 1 && pages * size >= total && (pages == 1 || (pages-1)*size < total))
        }
    }
    verify(p.columns(6, 300, 80, 4) == 3)
    verify(p.columns(0, 300, 60, 4) == 4)
    verify(p.columns(6, 0, 80, 4) == 1)
    verify(p.validPack("")); verify(p.validPack("com.example.icons")); verify(!p.validPack("../bad")); verify(!p.validPack("com.example/.Main"))
    println("$n verificações de grade aprovadas")
}
