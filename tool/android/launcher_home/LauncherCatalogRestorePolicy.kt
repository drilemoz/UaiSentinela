package alsistemas.uaisentinela.launcher

internal object LauncherCatalogRestorePolicy {
    /** An activity rename may be recovered only when all mappings agree on the drawable. */
    fun packageFallback(mapping: Map<String, String>): Map<String, String> = mapping.entries
        .groupBy { it.key.substringBefore('/') }
        .mapNotNull { (pkg, entries) -> entries.map { it.value }.distinct().singleOrNull()?.let { pkg to it } }
        .toMap()

    fun index(keys: List<String>, anchor: String?, previousIndex: Int): Int {
        if (keys.isEmpty()) return 0
        val found = if (anchor == null) -1 else keys.indexOf(anchor)
        return if (found >= 0) found else previousIndex.coerceIn(0, keys.lastIndex)
    }
}
