package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import alsistemas.uaisentinela.AppDiagnostics
import org.json.JSONObject
import java.util.concurrent.Executors

/** Local report uses an allowlist instead of exposing the full monitoring/Flutter report. */
internal class LauncherDiagnostics(private val activity: Activity) {
    companion object { private const val EXPORT = 43201 }
    private val worker = Executors.newSingleThreadExecutor()
    private var closed = false
    private var showing = false
    private var displayGeneration = 0L
    private var dialog: AlertDialog? = null
    private var role: Boolean? = null
    private var resolvedSelf = false
    private var resolvedKnown = false
    fun onPause() {
        displayGeneration++
        showing = false
        dialog?.dismiss()
        dialog = null
    }
    fun close() { closed = true; onPause(); worker.shutdown() }
    private fun live() = !closed && !activity.isFinishing && !activity.isDestroyed
    private fun toast(text: String) { if (live()) Toast.makeText(activity, text, Toast.LENGTH_LONG).show() }
    fun show(roleHeld: Boolean?, isDefault: Boolean, known: Boolean, settings: () -> Unit) {
        if (!live() || showing) return
        role = roleHeld; resolvedSelf = isDefault; resolvedKnown = known
        showing = true
        val ticket = ++displayGeneration
        report { text ->
            if (!live() || ticket != displayGeneration) return@report
            val ui = LauncherSettingsUi(activity, LauncherDesign.read(activity))
            val label = TextView(ui.context).apply {
                setTextColor(ui.design.text)
                this.text = text; textSize = 13f; setTextIsSelectable(true)
                val pad = LauncherDesign.dp(activity, 16); setPadding(pad, pad, pad, pad)
            }
            AlertDialog.Builder(ui.context).setTitle("Diagnóstico da tela inicial")
                .setView(ScrollView(ui.context).apply { addView(label) })
                .setPositiveButton("Exportar TXT") { _, _ -> pick() }
                .setNeutralButton("Ajustes de início") { _, _ -> settings() }
                .setNegativeButton("Fechar", null).create().also {
                    dialog = it
                    it.setOnDismissListener {
                        if (ticket == displayGeneration) { showing = false; dialog = null }
                    }
                    it.show(); ui.style(it)
                }
        }
    }
    private fun pick() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, "UaiSentinela-diagnostico-launcher.txt")
        }
        runCatching { activity.startActivityForResult(intent, EXPORT) }
            .onFailure { toast("Seletor de documentos indisponível") }
    }
    fun onResult(request: Int, result: Int, data: Intent?): Boolean {
        if (request != EXPORT) return false
        val uri = data?.data
        if (result == Activity.RESULT_OK && uri != null && live()) report { text ->
            if (!live()) return@report
            val resolver = activity.applicationContext.contentResolver
            worker.execute {
                val ok = runCatching {
                    requireNotNull(resolver.openOutputStream(uri, "wt")).use { it.write(text.toByteArray(Charsets.UTF_8)) }
                }.isSuccess
                activity.runOnUiThread { toast(if (ok) "Relatório TXT salvo" else "Não foi possível salvar o relatório") }
            }
        }
        return true
    }
    private fun report(callback: (String) -> Unit) {
        // Refresh role after document-picker recreation; don't export a package/component name.
        val currentRole = runCatching { activity.getSystemService(android.app.role.RoleManager::class.java)?.isRoleHeld(android.app.role.RoleManager.ROLE_HOME) }.getOrNull()
        val currentHome = runCatching {
            activity.packageManager.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo
        }.getOrNull()
        val version = runCatching { activity.packageManager.getPackageInfo(activity.packageName, 0) }.getOrNull()
        val header = "Uai Sentinela — diagnóstico local\nVersão: ${version?.versionName ?: "?"}+${version?.longVersionCode ?: -1}\n" +
            "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n" +
            "Activity HOME: raiz da tarefa=${activity.isTaskRoot}, foco=${activity.hasWindowFocus()}\n" +
            "Papel HOME: ${currentRole ?: role ?: "indisponível"}\n" +
            "HOME resolvido: ${if (currentHome != null) (currentHome.packageName == activity.packageName && currentHome.name == LauncherActivity::class.java.name).toString() else if (resolvedKnown) "$resolvedSelf (última consulta)" else "indisponível"}\n"
        val interactions = LauncherInteractionTrace.snapshot()
        AppDiagnostics.report { raw ->
            if (!live()) return@report
            worker.execute {
                val text = runCatching { header + interactions + format(JSONObject(raw)) }
                    .getOrDefault(header + interactions + "\nHistórico indisponível. Tente novamente.")
                activity.runOnUiThread { if (live()) callback(text) }
            }
        }
    }
    private fun format(root: JSONObject): String = buildString {
        fun fields(obj: JSONObject?, keys: List<String>) {
            if (obj == null) return
            keys.forEach { key -> if (obj.has(key)) append("$key: ${obj.optString(key)}\n") }
        }
        val activityKeys = listOf("launcherStage", "launcherStageAt", "activities")
        val exitKeys = listOf("at", "reason", "status", "importance", "pssKiB", "rssKiB", "classification", "anrMethodsPartial")
        fun session(obj: JSONObject?) {
            if (obj == null) return
            fields(obj, listOf("version", "build", "android", "sdk", "startedAt", "updatedAt") + activityKeys)
            val samples = obj.optJSONArray("samples")
            fields(samples?.let { it.optJSONObject(it.length() - 1) }, listOf("at", "javaHeapBytes", "javaHeapMaxBytes", "nativeHeapBytes", "processPssKiB", "availableRamBytes", "totalRamBytes", "lowMemory"))
            val events = obj.optJSONArray("events") ?: return
            for (i in maxOf(0, events.length() - 40) until events.length()) {
                val e = events.optJSONObject(i) ?: continue
                if (e.optString("source") in listOf("launcher", "launcher-error", "launcher-lifecycle")) {
                    append("${e.optLong("at")} ${e.optString("source")}: ${e.optString("detail").take(2400)}\n")
                }
            }
        }
        fields(root, listOf("recoveryReady", "recoveryError", "recoveryBlocked", "persistenceOk") + activityKeys)
        append("\nSESSÃO ATUAL (memória do processo compartilhado)\n")
        session(root.optJSONObject("currentSession"))
        append("\nÚLTIMA SAÍDA DO ANDROID (não implica crash)\n")
        fields(root.optJSONObject("lastExit"), exitKeys)
        append("\nSESSÃO ANTERIOR\n")
        session(root.optJSONObject("previousSession"))
        val incidents = root.optJSONArray("pendingIncidents")
        append("\nINCIDENTES NÃO RECONHECIDOS: ${incidents?.length() ?: 0}\n")
        if (incidents != null) for (i in 0 until incidents.length()) {
            val incident = incidents.optJSONObject(i) ?: continue
            append("\nIncidente ${i + 1}\n")
            fields(incident, listOf("reason", "severity", "sourceVersion", "sourceBuild", "detectedAt"))
            fields(incident.optJSONObject("fatal"), activityKeys + listOf("at", "trace"))
            fields(incident.optJSONObject("lastExit"), exitKeys)
            session(incident.optJSONObject("session"))
        }
        append("\nO relatório só observa o processo do Sentinela; não confirma a saída de aplicativos externos.\nSem mensagens de exceção, credenciais, lista de apps, telemetria de rede ou dados de monitoramento.\n")
    }
}
