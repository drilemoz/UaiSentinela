package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.Toast
import java.util.concurrent.Executor

/** Owns icon editing, pending document selection and stale asynchronous result protection. */
internal class LauncherIconEditor(
    private val activity: Activity,
    private val handler: Handler,
    private val worker: Executor,
    private val design: () -> LauncherDesign,
    private val apps: () -> List<LauncherApp>,
    private val label: (LauncherApp) -> String,
    private val previewPixels: () -> Int,
    private val backupRevision: () -> Long,
    private val onIconChanged: () -> Unit
) {
    private val iconOverrides = LauncherIconOverrides(activity)
    private var pendingIconImage: ComponentName? = null
    private var iconEditGeneration = 0

    fun restoreState(state: Bundle?) {
        pendingIconImage = state?.getString("pendingIconImage")?.takeIf(LauncherBackupPolicy::component)?.let(ComponentName::unflattenFromString)
    }

    fun saveState(outState: Bundle) {
        pendingIconImage?.let { outState.putString("pendingIconImage", it.flattenToString()) }
    }

    fun invalidate() {
        iconEditGeneration++
        pendingIconImage = null
    }

    fun onResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != LauncherIconOverridePolicy.REQUEST_IMAGE) return false
        run {
            val target = pendingIconImage
            pendingIconImage = null
            val uri = if (resultCode == Activity.RESULT_OK) data?.data else null
            if (target != null && uri != null && uri.scheme == "content") {
                val ticket = ++iconEditGeneration
                worker.execute {
                    val bytes = runCatching { iconOverrides.decode(uri) }.getOrNull()
                    handler.post {
                        if (!activity.isDestroyed && !activity.isFinishing && ticket == iconEditGeneration && backupRevision() == LauncherBackupStore.revision) {
                            if (bytes != null && iconTargetAvailable(target) && iconOverrides.install(target, bytes)) iconChanged()
                            else Toast.makeText(activity, "Não foi possível importar a imagem", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
        return true
    }

    private fun iconTargetAvailable(target: ComponentName): Boolean =
        LauncherBackupPolicy.component(target.flattenToString()) &&
            (LauncherModuleTiles.resolve(activity.packageName, target) != null ||
                runCatching { activity.packageManager.getActivityInfo(target, 0); true }.getOrDefault(false))

    private fun iconChanged() {
        onIconChanged()
        Toast.makeText(activity, "Ícone atualizado no launcher", Toast.LENGTH_SHORT).show()
    }

    private fun saveIconChoice(target: ComponentName, value: String?) {
        iconEditGeneration++
        if (iconTargetAvailable(target) && iconOverrides.set(target, value)) iconChanged()
        else Toast.makeText(activity, "Ícone ou aplicativo indisponível", Toast.LENGTH_SHORT).show()
    }

    private fun choosePackIcon(target: ComponentName) {
        val ui = LauncherSettingsUi(activity, design())
        val packs = LauncherIconPack.installed(activity)
        if (packs.isEmpty()) { ui.help("Pacotes de ícones", "Nenhum pacote compatível instalado."); return }
        ui.choices("Escolher pacote de ícones", packs.map { it.second }) { index ->
            val pack = packs[index].first
            ui.choices("Ícone do pacote", listOf("Ícone correspondente a este atalho", "Ícone de outro aplicativo")) { option ->
                fun select(source: ComponentName) {
                    val ticket = ++iconEditGeneration
                    val previewPixels = previewPixels()
                    worker.execute {
                        val exists = runCatching { LauncherIconPack(activity.applicationContext, pack).drawable(source, previewPixels) != null }.getOrDefault(false)
                        handler.post {
                            if (!activity.isDestroyed && !activity.isFinishing && ticket == iconEditGeneration && backupRevision() == LauncherBackupStore.revision) {
                                if (exists) saveIconChoice(target, "pack:$pack:${source.flattenToString()}")
                                else Toast.makeText(activity, "O pacote não contém um ícone para esse aplicativo", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                if (option == 0) select(target)
                else LauncherAppNamesDialog.show(activity, design(), apps(), "Escolher aplicativo de referência", originalIcons = true) { select(it.component) }
            }
        }
    }

    fun customizeIcon(app: LauncherApp) {
        val target = app.component
        if (!iconTargetAvailable(target)) return
        iconEditGeneration++
        val ui = LauncherSettingsUi(activity, design())
        val current = iconOverrides.get(target)
        val description = when (current?.substringBefore(':')) {
            "original" -> if (app.module != null) "Original do módulo" else "Original do Android"
            "app" -> "Ícone de outro aplicativo"
            "pack" -> "Pacote individual"
            "image" -> "Imagem pessoal"
            else -> "Padrão do launcher"
        }
        ui.choices("Ícone de ${label(app)} · $description", listOf("Usar imagem do aparelho", "Escolher ícone de outro aplicativo", "Escolher pacote instalado", (if (app.module != null) "Usar ícone original do módulo" else "Usar ícone original do Android"), "Restaurar padrão do launcher")) { option ->
            when (option) {
                0 -> {
                    pendingIconImage = target
                    try {
                        activity.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), LauncherIconOverridePolicy.REQUEST_IMAGE)
                    } catch (error: Exception) {
                        pendingIconImage = null
                        Toast.makeText(activity, "Seletor de imagens indisponível", Toast.LENGTH_SHORT).show()
                    }
                }
                1 -> LauncherAppNamesDialog.show(activity, design(), apps() + LauncherModuleTiles.entries(activity), "Escolher ícone original", originalIcons = true) { source ->
                    saveIconChoice(target, "app:${source.component.flattenToString()}")
                }
                2 -> choosePackIcon(target)
                3 -> saveIconChoice(target, "original")
                4 -> saveIconChoice(target, null)
            }
        }
    }

}
