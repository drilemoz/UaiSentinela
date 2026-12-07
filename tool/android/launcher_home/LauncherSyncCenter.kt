package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.AtomicFile
import android.widget.TextView
import android.widget.ScrollView
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import android.text.InputType
import java.io.File

/** No network I/O, account credentials, background tracking or data upload. */
internal class LauncherSyncCenter(private val activity: Activity) {
    private val identity = AtomicFile(File(activity.noBackupFilesDir, "al-sync-installation-id"))
    private var dialog: AlertDialog? = null
    private val serverFile = AtomicFile(File(activity.noBackupFilesDir, "al-sync-server-origin"))

    private fun serverOrigin(): String? {
        if (!serverFile.baseFile.exists() && !File(serverFile.baseFile.path + ".bak").exists()) return null
        return serverFile.readFully().toString(Charsets.UTF_8).let {
            if (it.isEmpty()) null else checkNotNull(LauncherSyncPolicy.serverOrigin(it))
        }
    }

    private fun saveServer(value: String) {
        val origin = if (value.isBlank()) "" else requireNotNull(LauncherSyncPolicy.serverOrigin(value))
        val stream = serverFile.startWrite()
        try {
            stream.write(origin.toByteArray(Charsets.UTF_8))
            serverFile.finishWrite(stream)
        } catch (e: Exception) {
            serverFile.failWrite(stream)
            throw e
        }
        check(serverOrigin() == origin.ifEmpty { null })
    }

    private fun readId(): String? {
        if (!identity.baseFile.exists() && !File(identity.baseFile.path + ".bak").exists()) return null
        return identity.readFully().toString(Charsets.UTF_8).also {
            check(LauncherSyncPolicy.validId(it)) { "Identidade local inválida" }
        }
    }

    private fun createId(): String {
        readId()?.let { return it }
        val id = LauncherSyncPolicy.newId()
        val stream = identity.startWrite()
        try {
            stream.write(id.toByteArray(Charsets.UTF_8))
            identity.finishWrite(stream)
        } catch (e: Exception) {
            identity.failWrite(stream)
            throw e
        }
        check(readId() == id)
        return id
    }

    private fun network(): LauncherSyncPolicy.Network = runCatching {
        val manager = activity.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return LauncherSyncPolicy.Network.UNKNOWN
        val active = manager.activeNetwork ?: return LauncherSyncPolicy.Network.OFFLINE
        val caps = manager.getNetworkCapabilities(active) ?: return LauncherSyncPolicy.Network.UNKNOWN
        LauncherSyncPolicy.network(true, true, caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
    }.getOrDefault(LauncherSyncPolicy.Network.UNKNOWN)

    @Suppress("DEPRECATION")
    private fun descriptor(id: String): LauncherSyncPolicy.Descriptor {
        val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
        val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        return LauncherSyncPolicy.Descriptor(id, info.versionName.orEmpty(), code)
    }

    fun show() {
        if (dialog?.isShowing == true || activity.isFinishing || activity.isDestroyed) return
        val content = TextView(activity).apply {
            textSize = 15f
            val padding = LauncherDesign.dp(activity, 20)
            setPadding(padding, padding, padding, padding)
            setTextIsSelectable(true)
        }
        val serverInput = EditText(activity).apply {
            hint = "Endereço HTTPS do servidor"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
            setText(runCatching { serverOrigin() }.getOrNull().orEmpty())
        }
        val save = Button(activity).apply { text = "Salvar endereço" }
        val clear = Button(activity).apply { text = "Remover endereço" }
        val layout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val padding = LauncherDesign.dp(activity, 12)
            setPadding(padding, 0, padding, padding)
            addView(content)
            addView(serverInput)
            addView(save)
            addView(clear)
        }
        val scroll = ScrollView(activity).apply { addView(layout) }
        val sheet = AlertDialog.Builder(activity).setTitle("AL Sistemas · Sincronização")
            .setView(scroll).setPositiveButton("Fechar", null)
            .setNeutralButton("Atualizar", null).setNegativeButton("Criar ID", null).create()
        fun render() {
            val result = runCatching { readId()?.let(::descriptor) }
            val data = result.getOrNull()
            content.text = buildString {
                val server = runCatching { serverOrigin() }
                appendLine(when {
                    server.isFailure -> "Servidor: configuração indisponível"
                    server.getOrNull() == null -> "Servidor: não configurado"
                    else -> "Servidor: ${server.getOrNull()} (não verificado)"
                })
                appendLine("Sincronização: desativada")
                appendLine("Rede: ${network().label}")
                appendLine("A rede não confirma acesso ao servidor.")
                appendLine()
                appendLine("Identificação local")
                if (result.isFailure) appendLine("Identidade indisponível; nenhum ID foi substituído.")
                else if (data == null) appendLine("Nenhum ID criado. Use Criar ID para preparar a instalação.")
                else {
                    appendLine("ID: ${data.installationId}")
                    appendLine("Aplicativo: ${data.appId}")
                    appendLine("Versão: ${data.versionName}+${data.versionCode}")
                    appendLine("Esquema local: ${data.schema}")
                }
                appendLine()
                append("Preparação local; sem envio de localização, câmeras, telemetria, arquivos ou credenciais. A API do servidor ainda precisa ser validada.")
            }
            sheet.getButton(AlertDialog.BUTTON_NEGATIVE)?.isEnabled = result.isSuccess && data == null
        }
        dialog = sheet
        sheet.setOnDismissListener { if (dialog === sheet) dialog = null }
        sheet.show()
        sheet.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { render() }
        save.setOnClickListener {
            val value = serverInput.text.toString()
            if (value.isBlank() || LauncherSyncPolicy.serverOrigin(value) == null) {
                serverInput.error = "Informe somente o endereço HTTPS, sem caminhos, chaves ou credenciais."
            } else if (runCatching { saveServer(value) }.isSuccess) {
                serverInput.setText(serverOrigin().orEmpty())
                render()
                Toast.makeText(activity, "Endereço salvo localmente", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(activity, "Não foi possível salvar o endereço", Toast.LENGTH_SHORT).show()
        }
        clear.setOnClickListener {
            if (runCatching { saveServer("") }.isSuccess) {
                serverInput.setText("")
                render()
            } else Toast.makeText(activity, "Não foi possível remover o endereço", Toast.LENGTH_SHORT).show()
        }
        sheet.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
            val created = runCatching { createId() }
            render()
            if (created.isFailure) android.widget.Toast.makeText(activity, "Não foi possível salvar o ID local", android.widget.Toast.LENGTH_SHORT).show()
        }
        render()
    }

    fun close() { dialog?.dismiss(); dialog = null }
}
