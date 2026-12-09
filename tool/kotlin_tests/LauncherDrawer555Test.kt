package alsistemas.uaisentinela.launcher

private data class Entry(val key: String, val label: String, val pkg: String, val installed: Long)

fun main() {
    val controller = LauncherDrawerController<Entry>({ it.label }, { it.pkg }, { it.key }, { it.pkg }, { it.installed })
    val apps = listOf(Entry("a", "Água", "p.a", 4), Entry("b", "Banco", "p.b", 5),
        Entry("c", "Câmera", "p.a", 7), Entry("d", "Drive", "p.d", 0))
    var checks = 0
    fun verify(catalog: List<Entry>) {
        controller.replaceCatalog(catalog)
        val index = LauncherDrawerPolicy.index(catalog, { it.label }, { it.pkg })
        val recentApps = catalog.filter { it.installed > 0 }.sortedByDescending { it.installed }.distinctBy { it.pkg }.take(8)
        for (query in listOf("", "agua", "  CÂMERA ", "p.a", "nada"))
            for (hidden in listOf(emptySet(), setOf("a", "c"), setOf("a", "b", "c", "d")))
                for (recent in listOf(false, true)) for (horizontal in listOf(false, true))
                    for (page in listOf(-1, 0, 1, 99)) for (size in listOf(1, 2, 9)) {
                        val eligible = if (recent) recentApps.filterNot { it.key in hidden } else emptyList()
                        val showing = recent && eligible.isNotEmpty()
                        val expected = if (showing) eligible else LauncherDrawerPolicy.filter(index, query).filterNot { it.key in hidden }
                        val expectedIndex = page.coerceIn(0, LauncherGridPolicy.pageCount(expected.size, size) - 1)
                        val result = controller.results(query, hidden, recent, horizontal, page, size)
                        check(result.filtered == expected)
                        check(result.pageIndex == expectedIndex)
                        check(result.page == if (horizontal) LauncherDrawerPolicy.page(expected, expectedIndex, size) else expected)
                        check(result.showingRecent == showing)
                        checks += 4
                    }
    }
    verify(apps); controller.clearCache(); verify(apps.reversed()); verify(emptyList())
    println("$checks verificações de equivalência da gaveta aprovadas")
}
