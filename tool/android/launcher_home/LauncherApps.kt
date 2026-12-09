package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import java.text.Collator
import alsistemas.uaisentinela.MainActivity
import alsistemas.uaisentinela.R

internal data class LauncherApp(val component: ComponentName, val label: String, val module: ModuleEntry? = null, val firstInstalledAt: Long = 0L, val folder: LauncherFolder? = null)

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
            NativeModule.ENERGY -> R.drawable.ic_module_energy
            NativeModule.AL_SYSTEMS -> R.drawable.ic_module_al_systems
        }
        is ModuleEntry.Flutter -> when (entry.module) {
            LauncherModule.MAPS -> R.drawable.ic_module_maps
            LauncherModule.TRIPS -> R.drawable.ic_module_trips
            LauncherModule.CAMERAS -> R.drawable.ic_module_cameras
            LauncherModule.HISTORY -> R.drawable.ic_module_history
            LauncherModule.DEVICE -> R.drawable.ic_module_device
            LauncherModule.SETTINGS -> R.drawable.ic_module_settings
            LauncherModule.HEALTH -> R.drawable.ic_module_health
            LauncherModule.APPEARANCE -> R.drawable.ic_module_appearance
            LauncherModule.BACKUP -> R.drawable.ic_module_backup
            LauncherModule.DIAGNOSTICS -> R.drawable.ic_module_diagnostics
            LauncherModule.UPDATES -> R.drawable.ic_module_updates
            LauncherModule.MONITOR -> R.drawable.ic_module_monitor
            LauncherModule.CLOCK -> R.drawable.ic_module_clock
            LauncherModule.GALLERY -> R.drawable.ic_module_gallery
            LauncherModule.STATISTICS -> R.drawable.ic_module_statistics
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
            LauncherInteractionTrace.record(LauncherInteractionHistory.Event.OPEN_SERVICE)
            alsistemas.uaisentinela.AppDiagnostics.launcherStage("externalLaunchService")
            service.startMainActivity(app.component, android.os.Process.myUserHandle(), null, null)
        } else {
            LauncherInteractionTrace.record(LauncherInteractionHistory.Event.OPEN_DIRECT)
            alsistemas.uaisentinela.AppDiagnostics.launcherStage("externalLaunchFallback")
            context.startActivity(Intent.makeMainActivity(app.component))
        }
    }
}
