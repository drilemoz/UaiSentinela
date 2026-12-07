package alsistemas.uaisentinela.launcher

/** JVM tests of the actual search policy used by both pickers. */
fun main() {
    val labels = listOf("Relógio digital", "Câmera", "Relógio analógico", "Álbum de fotos", "Câmera")
    val entries = LauncherDrawerPolicy.index(labels.indices.toList(), { labels[it] }, { "" })
    val cases = listOf(
        "" to listOf(0,1,2,3,4),
        "relogio" to listOf(0,2),
        "RELÓGIO DIGITAL" to listOf(0),
        "analogico relogio" to listOf(2),
        "  camera  " to listOf(1,4),
        "album fotos" to listOf(3),
        "inexistente" to emptyList(),
        "digital analogico" to emptyList(),
        "   " to listOf(0,1,2,3,4)
    )
    cases.forEach { (query, expected) ->
        check(LauncherDrawerPolicy.filter(entries, query) == expected) { "Filtro incorreto: $query" }
    }
    println("${cases.size} casos de pesquisa e identidade de origem aprovados")
}
