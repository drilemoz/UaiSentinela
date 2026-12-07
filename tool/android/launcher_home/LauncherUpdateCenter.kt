package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.AppDiagnostics
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.Button
import android.widget.ScrollView
import android.widget.Toast
import alsistemas.uaisentinela.UaiSentinelaUpdateInstaller
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Activity-scoped UI; no service, Flutter engine or automatic download/install. */
internal class LauncherUpdateCenter(private val activity: Activity) {
    companion object {
        private var lastAutomaticCheck: Long? = null
        private var announcedTag: String? = null
        private val busyFile = AtomicBoolean(false)
    }
    private val worker = Executors.newSingleThreadExecutor()
    @Volatile private var closed = false
    @Volatile private var cancelled = false
    private var foreground = false
    private var busy = false
    private var ready = false
    private var latest: LauncherRelease? = null
    private var message = "Verifique se há uma versão mais recente."
    private var progress = 0
    private var dialog: AlertDialog? = null
    private var status: TextView? = null
    private var bar: ProgressBar? = null
    private var checkButton: Button? = null
    private var downloadButton: Button? = null
    private var installButton: Button? = null
    private var cancelButton: Button? = null
    private var downloading = false
    private val installed: LauncherUpdatePolicy.Version by lazy {
        @Suppress("DEPRECATION")
        val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
        LauncherUpdatePolicy.version("${info.versionName}+${info.longVersionCode}")
            ?: error("Versão instalada inválida")
    }
    fun onResume() {
        foreground = true
        val now = SystemClock.elapsedRealtime()
        if (!busy && !ready && (lastAutomaticCheck?.let { now - it >= 60_000 } != false)) {
            lastAutomaticCheck = now
            checkRelease(automatic = true)
        }
    }
    fun onPause() { foreground = false }
    fun destroy() {
        closed = true; cancelled = true
        dialog?.dismiss(); worker.shutdown()
    }
    private fun ui(action: () -> Unit) {
        activity.runOnUiThread { if (!closed && !activity.isDestroyed) action() }
    }
    fun show() {
        if (closed || dialog?.isShowing == true) return
        val content = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val pad = LauncherDesign.dp(activity, 16)
            setPadding(pad, pad, pad, pad)
        }
        status = TextView(activity).also { it.textSize = 15f; content.addView(it) }
        bar = ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal).also { it.max = 100; content.addView(it) }
        fun action(label: String, callback: () -> Unit) = Button(activity).apply {
            text = label; isAllCaps = false; setOnClickListener { callback() }; content.addView(this)
        }
        checkButton = action("Verificar atualizações") { checkRelease(false) }
        downloadButton = action("Baixar atualização") { download() }
        cancelButton = action("Cancelar download") { cancelled = true; message = "Cancelando…"; render() }
        installButton = action("Instalar atualização") { install() }
        action("Abrir Releases no GitHub") {
            runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/${LauncherUpdatePolicy.repository}/releases"))) }
                .onFailure { Toast.makeText(activity, "Navegador indisponível", Toast.LENGTH_SHORT).show() }
        }
        dialog = AlertDialog.Builder(activity).setTitle("Atualizações")
            .setView(ScrollView(activity).apply { addView(content) })
            .setNegativeButton("Fechar", null).create().also { panel ->
                panel.setOnDismissListener { dialog = null; status = null; bar = null; checkButton = null; downloadButton = null; installButton = null; cancelButton = null }
                panel.show()
            }
        render()
    }
    private fun render() {
        val version = runCatching { installed }.getOrNull()
        val release = latest
        status?.text = buildString {
            append("Instalada: ${version?.name ?: "?"} +${version?.build ?: "?"}\n\n$message")
            if (release != null) {
                append("\n\nDisponível: ${release.version.name} +${release.version.build}")
                release.asset?.let { append("\n${it.name}\n${it.size / (1024 * 1024)} MiB · SHA-256 disponível") }
                    ?: append("\nSem APK compatível com digest verificável.")
                if (release.notes.isNotBlank()) append("\n\n${release.notes}")
            }
        }
        bar?.progress = progress
        bar?.visibility = if (downloading || ready) android.view.View.VISIBLE else android.view.View.GONE
        checkButton?.isEnabled = !busy
        downloadButton?.isEnabled = !busy && !ready && latest?.asset != null
        cancelButton?.isEnabled = downloading && !cancelled
        installButton?.isEnabled = !busy && ready
    }
    private fun checkRelease(automatic: Boolean) {
        if (closed || busy) return
        busy = true; ready = false; latest = null; progress = 0
        message = "Consultando GitHub…"; render()
        worker.execute {
            val result = runCatching { LauncherUpdateClient.check(installed, Build.SUPPORTED_ABIS.toList()) }
            ui {
                busy = false
                result.onSuccess { release ->
                    latest = release
                    message = if (release == null) "Você está na versão atual." else "Nova versão encontrada. O download é manual."
                    if (automatic && foreground && release != null && announcedTag != release.tag) {
                        announcedTag = release.tag
                        Toast.makeText(activity, "Atualização disponível: ${release.version.name}", Toast.LENGTH_LONG).show()
                    }
                }.onFailure { AppDiagnostics.launcherFailure("updateCheck", it); message = "Não foi possível consultar o GitHub. ${it.message.orEmpty().take(160)}" }
                render()
            }
        }
    }
    private fun download() {
        val release = latest ?: return
        val asset = release.asset ?: return
        if (closed || busy || ready || !busyFile.compareAndSet(false, true)) return
        busy = true; downloading = true; cancelled = false; progress = 0
        message = "Baixando APK…"; render()
        worker.execute {
            var last = -1
            val result = try {
                runCatching { LauncherUpdateClient.download(release, activity.cacheDir, { cancelled || closed }) { bytes ->
                    val percent = (bytes * 100 / asset.size).toInt()
                    if (percent != last) { last = percent; ui { progress = percent; render() } }
                } }
            } finally { busyFile.set(false) }
            ui {
                busy = false; downloading = false
                ready = result.isSuccess && !cancelled
                message = if (ready) "APK baixado e SHA-256 confirmado. Instale quando desejar."
                    else if (cancelled) "Download cancelado. Faça uma nova tentativa."
                    else "Download rejeitado. Confira conexão, espaço disponível e integridade do APK."
                render()
            }
        }
    }
    private fun install() {
        val release = latest ?: return
        val asset = release.asset ?: return
        if (closed || busy || !ready || !foreground) return
        if (!busyFile.compareAndSet(false, true)) return
        busy = true; message = "Validando pacote, versão e assinatura…"; render()
        worker.execute {
            val result = runCatching { UaiSentinelaUpdateInstaller.verifyLauncher(activity, release.version.build, asset.sha256) }
            activity.runOnUiThread {
                try {
                    if (!closed && !activity.isDestroyed) {
                        busy = false
                        result.onSuccess { apk ->
                            if (foreground) {
                                message = runCatching { UaiSentinelaUpdateInstaller.openInstaller(activity, apk) }.fold(
                                    { if (it == "permission_required") "Autorize a instalação nos Ajustes e toque em Instalar novamente." else "Confirme no instalador do Android." },
                                    { "Não foi possível abrir o instalador: ${it.message.orEmpty().take(160)}" })
                            } else message = "Volte à tela inicial e toque em Instalar novamente."
                        }.onFailure { ready = false; message = "Instalação bloqueada: ${it.message.orEmpty().take(160)}" }
                        render()
                    }
                } finally { busyFile.set(false) }
            }
        }
    }
}
