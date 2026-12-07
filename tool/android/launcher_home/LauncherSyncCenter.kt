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

/** User-initiated pairing and capability checks; no telemetry or background work. */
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
        val invite = EditText(activity).apply {
            hint = "Convite de uso único do painel"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
            importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO
            isSaveEnabled = false
        }
        val pair = Button(activity).apply { text = "Autorizar pareamento" }
        val checkServer = Button(activity).apply { text = "Verificar conexão autenticada" }
        val forget = Button(activity).apply { text = "Esquecer vínculo local" }
        var status = "Nenhuma consulta nesta abertura."
        var running = false
        val layout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val padding = LauncherDesign.dp(activity, 12)
            setPadding(padding, 0, padding, padding)
            addView(content)
            addView(serverInput)
            addView(save)
            addView(clear)
            addView(invite)
            addView(pair)
            addView(checkServer)
            addView(forget)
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
                val link = runCatching { LauncherSyncClient.read(activity) }
                appendLine("Sincronização: desativada (sem envio de relatórios)")
                appendLine(when {
                    link.isFailure -> "Vínculo: credencial local indisponível"
                    link.getOrNull() == null -> "Vínculo: não pareado"
                    link.getOrNull()?.origin != server.getOrNull() -> "Vínculo: endereço divergente"
                    else -> "Vínculo salvo · ID ${link.getOrNull()?.deviceId} · validade ${link.getOrNull()?.expiresAt}"
                })
                appendLine(status)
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
                append("O pareamento só envia o convite e o consentimento ao endereço salvo. A consulta autenticada não transmite telemetria. Não há coleta automática, localização ou execução remota.")
            }
            val link = runCatching { LauncherSyncClient.read(activity) }
            val origin = runCatching { serverOrigin() }.getOrNull()
            val linked = link.getOrNull()
            save.isEnabled = !running && link.isSuccess && linked == null
            clear.isEnabled = save.isEnabled
            serverInput.isEnabled = save.isEnabled
            invite.isEnabled = !running && origin != null && link.isSuccess && linked == null
            pair.isEnabled = invite.isEnabled
            checkServer.isEnabled = !running && origin != null && linked?.origin == origin
            forget.isEnabled = !running && (linked != null || link.isFailure)
            sheet.getButton(AlertDialog.BUTTON_NEGATIVE)?.isEnabled = !running && result.isSuccess && data == null
        }
        dialog = sheet
        sheet.setOnDismissListener { if (dialog === sheet) dialog = null }
        sheet.show()
        sheet.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { render() }
        fun execute(action: () -> String) {
            if (!LauncherSyncClient.begin()) {
                Toast.makeText(activity, "Outra operação em andamento", Toast.LENGTH_SHORT).show()
                return
            }
            running = true
            status = "Consultando servidor…"
            render()
            Thread {
                val message = try { action() } catch (e: LauncherSyncClient.HttpFailure) {
                    "Servidor respondeu HTTP ${e.status}; confira o convite ou vínculo."
                } catch (_: Exception) {
                    "Operação não confirmada. Se o convite foi consumido, revogue no painel e gere outro."
                } finally { LauncherSyncClient.end() }
                activity.runOnUiThread {
                    running = false
                    if (dialog === sheet && sheet.isShowing && !activity.isDestroyed) {
                        status = message
                        render()
                    }
                }
            }.start()
        }
        pair.setOnClickListener {
            val origin = runCatching { serverOrigin() }.getOrNull() ?: return@setOnClickListener
            val code = invite.text.toString().trim()
            if (!LauncherSyncClient.validCode(code)) {
                invite.error = "Convite inválido"
                return@setOnClickListener
            }
            AlertDialog.Builder(activity).setTitle("Autorizar vínculo?")
                .setMessage("Enviar o convite ao servidor $origin e guardar uma credencial deste aparelho? Nenhum dado de monitoramento será enviado.")
                .setNegativeButton("Cancelar", null).setPositiveButton("Autorizar") { _, _ ->
                    invite.text.clear()
                    execute { check(serverOrigin() == origin); LauncherSyncClient.pair(activity.applicationContext, origin, code); "Pareamento aceito pelo servidor." }
                }.show()
        }
        checkServer.setOnClickListener {
            val origin = runCatching { serverOrigin() }.getOrNull() ?: return@setOnClickListener
            execute { val count = LauncherSyncClient.capabilities(activity.applicationContext, origin); "Conexão autenticada confirmada · protocolo 1 · $count extensões anunciadas." }
        }
        forget.setOnClickListener {
            AlertDialog.Builder(activity).setTitle("Esquecer vínculo local?")
                .setMessage("Revogue também o vínculo no painel AL Sistemas. Remover a credencial daqui não revoga a credencial no servidor.")
                .setNegativeButton("Cancelar", null).setPositiveButton("Esquecer") { _, _ ->
                    if (LauncherSyncClient.begin()) {
                        try { status = if (runCatching { LauncherSyncClient.forget(activity) }.isSuccess) "Credencial local removida." else "Não foi possível remover a credencial." }
                        finally { LauncherSyncClient.end() }
                        render()
                    }
                }.show()
        }
        save.setOnClickListener {
            if (!LauncherSyncClient.begin()) return@setOnClickListener
            try {
            if (runCatching { LauncherSyncClient.read(activity) }.getOrElse { return@setOnClickListener } != null) return@setOnClickListener
            val value = serverInput.text.toString()
            if (value.isBlank() || LauncherSyncPolicy.serverOrigin(value) == null) {
                serverInput.error = "Informe somente o endereço HTTPS, sem caminhos, chaves ou credenciais."
            } else if (runCatching { saveServer(value) }.isSuccess) {
                serverInput.setText(serverOrigin().orEmpty())
                render()
                Toast.makeText(activity, "Endereço salvo localmente", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(activity, "Não foi possível salvar o endereço", Toast.LENGTH_SHORT).show()
            } finally { LauncherSyncClient.end() }
        }
        clear.setOnClickListener {
            if (!LauncherSyncClient.begin()) return@setOnClickListener
            try {
            if (runCatching { LauncherSyncClient.read(activity) }.getOrElse { return@setOnClickListener } != null) return@setOnClickListener
            if (runCatching { saveServer("") }.isSuccess) {
                serverInput.setText("")
                render()
            } else Toast.makeText(activity, "Não foi possível remover o endereço", Toast.LENGTH_SHORT).show()
            } finally { LauncherSyncClient.end() }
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
