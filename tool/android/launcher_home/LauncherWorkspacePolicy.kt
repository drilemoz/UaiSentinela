package alsistemas.uaisentinela.launcher

/** Explicit selection, without overwriting existing or unavailable shortcuts. */
internal object LauncherWorkspacePolicy {
    fun remaining(count: Int, limit: Int): Int = (limit.coerceAtLeast(0) - count.coerceAtLeast(0)).coerceAtLeast(0)

    fun <T> additions(existing: List<T>, selected: List<T>, available: Set<T>, limit: Int): List<T> =
        selected.asSequence().distinct().filter { it !in existing && it in available }
            .take(remaining(existing.size, limit)).toList()
}
