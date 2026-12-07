package alsistemas.uaisentinela.launcher

/** Reuses the existing local drawer search policy for settings labels. */
internal object LauncherSettingsSearch {
    fun matches(query: String, category: String, action: String): Boolean =
        LauncherDrawerPolicy.filter(LauncherDrawerPolicy.index(listOf(action), { it }, { category }), query).isNotEmpty()
}
