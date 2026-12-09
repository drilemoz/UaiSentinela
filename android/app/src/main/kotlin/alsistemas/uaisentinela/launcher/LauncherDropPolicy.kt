package alsistemas.uaisentinela.launcher

/** Independent validation for local workspace and dock drops. */
internal object LauncherDropPolicy {
    fun contains(x: Float, y: Float, left: Int, top: Int, right: Int, bottom: Int): Boolean =
        x.isFinite() && y.isFinite() && x >= left && x < right && y >= top && y < bottom

    /** Middle visual slot opens the drawer and is not a drop target. */
    fun dockIndex(visual: Int): Int? = when (visual) {
        0, 1 -> visual
        3, 4 -> visual - 1
        else -> null
    }

    fun <T : Any> validCell(slots: List<T?>, item: T, position: Int): Boolean =
        LauncherCellPolicy.drop(slots, item, position) != null
}
