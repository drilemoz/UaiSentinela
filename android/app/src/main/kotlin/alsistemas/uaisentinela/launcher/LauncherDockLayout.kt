package alsistemas.uaisentinela.launcher

/** Five visual slots; the central drawer is never part of the persisted dock list. */
internal object LauncherDockLayout {
    const val CENTER = 2
    fun <T> slots(values: List<T>): List<T?> = listOf(
        values.getOrNull(0), values.getOrNull(1), null,
        values.getOrNull(2), values.getOrNull(3)
    )
}
