package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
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
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.ListView
import android.widget.BaseAdapter
import android.view.ViewGroup
import android.view.Gravity
import android.text.TextWatcher
import android.text.Editable
import android.view.ContextThemeWrapper
import android.view.View
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.ColorStateList
import android.text.InputType
import java.io.File
import org.json.JSONObject

/** User-initiated pairing, capability checks and reports with optional battery, resources and network data; no background work. */
internal class LauncherSyncCenter(private val activity: Activity, private val onClosed: () -> Unit = {}) {
    private val identity = AtomicFile(File(activity.noBackupFilesDir, "al-sync-installation-id"))
    private var dialog: AlertDialog? = null
    private val periodic = LauncherPeriodicSync(activity, ::serverOrigin) { network() == LauncherSyncPolicy.Network.VALIDATED }
    fun resume() = periodic.resume()
    fun pause() = periodic.pause()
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

    /** Local summary only. A saved pairing and validated network do not prove a live server session. */
    fun localStatus(): Map<String, Any?> = runCatching {
        val origin = serverOrigin()
        val link = LauncherSyncClient.read(activity.applicationContext)
        val linked = link != null && link.origin == origin
        val status = LauncherSyncPolicy.linkState(true, origin, link?.origin, link?.expiresAt).label
        val receipt = if (linked && origin != null) LauncherSyncClient.deliveryStatus(activity.applicationContext, origin) else null
        mapOf("status" to status, "network" to network().label,
            "confirmedAt" to receipt?.confirmedAt, "pending" to (receipt?.pendingSequence != null))
    }.getOrElse { mapOf("status" to "Configuração indisponível") }

    /** Read-only summary for the HOME widget. Call off the main thread. */
    fun widgetSummary(): String {
        val local = localStatus()
        val confirmed = LauncherSyncPolicy.confirmedLabel(local["confirmedAt"] as? String)
        return LauncherSyncWidgetText.summary(local["status"] as? String, confirmed, local["pending"] == true)
    }

