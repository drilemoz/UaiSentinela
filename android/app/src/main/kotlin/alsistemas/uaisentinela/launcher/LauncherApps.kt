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
            .distinctBy { it.component }.sortedWith { a, b -> collator.compare(a.label, b.label) }
    }

    fun intent(app: LauncherApp) = Intent.makeMainActivity(app.component)
}
