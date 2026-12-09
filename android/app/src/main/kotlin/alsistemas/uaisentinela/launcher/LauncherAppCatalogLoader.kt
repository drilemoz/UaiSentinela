package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context

/** Catalog query runs on the caller's worker; no references to views or Activity. */
internal object LauncherAppCatalogLoader {
    fun query(context: Context, seedDock: Boolean): Result<Pair<List<LauncherApp>, List<ComponentName>>> = runCatching {
        val catalog = LauncherApps.load(context)
        catalog to if (seedDock) LauncherApps.defaultDock(context, catalog) else emptyList()
    }
    fun display(apps: List<LauncherApp>, modules: List<LauncherApp>, label: (LauncherApp) -> String): List<LauncherApp> {
        val collator = java.text.Collator.getInstance()
        return (apps + modules).map { it.copy(label = label(it)) }
            .sortedWith { a, b -> collator.compare(a.label, b.label) }
    }
}
