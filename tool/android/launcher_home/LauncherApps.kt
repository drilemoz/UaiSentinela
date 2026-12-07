package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import java.text.Collator
import alsistemas.uaisentinela.MainActivity

internal data class LauncherApp(val component: ComponentName, val label: String)

internal object LauncherApps {
    // Consulta apenas atividades iniciáveis do perfil atual; não usa QUERY_ALL_PACKAGES.
    fun load(context: Context): List<LauncherApp> {
        val pm = context.packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val collator = Collator.getInstance()
        return pm.queryIntentActivities(query, 0).mapNotNull { resolved ->
            val info = resolved.activityInfo ?: return@mapNotNull null
            if (info.packageName == context.packageName) return@mapNotNull null
            runCatching {
                LauncherApp(ComponentName(info.packageName, info.name),
                    resolved.loadLabel(pm).toString())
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

    fun intent(app: LauncherApp) = Intent.makeMainActivity(app.component)
}
