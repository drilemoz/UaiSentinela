package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import java.text.Collator
import alsistemas.uaisentinela.MainActivity

internal data class LauncherApp(val component: ComponentName, val label: String, val module: ModuleEntry? = null, val firstInstalledAt: Long = 0L)

/** Virtual entries use stable local keys in the drawer and workspace. Never launch their synthetic components. */
internal object LauncherModuleTiles {
    fun entries(context: Context): List<LauncherApp> = LauncherModuleCatalog.entries.map { entry ->
        LauncherApp(ComponentName(context.packageName, LauncherModuleCatalog.shortcutClass(context.packageName, entry)),
            entry.label, entry)
    }

    fun resolve(packageName: String, component: ComponentName): ModuleEntry? =
        LauncherModuleCatalog.resolveShortcut(packageName, component.packageName, component.className)

    fun searchTerms(app: LauncherApp): String = app.module?.let {
        "Sentinela ${it.id} ${it.label} ${it.description} ${it.group.label}"
    } ?: app.component.packageName

    fun icon(entry: ModuleEntry): Int = when (entry) {
        is ModuleEntry.Native -> when (entry.module) {
            NativeModule.ENERGY -> android.R.drawable.ic_lock_idle_charging
            NativeModule.AL_SYSTEMS -> android.R.drawable.ic_menu_share
        }
        is ModuleEntry.Flutter -> when (entry.module) {
            LauncherModule.MAPS -> android.R.drawable.ic_dialog_map
            LauncherModule.TRIPS -> android.R.drawable.ic_menu_directions
            LauncherModule.CAMERAS -> android.R.drawable.ic_menu_camera
            LauncherModule.HISTORY -> android.R.drawable.ic_menu_recent_history
            LauncherModule.DEVICE -> android.R.drawable.ic_menu_info_details
            LauncherModule.SETTINGS -> android.R.drawable.ic_menu_preferences
            LauncherModule.HEALTH -> android.R.drawable.ic_menu_myplaces
            LauncherModule.APPEARANCE -> android.R.drawable.ic_menu_gallery
            LauncherModule.BACKUP -> android.R.drawable.ic_menu_save
            LauncherModule.DIAGNOSTICS -> android.R.drawable.ic_dialog_alert
            LauncherModule.UPDATES -> android.R.drawable.ic_popup_sync
            LauncherModule.MONITOR -> android.R.drawable.ic_menu_view
            LauncherModule.CLOCK -> android.R.drawable.ic_menu_recent_history
            LauncherModule.GALLERY -> android.R.drawable.ic_menu_gallery
            LauncherModule.STATISTICS -> android.R.drawable.ic_menu_sort_by_size
        }
    }
}

internal object LauncherApps {
    // Consulta apenas atividades iniciáveis do perfil atual; não usa QUERY_ALL_PACKAGES.
    fun load(context: Context): List<LauncherApp> {
        val pm = context.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val collator = Collator.getInstance()
        val installed = mutableMapOf<String, Long>()
        return pm.queryIntentActivities(query, 0).mapNotNull { resolved ->
            val info = resolved.activityInfo ?: return@mapNotNull null
            if (info.packageName == context.packageName) return@mapNotNull null
            runCatching {
                LauncherApp(ComponentName(info.packageName, info.name),
                    resolved.loadLabel(pm).toString(), firstInstalledAt = installed.getOrPut(info.packageName) {
                        runCatching { pm.getPackageInfo(info.packageName, 0).firstInstallTime }.getOrDefault(0L)
                    })
            }.getOrNull()
        }.plus(LauncherApp(ComponentName(context, MainActivity::class.java), "Sentinela"))
            .plus(LauncherApp(ComponentName(context, LauncherActivity::class.java), "Configurações do launcher"))
            .distinctBy { it.component }.sortedWith { a, b -> collator.compare(a.label, b.label) }
    }

    fun defaultDock(context: Context, apps: List<LauncherApp>): List<ComponentName> {
        val pm = context.packageManager
        val intents = listOf(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:")),
            Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:")),
            Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://example.com")),
            Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE))
        return intents.mapNotNull { intent ->
            val info = runCatching { pm.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo }.getOrNull()
            val match = info?.let { resolved ->
                apps.firstOrNull { it.component == ComponentName(resolved.packageName, resolved.name) }
                    ?: apps.filter { it.component.packageName == resolved.packageName }.singleOrNull()
            }
            match?.component ?: runCatching {
                val packages = pm.queryIntentActivities(intent, 0).mapNotNull { it.activityInfo?.packageName }.distinct()
                apps.filter { it.component.packageName in packages }.distinctBy { it.component.packageName }.singleOrNull()?.component
            }.getOrNull()
        }.filter { it.packageName != context.packageName }.distinct().take(LauncherDock.MAX_DOCK)
    }

    // Use the platform launcher service for activities in the current profile.
    // Never retry a denied/failed service launch with a different intent.
    fun start(context: Context, app: LauncherApp) {
        require(app.module == null) { "Módulo interno não é aplicativo Android" }
        val service = context.getSystemService(android.content.pm.LauncherApps::class.java)
        if (service != null) {
            alsistemas.uaisentinela.AppDiagnostics.launcherStage("externalLaunchService")
            service.startMainActivity(app.component, android.os.Process.myUserHandle(), null, null)
        } else {
            alsistemas.uaisentinela.AppDiagnostics.launcherStage("externalLaunchFallback")
            context.startActivity(Intent.makeMainActivity(app.component))
        }
    }
}
