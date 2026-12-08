package alsistemas.uaisentinela.launcher

fun main() {
    val cases = listOf(
        Triple(0L, 100L, 100), Triple(100L, 100L, 0), Triple(25L, 100L, 75),
        Triple(1L, 3L, 67), Triple(2L, 3L, 33), Triple(0L, Long.MAX_VALUE, 100),
        Triple(Long.MAX_VALUE, Long.MAX_VALUE, 0), Triple(-1L, 10L, null),
        Triple(11L, 10L, null), Triple(0L, 0L, null), Triple(0L, -1L, null),
        Triple(null, 100L, null), Triple(10L, null, null), Triple(null, null, null)
    )
    for ((available, total, expected) in cases) {
        val reading = LauncherResourceReading(available, total)
        check(reading.usedPercent == expected)
        val text = reading.summary("RAM") { "$it B" }
        if (expected == null) check(text == "RAM: indisponível")
        else check(text == "RAM: $expected% em uso · $available B livres / $total B")
    }
    println("28 verificações de recursos aprovadas")
}
