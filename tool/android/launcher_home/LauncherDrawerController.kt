package alsistemas.uaisentinela.launcher

/** Local catalog and search results; navigation and preferences remain with the Activity. */
internal class LauncherDrawerController<T>(
    private val label: (T) -> String,
    private val searchTerms: (T) -> String,
    private val key: (T) -> String,
    private val packageName: (T) -> String,
    private val installedAt: (T) -> Long,
) {
    private var drawerEntries = emptyList<LauncherDrawerPolicy.Entry<T>>()
    private val drawerResultCache = LauncherDrawerPolicy.ResultCache<T>()
    private var recentInstalled = emptyList<T>()

    data class Results<T>(val filtered: List<T>, val page: List<T>, val pageIndex: Int, val showingRecent: Boolean)

    fun replaceCatalog(displayed: List<T>) {
        recentInstalled = displayed.filter { installedAt(it) > 0L }
            .sortedByDescending(installedAt).distinctBy(packageName).take(8)
        drawerResultCache.clear()
        drawerEntries = LauncherDrawerPolicy.index(displayed, label, searchTerms)
    }

    fun clearCache() = drawerResultCache.clear()

    fun results(query: String, hidden: Set<String>, recent: Boolean, horizontal: Boolean,
                drawerPage: Int, drawerPageSize: Int, group: (List<T>) -> List<T> = { it }): Results<T> {
        val complete = drawerResultCache.get(drawerEntries, query) { LauncherDrawerPolicy.filter(drawerEntries, query) }
        val recentApps = if (recent) recentInstalled.filterNot { key(it) in hidden } else emptyList()
        val showingRecent = recent && recentApps.isNotEmpty()
        val visible = complete.filterNot { key(it) in hidden }
        val filtered = if (showingRecent) recentApps else if (query.isBlank() && !recent) group(visible) else visible
        val pageIndex = drawerPage.coerceIn(0, LauncherGridPolicy.pageCount(filtered.size, drawerPageSize) - 1)
        return Results(filtered, if (horizontal) LauncherDrawerPolicy.page(filtered, pageIndex, drawerPageSize) else filtered,
            pageIndex, showingRecent)
    }
}