    fun show(scannedCode: String? = null) {
        if (dialog?.isShowing == true || activity.isFinishing || activity.isDestroyed) return
        val design = LauncherDesign.read(activity)
        val ui = ContextThemeWrapper(activity, if (design.dark) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert)
        fun dp(value: Int) = LauncherDesign.dp(activity, value)
        fun label(value: String, size: Float = 14f, color: Int = design.text) = TextView(ui).apply {
            text = value; textSize = size; setTextColor(color)
            setPadding(0, dp(4), 0, dp(4))
        }
        fun column() = LinearLayout(ui).apply { orientation = LinearLayout.VERTICAL }
        fun card() = column().apply {
            background = design.shape(ui)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        fun addCard(parent: LinearLayout, child: View) {
            parent.addView(child, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
        fun action(value: String, primary: Boolean = false) = Button(ui).apply {
            text = value; textSize = 13f; isAllCaps = false; minimumHeight = dp(48); elevation = 0f; stateListAnimator = null; setPadding(dp(8), dp(4), dp(8), dp(4))
            backgroundTintList = null
            background = design.interactive(ui, if (primary) design.primary else design.raised, 12, !primary)
            val foreground = if (primary) (if (design.dark) Color.BLACK else Color.WHITE) else design.text
            setTextColor(ColorStateList(arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()), intArrayOf(design.muted, foreground)))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
        }
        fun row(vararg views: View) = LinearLayout(ui).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            views.forEachIndexed { index, view ->
                addView(view, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    if (index > 0) marginStart = dp(8)
                })
            }
        }
        fun styleDialog(d: AlertDialog) {
            d.window?.setBackgroundDrawable(design.shape(ui, design.surface, 20, false))
            for (which in listOf(AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL)) {
                d.getButton(which)?.apply { isAllCaps = false; setTextColor(design.primary); minimumHeight = dp(48) }
            }
        }
        fun AlertDialog.Builder.showStyled(): AlertDialog = create().also { d -> d.show(); styleDialog(d) }
        fun info(title: String, message: String) = action("?").apply {
            contentDescription = "Ajuda: $title"
            setOnClickListener { AlertDialog.Builder(ui).setTitle(title).setMessage(message).setPositiveButton("Entendi", null).showStyled() }
        }
        fun section(title: String, helpButton: View) = LinearLayout(ui).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(label(title, 16f).apply { setTypeface(null, Typeface.BOLD) }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(helpButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        }
        fun choices(names: Array<String>, descriptions: Array<String>, picks: BooleanArray): ScrollView {
            val list = column().apply { setPadding(dp(16), dp(4), dp(16), dp(4)) }
            names.forEachIndexed { index, name ->
                val check = CheckBox(ui).apply {
                    text = name; textSize = 14f; setTextColor(design.text); isChecked = picks[index]
                    minimumHeight = dp(44); buttonTintList = ColorStateList.valueOf(design.primary)
                    setOnCheckedChangeListener { _, value -> picks[index] = value }
                }
                list.addView(check)
                list.addView(label(descriptions[index], 12f, design.muted).apply { setPadding(dp(36), 0, 0, dp(8)) })
            }
            return ScrollView(ui).apply { addView(list) }
        }
        fun field(hintText: String, secret: Boolean = false) = EditText(ui).apply {
            hint = hintText; textSize = 14f; setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or (if (secret) InputType.TYPE_TEXT_VARIATION_PASSWORD else InputType.TYPE_TEXT_VARIATION_URI)
            setTextColor(design.text); setHintTextColor(design.muted)
            backgroundTintList = null
            background = design.shape(ui, design.raised, 12)
            setPadding(dp(12), dp(12), dp(12), dp(12)); minimumHeight = dp(48)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) }
        }
        val content = label("", 14f)
        val connection = label("", 18f).apply { setTypeface(null, Typeface.BOLD) }
        val serverInput = field("Endereço HTTPS do servidor").apply {
            setText(runCatching { serverOrigin() }.getOrNull() ?: LauncherSyncPolicy.DEFAULT_ORIGIN)
        }
        val save = action("Salvar endereço")
        val clear = action("Remover endereço")
        val invite = field("Cole o convite do painel", true).apply {
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO; isSaveEnabled = false
            if (scannedCode != null && LauncherSyncClient.validCode(scannedCode)) setText(scannedCode)
        }
        val scanQr = action("Ler QR Code")
        val pasteInvite = action("Colar código")
        val clearInvite = action("Limpar código")
        val pair = action("Conectar ao AL Sistemas", true)
        val openPanel = action("1. Abrir painel e gerar convite")
        val checkServer = action("Verificar")
        val sendReport = action("Escolher dados")
        val diagnose = action("Diagnóstico")
        val syncNow = action("Sincronizar agora", true)
        val lastSync = label("", 13f, design.muted)
        val periodicSummary = label("", 13f, design.muted)
        val configurePeriodic = action("Configurar")
        val stopPeriodic = action("Desativar")
        val forget = action("Esquecer vínculo local")
        val help = LauncherHeaderIcons.button(ui, design, LauncherHeaderIcons.Kind.HELP, "Como conectar e compartilhar") { }
        val advanced = action("Avançado ▾")
        val technical = label("", 13f, design.muted).apply { setTextIsSelectable(true) }
        val closeButton = LauncherHeaderIcons.button(ui, design, LauncherHeaderIcons.Kind.CLOSE, "Fechar sincronização") { dialog?.dismiss() }
        var status = "Nenhuma consulta nesta abertura."
        var running = false
        var authenticated = false
        val supportedIntervals = java.util.concurrent.atomic.AtomicReference(LauncherSyncPolicy.legacyIntervals)
        var expanded = false
        val setup = card().apply {
            addView(label("Vincular aparelho", 17f))
            addView(label("Gere um convite temporário (10 min). Não use a credencial técnica de 90 dias.", 13f, design.muted))
            addView(openPanel)
            addView(label("2. No mesmo celular, copie o convite no painel e toque em Colar. Em outro aparelho, leia o QR.", 13f, design.muted))
            addView(row(scanQr, pasteInvite)); addView(invite); addView(clearInvite)
            addView(label("3. Confirme o vínculo", 13f, design.muted)); addView(pair)
        }
        val reports = card().apply {
            addView(section("Enviar agora", info("Envio manual", "Escolha as categorias e confirme. Localização e aplicativos exigem revisão a cada envio. Um relatório novo remove as categorias omitidas no servidor.")))
            addView(lastSync)
            addView(row(syncNow, sendReport))
            addView(row(checkServer, diagnose))
            addView(View(ui).apply { setBackgroundColor(design.border) }, LinearLayout.LayoutParams(-1, dp(1)).apply { topMargin = dp(12); bottomMargin = dp(8) })
            addView(section("Sincronização automática", info("Sincronização automática", "Somente dados técnicos autorizados, com launcher visível e internet validada. Localização e aplicativos são sempre manuais. Omitir dados ou histórico em um novo relatório remove os registros correspondentes do servidor.")))
            addView(periodicSummary); addView(row(configurePeriodic, stopPeriodic))
        }
        val advancedContent = column().apply {
            addView(serverInput); addView(row(save, clear)); addView(technical); addView(forget)
            visibility = View.GONE
        }
        val header = LinearLayout(ui).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(LauncherDesign.SCREEN_MARGIN_DP), dp(8), dp(8), dp(4))
            addView(label("AL Sistemas", 20f).apply { setTypeface(null, Typeface.BOLD) }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(help, LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(closeButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        }
        val layout = column().apply {
            setPadding(dp(LauncherDesign.SCREEN_MARGIN_DP), 0, dp(LauncherDesign.SCREEN_MARGIN_DP), dp(LauncherDesign.SCREEN_MARGIN_DP))
            addView(label("Central de sincronização", 13f, design.muted))
            addCard(this, card().apply { addView(connection); addView(content) })
            addCard(this, setup); addCard(this, reports)
            addCard(this, card().apply { addView(advanced); addView(advancedContent) })
        }
        val scroll = ScrollView(ui).apply { addView(layout); isFillViewport = true }
        val shell = column().apply {
            addView(header, LinearLayout.LayoutParams(-1, -2))
            addView(scroll, LinearLayout.LayoutParams(-1, -2, 1f))
        }
        val sheet = AlertDialog.Builder(ui).setView(shell).create()
        fun render() {
            val result = runCatching { readId()?.let(::descriptor) }
            val data = result.getOrNull()
            val saved = runCatching { serverOrigin() }
            val origin = saved.getOrNull()
            val link = runCatching { LauncherSyncClient.read(activity) }
            val linked = link.getOrNull()
            val connected = linked != null && linked.origin == origin
            val linkState = LauncherSyncPolicy.linkState(link.isSuccess && saved.isSuccess, origin, linked?.origin, linked?.expiresAt)
            val expired = linkState != LauncherSyncPolicy.LinkState.SAVED
            connection.text = when {
                running -> "Conectando…"
                linkState == LauncherSyncPolicy.LinkState.SAVED && authenticated -> "Conectado"
                else -> linkState.label
            }
            connection.setTextColor(if (connection.text == "Conectado") design.green else design.text)
            content.text = "Servidor: ${origin ?: LauncherSyncPolicy.DEFAULT_ORIGIN}\n${if (authenticated && status.startsWith("Conexão autenticada confirmada")) "Conexão autenticada" else status}\n${network().label}"
            technical.text = buildString {
                appendLine(if (periodic.options() == null) "Sincronização: envio manual; sem coleta automática" else "Sincronização periódica em primeiro plano")
                appendLine(if (saved.isFailure) "Endereço indisponível" else "Servidor configurado: ${origin ?: "não verificado"}")
                appendLine(if (result.isFailure) "Identidade indisponível" else "ID local: ${data?.installationId ?: "criado ao conectar"}")
                if (data != null) appendLine("Versão: ${data.versionName}+${data.versionCode}")
                if (linked != null) appendLine("ID do vínculo: ${linked.deviceId} · validade ${linked.expiresAt}")
            }
            setup.visibility = if (link.isSuccess && linked == null) View.VISIBLE else View.GONE
            reports.visibility = if (connected) View.VISIBLE else View.GONE
            save.isEnabled = !running && link.isSuccess && linked == null
            clear.isEnabled = save.isEnabled
            serverInput.isEnabled = save.isEnabled
            invite.isEnabled = !running && saved.isSuccess && link.isSuccess && linked == null
            pair.isEnabled = invite.isEnabled
            scanQr.isEnabled = invite.isEnabled
            pasteInvite.isEnabled = invite.isEnabled
            clearInvite.isEnabled = invite.isEnabled
            openPanel.isEnabled = !running && link.isSuccess && linked == null
            checkServer.isEnabled = !running && connected && !expired
            sendReport.isEnabled = checkServer.isEnabled
            diagnose.isEnabled = !running && connected
            val config = periodic.options()
            periodicSummary.text = if (config == null) "Desativada" else "A cada ${config.minutes} min · launcher visível\nHistórico: ${if (config.history) "autorizado" else "desativado"}\n${periodic.status}"
            val receipt = if (!running && connected && origin != null) runCatching { LauncherSyncClient.deliveryStatus(activity, origin) }.getOrNull() else null
            val confirmed = LauncherSyncPolicy.confirmedLabel(receipt?.confirmedAt)
            lastSync.text = "Último envio confirmado: ${confirmed ?: "ainda não registrado"}" + if (receipt?.pendingSequence != null) " · pendente" else ""
            periodic.nextEstimatedAt()?.let { time ->
                lastSync.append("\nPróxima tentativa prevista: " + java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date(time)))
            }
            syncNow.visibility = if (config != null) View.VISIBLE else View.GONE
            sendReport.text = if (config == null) "Enviar relatório" else "Escolher dados"
            syncNow.isEnabled = !running && connected && !expired && periodic.canSyncNow()
            configurePeriodic.isEnabled = !running && connected && !expired
            stopPeriodic.visibility = if (config != null) View.VISIBLE else View.GONE
            forget.visibility = if (linked != null || link.isFailure) View.VISIBLE else View.GONE
            forget.isEnabled = !running
        }
        dialog = sheet
        sheet.setOnDismissListener { if (dialog === sheet) { dialog = null; periodic.changed = null; onClosed() }; invite.text.clear() }
        periodic.changed = { if (dialog === sheet && sheet.isShowing) render() }
        sheet.show()
        sheet.window?.setBackgroundDrawable(design.shape(ui, design.background, LauncherDesign.POPUP_RADIUS_DP, false))
        sheet.window?.setLayout((activity.resources.displayMetrics.widthPixels - dp(24)).coerceAtMost(dp(560)), -2)
        closeButton.setOnClickListener { sheet.dismiss() }
        advanced.setOnClickListener {
            expanded = !expanded
            advancedContent.visibility = if (expanded) View.VISIBLE else View.GONE
            advanced.text = if (expanded) "Avançado ▴" else "Avançado ▾"
        }
        help.setOnClickListener {
            AlertDialog.Builder(ui).setTitle("Como conectar")
                .setMessage("No painel AL Sistemas 3.0.89, escolha Uai Sentinela em Gerar convite / QR Code. Copie o convite temporário e toque em Colar código neste celular, ou leia o QR exibido em outro aparelho. Não use a credencial técnica de 90 dias. Confirme o vínculo. O endereço padrão pode ser alterado nas configurações avançadas. O primeiro relatório não contém telemetria. Depois, escolha os dados a cada envio ou autorize relatórios técnicos periódicos enquanto o launcher estiver visível. Localização e aplicativos são sempre manuais. Não há execução remota.")
                .setPositiveButton("Entendi", null).showStyled()
        }
        fun execute(reportAction: Boolean = false, action: () -> String) {
            if (!LauncherSyncClient.begin()) {
                Toast.makeText(activity, "Outra operação em andamento", Toast.LENGTH_SHORT).show()
                return
            }
            running = true
            status = "Consultando servidor…"
            render()
            Thread {
                val message = try { action() } catch (e: LauncherSyncClient.HttpFailure) {
                    if (!reportAction) when (e.status) {
                        401, 403, 404, 410 -> "Convite não aceito ou vínculo inválido (HTTP ${e.status}). Gere um convite temporário de 10 min; não use credencial técnica de 90 dias. Confira a versão do painel."
                        409 -> "Convite já usado ou vínculo em conflito. Consulte o painel antes de gerar outro."
                        else -> "Servidor respondeu HTTP ${e.status}; confira o convite ou vínculo."
                    } else when (e.status) {
                        409 -> "Conflito de sequência. Relatório preservado; verifique o vínculo no painel."
                        401 -> "Credencial inválida ou revogada; confira o vínculo no painel."
                        400, 413, 415 -> "Relatório rejeitado pelo formato ou tamanho. Pendência preservada; revise a versão do aplicativo e do painel."
                        403 -> "Acesso recusado. Confira o endereço HTTPS e a configuração do painel."
                        429, 503 -> "Servidor temporariamente indisponível; aguarde antes de tentar novamente."
                        else -> "Relatório não confirmado (HTTP ${e.status})."
                    }
                } catch (_: LauncherSyncClient.ExpiredLink) {
                    "Validade local do vínculo encerrada. Revogue no painel e vincule novamente."
                } catch (_: LauncherSyncClient.PendingScopeMismatch) {
                    "Há um relatório pendente com outra seleção de dados. Para reenviar, escolha os mesmos campos; para cancelar definitivamente, revogue o vínculo no painel e esqueça-o aqui."
                } catch (_: Exception) {
                    if (reportAction) "Envio não confirmado. Tente novamente manualmente; o relatório pendente será reutilizado." else "Operação não confirmada. Se o convite foi consumido, revogue no painel e gere outro."
                } finally { LauncherSyncClient.end() }
                activity.runOnUiThread {
                    running = false
                    if (dialog === sheet && sheet.isShowing && !activity.isDestroyed) {
                        if (message.startsWith("Conexão autenticada confirmada") || message.startsWith("Vínculo confirmado")) authenticated = true
                        if (message.contains("HTTP 401") || message.contains("Credencial inválida") || message.contains("Acesso recusado")) authenticated = false
                        status = message
                        render()
                    }
                }
            }.start()
        }
        openPanel.setOnClickListener {
            val origin = LauncherSyncPolicy.serverOrigin(serverInput.text.toString())
            if (origin == null) {
                expanded = true; advancedContent.visibility = View.VISIBLE
                serverInput.error = "Informe um endereço HTTPS válido"
            } else if (runCatching { activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("$origin/#sync"))) }.isFailure) {
                Toast.makeText(activity, "Não foi possível abrir o navegador", Toast.LENGTH_SHORT).show()
            }
        }
        scanQr.setOnClickListener {
            val configured = runCatching { serverOrigin() }.getOrNull() ?: LauncherSyncPolicy.DEFAULT_ORIGIN
            if (LauncherSyncPolicy.serverOrigin(serverInput.text.toString()) != configured) {
                expanded = true; advancedContent.visibility = View.VISIBLE
                serverInput.error = "Salve o endereço antes de ler o QR"
                return@setOnClickListener
            }
            if (runCatching { activity.startActivityForResult(Intent(activity, LauncherSyncQrActivity::class.java), LauncherSyncQrActivity.REQUEST) }.isFailure) {
                Toast.makeText(activity, "Leitor indisponível. Cole o convite manualmente.", Toast.LENGTH_SHORT).show()
            }
        }
        pasteInvite.setOnClickListener {
            // Read clipboard only on explicit tap, while the dialog is visible.
            val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val raw = runCatching { clipboard?.primaryClip?.let { clip ->
                if (clip.itemCount == 1) clip.getItemAt(0).text?.toString()?.trim() else null
            } }.getOrNull()
            val code = raw?.takeIf(LauncherSyncClient::validCode) ?: raw?.let(LauncherSyncPolicy::invitationFromQr)
            if (code == null) {
                invite.error = "Copie o convite temporário no painel. Código ausente ou formato inválido."
            } else {
                invite.setText(code); invite.error = null
                Toast.makeText(activity, "Código preenchido. Confirme o vínculo.", Toast.LENGTH_SHORT).show()
            }
        }
        clearInvite.setOnClickListener { invite.text.clear(); invite.error = null }
        pair.setOnClickListener {
            val origin = LauncherSyncPolicy.serverOrigin(serverInput.text.toString())
            if (origin == null) {
                expanded = true; advancedContent.visibility = View.VISIBLE
                serverInput.error = "Informe um endereço HTTPS válido"
                return@setOnClickListener
            }
            val code = invite.text.toString().trim()
            if (!LauncherSyncClient.validCode(code)) {
                invite.error = "Formato inválido. Gere um convite de 10 minutos no painel."
                return@setOnClickListener
            }
            AlertDialog.Builder(ui).setTitle("Autorizar vínculo?")
                .setMessage("Conectar este aparelho a $origin? O Sentinela criará o ID local, salvará o endereço, enviará o convite, verificará a conexão e enviará um relatório inicial sem telemetria (versão, sequência e contadores zerados). Nenhum dado de bateria, rede, recursos ou localização será enviado.")
                .setNegativeButton("Cancelar", null).setPositiveButton("Autorizar") { _, _ ->
                    if (dialog !== sheet || !sheet.isShowing) return@setPositiveButton
                    invite.text.clear()
                    execute {
                        check(LauncherSyncClient.read(activity) == null)
                        createId(); saveServer(origin)
                        LauncherSyncClient.pair(activity.applicationContext, origin, code)
                        try {
                            LauncherSyncClient.capabilities(activity.applicationContext, origin) { supportedIntervals.set(it) }
                            val version = activity.packageManager.getPackageInfo(activity.packageName, 0).versionName.orEmpty()
                            val receipt = LauncherSyncClient.report(activity.applicationContext, origin, version, false, false, false, false)
                            "Vínculo confirmado · relatório inicial ${receipt.sequence} aceito."
                        } catch (_: Exception) {
                            "Vínculo salvo; verificação ou relatório inicial não confirmado. Use Verificar conexão ou Enviar relatório sem categorias para tentar novamente."
                        }
                    }
                }.showStyled()
        }
        checkServer.setOnClickListener {
            val origin = runCatching { serverOrigin() }.getOrNull() ?: return@setOnClickListener
            execute { val count = LauncherSyncClient.capabilities(activity.applicationContext, origin) { supportedIntervals.set(it) }; "Conexão autenticada confirmada · protocolo 1 · $count extensões anunciadas." }
        }
        diagnose.setOnClickListener {
            val origin = runCatching { serverOrigin() }.getOrNull() ?: return@setOnClickListener
            val link = runCatching { LauncherSyncClient.read(activity) }.getOrNull() ?: return@setOnClickListener
            val local = runCatching { LauncherSyncClient.deliveryStatus(activity, origin) }.getOrNull()
            val config = periodic.options()
            val expired = runCatching { !java.time.Instant.parse(link.expiresAt).isAfter(java.time.Instant.now()) }.getOrDefault(true)
            val detail = buildString {
                appendLine("Servidor: $origin")
                appendLine("Rede: ${network().label}")
                appendLine(if (expired) "Credencial local vencida ou validade indisponível. Revise o vínculo no painel." else "Validade declarada: ${link.expiresAt} (UTC). Não confirma revogação remota.")
                if (local == null) appendLine("Metadados locais indisponíveis.") else {
                    appendLine("Última sequência confirmada: ${local.sequence}")
                    appendLine("Confirmação local (UTC): ${local.confirmedAt ?: "não registrada"}")
                    if (local.duplicate) appendLine("Última confirmação recuperada de um reenvio.")
                    appendLine(if (local.pendingSequence == null) "Nenhum relatório pendente." else "Pendente: ${local.pendingSequence} · ${if (local.pendingPeriodic) "periódico" else "manual"} · histórico ${if (local.pendingHistory) "sim" else "não"}.")
                    if (local.pendingSequence != null) appendLine("Reenvie com a mesma seleção; para descartar definitivamente, revogue o vínculo no painel.")
                }
                appendLine(if (config == null) "Periodicidade desativada." else "Intervalo: ${config.minutes} min em primeiro plano; histórico ${if (config.history) "autorizado" else "desativado"}.")
                appendLine(periodic.status)
                appendLine("Último resultado nesta tela: $status")
                append("Diagnóstico local. Use Verificar conexão para consultar a API sem enviar telemetria.")
            }
            AlertDialog.Builder(ui).setTitle("Diagnóstico da sincronização").setMessage(detail)
                .setNegativeButton("Fechar", null).setPositiveButton("Verificar conexão") { _, _ ->
                    if (dialog === sheet && sheet.isShowing) checkServer.performClick()
                }.showStyled()
        }
        syncNow.setOnClickListener { periodic.syncNow(); render() }
        sendReport.setOnClickListener {
            val origin = runCatching { serverOrigin() }.getOrNull() ?: return@setOnClickListener
            val selected = booleanArrayOf(false, false, false, false, false, false, false)
            val names = arrayOf("Bateria básica", "Bateria avançada", "RAM, armazenamento e processador", "Rede e conectividade", "Localização aproximada", "Aplicativos", "Histórico técnico")
            AlertDialog.Builder(ui).setTitle("O que deseja enviar?")
                .setView(choices(names, arrayOf("Nível, temperatura e carregamento", "Tensão, corrente, carga, saúde, fonte, estado e tecnologia", "Memória e espaço disponíveis; modelo e núcleos da CPU", "Conexão, internet validada, tarifa, sinal Wi-Fi e banda estimada", "Amostra pontual com prévia", "Escolha individual e revisão", "Bateria e/ou recursos: até 50 amostras em 7 dias"), selected))
                .setNegativeButton("Cancelar", null).setPositiveButton("Enviar") { _, _ ->
                    if (dialog !== sheet || !sheet.isShowing) return@setPositiveButton
                    if (selected[6] && !selected[0] && !selected[2]) {
                        Toast.makeText(activity, "Histórico exige bateria básica ou recursos", Toast.LENGTH_LONG).show()
                        return@setPositiveButton
                    }
                    val location = if (selected[4]) runCatching { LauncherSyncClient.previewLocation(activity, origin) }.getOrNull() else null
                    if (selected[4] && location == null) {
                        AlertDialog.Builder(ui).setTitle("Localização indisponível")
                            .setMessage("Verifique a permissão de localização nas configurações do Android. É necessária uma amostra recente de rede já disponível. Nenhum relatório foi enviado. Se houver pendência incompatível ou expirada, revogue o vínculo no painel e esqueça-o aqui.")
                            .setPositiveButton("Fechar", null).showStyled()
                        return@setPositiveButton
                    }
                    val preview = location?.let {
                        "\n\nLocalização aproximada: ${it.getDouble("latitude")}, ${it.getDouble("longitude")}\nMargem estimada: ${it.getDouble("accuracyM").toInt()} m\nMedição: ${it.getString("measuredAt")} (UTC). O painel guarda a última amostra; não é rastreamento ao vivo."
                    }.orEmpty()
                    fun confirmReport(applications: JSONObject?) {
                    if (dialog !== sheet || !sheet.isShowing) return
                    val appPreview = applications?.getJSONArray("items")?.let { items ->
                        (0 until items.length()).joinToString("\n", prefix = "\n\nAplicativos selecionados:\n") { i ->
                            val item = items.getJSONObject(i)
                            "${item.optString("label", "")} · ${item.getString("packageName")} · versão ${item.optString("versionName", "—")} (${item.optString("versionCode", "—")})"
                        }
                    }.orEmpty()
                    val summary = names.filterIndexed { index, _ -> selected[index] }.joinToString("\n") { "✓ $it" }.ifEmpty { "Somente identificação técnica do relatório" }
                    val details = "Versão, sequência e contadores zerados também são enviados. Reenvio exige a mesma seleção. Uma pendência periódica compatível mantém o intervalo original. Histórico: até 50 amostras em 7 dias.$appPreview"
                    val confirmation = column().apply {
                        setPadding(dp(20), dp(8), dp(20), dp(8))
                        addView(label("Destino: $origin", 13f, design.muted))
                        addView(card().apply { addView(label(summary)) })
                        addView(label("Um novo relatório remove dados e histórico omitidos do servidor.", 13f))
                        if (preview.isNotEmpty()) addView(label(preview.trim(), 13f))
                        if (applications != null) addView(label(applications.getJSONArray("items").let { items -> (0 until items.length()).joinToString("\n") { items.getJSONObject(it).optString("label") } }, 13f))
                        periodic.options()?.let { addView(label("Automática: ${it.minutes} min · somente launcher visível", 13f, design.muted)) }
                        addView(section("Detalhes do relatório", info("Detalhes do relatório", details)))
                    }
                    AlertDialog.Builder(ui).setTitle("Enviar relatório agora?")
                        .setView(ScrollView(ui).apply { addView(confirmation) })
                        .setNegativeButton("Cancelar", null).setPositiveButton("Confirmar") confirm@{ _, _ ->
                    if (dialog !== sheet || !sheet.isShowing) return@confirm
                    execute(reportAction = true) {
                        check(serverOrigin() == origin)
                        val version = activity.packageManager.getPackageInfo(activity.packageName, 0).versionName.orEmpty()
                        val receipt = LauncherSyncClient.report(activity.applicationContext, origin, version, selected[0], selected[1], selected[2], selected[3], location, applications, shareHistory = selected[6])
                        if (receipt.duplicate) "Relatório ${receipt.sequence} já aceito anteriormente; confirmação recuperada."
                        else "Relatório ${receipt.sequence} aceito pelo servidor."
                    }
                        }.showStyled()
                    }
                    if (!selected[5]) { confirmReport(null); return@setPositiveButton }
                    val catalog = runCatching { LauncherApps.load(activity).distinctBy { it.component.packageName } }.getOrElse {
                        Toast.makeText(activity, "Lista de aplicativos indisponível", Toast.LENGTH_LONG).show()
                        return@setPositiveButton
                    }
                    val packages = catalog.map { it.component.packageName }
                    val picks = BooleanArray(catalog.size)
                    val counter = label("0 de ${LauncherSyncClient.MAX_SELECTED_APPS} selecionados", 13f, design.muted)
                    val search = field("Buscar aplicativo").apply { inputType = InputType.TYPE_CLASS_TEXT }
                    var visible = catalog.indices.toList()
                    val icons = mutableMapOf<Int, android.graphics.drawable.Drawable?>()
                    val systemApps = catalog.map { app -> runCatching {
                        val flags = activity.packageManager.getApplicationInfo(app.component.packageName, 0).flags
                        flags and (android.content.pm.ApplicationInfo.FLAG_SYSTEM or android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                    }.getOrNull() }
                    var filter = 0
                    lateinit var adapter: BaseAdapter
                    fun updateCount() { counter.text = "${picks.count { it }} de ${LauncherSyncClient.MAX_SELECTED_APPS} selecionados" }
                    adapter = object : BaseAdapter() {
                        override fun getCount() = visible.size
                        override fun getItem(position: Int) = catalog[visible[position]]
                        override fun getItemId(position: Int) = visible[position].toLong()
                        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                            val index = visible[position]
                            val app = catalog[index]
                            return LinearLayout(ui).apply {
                                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                                minimumHeight = dp(56); setPadding(dp(8), dp(4), dp(8), dp(4))
                                val image = ImageView(ui).apply {
                                    setImageDrawable(icons.getOrPut(index) { runCatching { activity.packageManager.getActivityIcon(app.component) }.getOrElse { activity.packageManager.defaultActivityIcon } })
                                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                                }
                                addView(image, LinearLayout.LayoutParams(dp(36), dp(36)))
                                val check = CheckBox(ui).apply {
                                    text = app.label; textSize = 14f; setTextColor(design.text); isChecked = picks[index]
                                    buttonTintList = ColorStateList.valueOf(design.primary)
                                    setOnCheckedChangeListener { button, checked ->
                                        if (checked && !picks[index] && picks.count { it } >= LauncherSyncClient.MAX_SELECTED_APPS) {
                                            button.isChecked = false
                                            Toast.makeText(activity, "Limite de seleção atingido", Toast.LENGTH_SHORT).show()
                                        } else { picks[index] = checked; updateCount() }
                                    }
                                }
                                addView(check, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(8) })
                            }
                        }
                    }
                    val list = ListView(ui).apply { this.adapter = adapter; dividerHeight = dp(1) }
                    fun refreshList() {
                        visible = catalog.indices.filter { i ->
                            catalog[i].label.contains(search.text.toString(), ignoreCase = true) &&
                                (filter == 0 || (filter == 1 && systemApps[i] == false) || (filter == 2 && systemApps[i] == true))
                        }
                        adapter.notifyDataSetChanged()
                    }
                    val filters = arrayOf(action("Todos"), action("Usuário"), action("Sistema"))
                    fun renderFilters() { filters.forEachIndexed { i, b -> b.text = (if (filter == i) "✓ " else "") + arrayOf("Todos", "Usuário", "Sistema")[i] } }
                    filters.forEachIndexed { i, b -> b.setOnClickListener { filter = i; renderFilters(); refreshList() } }
                    renderFilters()
                    search.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                            refreshList()
                        }
                        override fun afterTextChanged(s: Editable?) = Unit
                    })
                    val pickerContent = column().apply {
                        setPadding(dp(16), dp(4), dp(16), dp(4))
                        addView(search)
                        addView(row(*filters))
                        addView(row(counter, action("Limpar").apply { setOnClickListener { picks.fill(false); updateCount(); adapter.notifyDataSetChanged() } }))
                        addView(list, LinearLayout.LayoutParams(-1, dp(300).coerceAtMost(activity.resources.displayMetrics.heightPixels / 3)))
                    }
                    val picker = AlertDialog.Builder(ui).setTitle("Selecionar aplicativos")
                        .setView(pickerContent).setNegativeButton("Cancelar", null).setPositiveButton("Revisar", null).create()
                    picker.show(); styleDialog(picker)
                    picker.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        if (dialog !== sheet || !sheet.isShowing) { picker.dismiss(); return@setOnClickListener }
                        val chosen = packages.filterIndexed { i, _ -> picks[i] }
                        if (chosen.isEmpty() || chosen.size > LauncherSyncClient.MAX_SELECTED_APPS) {
                            Toast.makeText(activity, "Selecione de 1 a ${LauncherSyncClient.MAX_SELECTED_APPS} aplicativos", Toast.LENGTH_SHORT).show()
                            return@setOnClickListener
                        }
                        val sample = runCatching { LauncherSyncClient.previewApplications(activity, origin, chosen) }.getOrElse {
                            Toast.makeText(activity, "Seleção indisponível ou diferente do relatório pendente. Revise o vínculo.", Toast.LENGTH_LONG).show()
                            return@setOnClickListener
                        }
                        picker.dismiss()
                        confirmReport(sample)
                    }
                }.showStyled()
        }
        configurePeriodic.setOnClickListener {
            val link = runCatching { LauncherSyncClient.read(activity) }.getOrNull() ?: return@setOnClickListener
            val intervals = supportedIntervals.get()
            if (intervals.isEmpty()) { Toast.makeText(activity, "Servidor não anuncia intervalos compatíveis", Toast.LENGTH_LONG).show(); return@setOnClickListener }
            val current = periodic.options()
            var chosen = intervals.indexOf(current?.minutes ?: 15).let { if (it >= 0) it else intervals.indexOf(15).coerceAtLeast(0) }
            val intervalGrid = column().apply { setPadding(dp(16), dp(8), dp(16), dp(8)) }
            val intervalButtons = intervals.map { value -> action(if (value < 60) "$value min" else "${value / 60} h") }
            fun renderIntervals() { intervalButtons.forEachIndexed { index, b ->
                val value = intervals[index]
                b.text = (if (index == chosen) "✓ " else "") + if (value < 60) "$value min" else "${value / 60} h"
                b.contentDescription = (if (index == chosen) "Selecionado: " else "") + if (value < 60) "$value minutos" else if (value == 60) "1 hora" else "${value / 60} horas"
            } }
            intervalButtons.forEachIndexed { i, b -> b.setOnClickListener { chosen = i; renderIntervals() } }
            intervalButtons.chunked(3).forEach { group -> intervalGrid.addView(row(*group.toTypedArray())) }
            intervalGrid.addView(label("Somente com launcher visível. Menores intervalos aumentam o número de envios.", 13f, design.muted))
            if (5 !in intervals || 10 !in intervals) intervalGrid.addView(label("5 e 10 min exigem painel 3.0.90 e conexão verificada.", 12f, design.muted))
            renderIntervals()
            AlertDialog.Builder(ui).setTitle("Intervalo de sincronização")
                .setView(intervalGrid)
                .setNegativeButton("Cancelar", null).setPositiveButton("Continuar") interval@{ _, _ ->
                    if (dialog !== sheet || !sheet.isShowing) return@interval
                    val picks = BooleanArray(5) { if (it == 4) current?.history ?: false else current?.selected(it) ?: false }
                    AlertDialog.Builder(ui).setTitle("Dados técnicos periódicos")
                        .setView(choices(arrayOf("Bateria básica", "Bateria avançada", "RAM, armazenamento e processador", "Rede e conectividade", "Histórico técnico"), arrayOf("Carga e temperatura", "Tensão, corrente e saúde", "Memória, espaço e CPU", "Tipo, sinal Wi-Fi e banda estimada", "Até 50 amostras em 7 dias"), picks))
                        .setNegativeButton("Cancelar", null).setPositiveButton("Revisar") scope@{ _, _ ->
                            if (dialog !== sheet || !sheet.isShowing) return@scope
                            val mask = (0 until 4).filter { picks[it] }.fold(0) { a, i -> a or (1 shl i) }
                            if (picks[4] && !picks[0] && !picks[2]) { Toast.makeText(activity, "Histórico exige bateria básica ou recursos", Toast.LENGTH_LONG).show(); return@scope }
                            if (mask == 0) { Toast.makeText(activity, "Selecione ao menos uma categoria", Toast.LENGTH_SHORT).show(); return@scope }
                            AlertDialog.Builder(ui).setTitle("Autorizar sincronização periódica?")
                                .setMessage("Enviar agora e a cada ${intervals[chosen]} min para ${link.origin}, com launcher visível e internet validada.\n\n" +
                                    arrayOf("Bateria básica", "Bateria avançada", "Recursos", "Rede", "Histórico (até 50 amostras em 7 dias)").filterIndexed { i, _ -> picks[i] }.joinToString("\n") { "✓ $it" } +
                                    "\n\nLocalização e apps: somente manual. Dados omitidos são removidos do servidor. Pode desativar a qualquer momento; envio em curso pode terminar." + if (intervals[chosen] < 15) "\nRequer AL Sistemas 3.0.90 ou superior." else "")
                                .setNegativeButton("Cancelar", null).setPositiveButton("Autorizar") { _, _ ->
                                    if (dialog === sheet && sheet.isShowing) {
                                        runCatching { periodic.configure(link, intervals[chosen], mask, picks[4]) }.onFailure {
                                            Toast.makeText(activity, "Não foi possível salvar a autorização", Toast.LENGTH_LONG).show()
                                        }
                                        render()
                                    }
                                }.showStyled()
                        }.showStyled()
                }.showStyled()
        }
        stopPeriodic.setOnClickListener {
            runCatching { periodic.disable() }.onFailure { Toast.makeText(activity, "Desativado nesta sessão; não foi possível remover a autorização salva.", Toast.LENGTH_LONG).show() }; render()
        }
        forget.setOnClickListener {
            AlertDialog.Builder(ui).setTitle("Esquecer vínculo local?")
                .setMessage("Revogue também o vínculo no painel AL Sistemas. Remover a credencial daqui não revoga a credencial no servidor.")
                .setNegativeButton("Cancelar", null).setPositiveButton("Esquecer") { _, _ ->
                    if (dialog !== sheet || !sheet.isShowing) return@setPositiveButton
                    if (LauncherSyncClient.begin()) {
                        try { authenticated = false; supportedIntervals.set(LauncherSyncPolicy.legacyIntervals); status = if (runCatching { periodic.disable(); LauncherSyncClient.forget(activity) }.isSuccess) "Credencial local removida." else "Não foi possível remover a credencial." }
                        finally { LauncherSyncClient.end() }
                        render()
                    }
                }.showStyled()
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
                serverInput.setText(LauncherSyncPolicy.DEFAULT_ORIGIN)
                render()
            } else Toast.makeText(activity, "Não foi possível remover o endereço", Toast.LENGTH_SHORT).show()
            } finally { LauncherSyncClient.end() }
        }
        render()
        // Check the saved binding on opening the visible center, never from a background service.
        val origin = runCatching { serverOrigin() }.getOrNull()
        if (origin != null && runCatching { LauncherSyncClient.read(activity)?.origin == origin }.getOrDefault(false)) {
            checkServer.performClick()
        }
    }

    fun isShowing() = dialog?.isShowing == true
    fun close() { dialog?.dismiss(); dialog = null }
}
