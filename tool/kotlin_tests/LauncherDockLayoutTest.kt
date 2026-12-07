package alsistemas.uaisentinela.launcher

fun main() {
    val inputs = listOf(emptyList(), listOf("a"), listOf("a", "b"), listOf("a", "b", "c"), listOf("a", "b", "c", "d"), listOf("d", "c", "b", "a"), listOf("a", "b", "c", "d", "e"))
    for (input in inputs) {
        val slots = LauncherDockLayout.slots(input)
        check(slots.size == 5)
        check(slots[LauncherDockLayout.CENTER] == null)
        check(slots.filterNotNull() == input.take(4))
    }
    check(LauncherDockLayout.slots(listOf("a","b","c","d")) == listOf("a","b",null,"c","d"))
    println("LauncherDockLayout: 22 verificações OK")
}
