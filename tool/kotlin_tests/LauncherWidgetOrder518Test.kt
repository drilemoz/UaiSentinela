package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok) { "Order case ${count + 1}" }; count++ }
    val all = HomeShortcut.values().toList()
    val grouped = LauncherWidgetPolicy.shortcutGroups().flatMap { it.second }
    verify(grouped.size == all.size)
    verify(grouped.toSet() == all.toSet())
    verify(LauncherWidgetPolicy.selectedOrder(emptyList(), all).size == 4)
    for (a in all) for (b in all.filter { it != a }) {
        val order = listOf(a,b)
        verify(LauncherWidgetPolicy.selectedOrder(order,listOf(b,a)) == order)
        verify(LauncherWidgetPolicy.selectedOrder(order,listOf(b)) == listOf(b))
        verify(LauncherWidgetPolicy.moveShortcut(order,b,-1) == listOf(b,a))
        verify(LauncherWidgetPolicy.moveShortcut(order,a,1) == listOf(b,a))
        verify(LauncherWidgetPolicy.moveShortcut(order,a,-1) == order)
        verify(LauncherWidgetPolicy.moveShortcut(order,b,1) == order)
        verify(LauncherWidgetPolicy.moveShortcut(order,a,2) == order)
        val moved = LauncherWidgetConfig(HomeWidget.ENERGY, LauncherWidgetPolicy.moveShortcut(order,a,1))
        verify(LauncherWidgetPolicy.decode(moved.widget.id,LauncherWidgetPolicy.encode(moved)) == moved)
    }
    println("Widget order: $count cases passed")
}
