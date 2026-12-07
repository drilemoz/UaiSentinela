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
import android.view.ContextThemeWrapper
import android.view.View
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.ColorStateList
import android.text.InputType
import java.io.File
import org.json.JSONObject

/** User-initiated pairing, capability checks and reports with optional battery, resources and network data; no background work. */
internal class LauncherSyncCenter(private val activity: Activity) {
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
            text = value; textSize = 14f; isAllCaps = false; minimumHeight = dp(48)
            backgroundTintList = null
            background = design.interactive(ui, if (primary) design.primary else design.raised, 12, !primary)
            val foreground = if (primary) (if (design.dark) Color.BLACK else Color.WHITE) else design.text
            setTextColor(ColorStateList(arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()), intArrayOf(design.muted, foreground)))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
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
        val heading = label("AL Sistemas", 22f).apply { setTypeface(null, Typeface.BOLD) }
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
        val scanQr = action("Ler QR Code do convite")
        val pasteInvite = action("Colar código do convite")
        val clearInvite = action("Limpar código")
        val pair = action("Conectar ao AL Sistemas", true)
        val openPanel = action("1. Abrir painel e gerar convite")
        val checkServer = action("Verificar conexão autenticada")
        val sendReport = action("Enviar relatório", true)
        val diagnose = action("Diagnóstico da sincronização")
        val periodicSummary = label("", 13f, design.muted)
        val configurePeriodic = action("Configurar sincronização periódica")
        val stopPeriodic = action("Desativar sincronização periódica")
        val forget = action("Esquecer vínculo local")
        val help = action("?  Como conectar e compartilhar")
        val advanced = action("Configurações avançadas")
        val technical = label("", 13f, design.muted).apply { setTextIsSelectable(true) }
        val closeButton = action("Fechar")
        var status = "Nenhuma consulta nesta abertura."
        var running = false
        var expanded = false
        val setup = card().apply {
            addView(label("Vincular aparelho", 17f))
            addView(label("Gere um convite temporário (10 min). Não use a credencial técnica de 90 dias.", 13f, design.muted))
            addView(openPanel)
            addView(label("2. No mesmo celular, copie o convite no painel e toque em Colar. Em outro aparelho, leia o QR.", 13f, design.muted))
            addView(scanQr); addView(pasteInvite); addView(invite); addView(clearInvite)
            addView(label("3. Confirme o vínculo", 13f, design.muted)); addView(pair)
        }
        val reports = card().apply {
            addView(label("Sincronização", 17f))
            addView(label("Escolha os dados antes de cada envio. Aplicativos exigem seleção individual.", 13f, design.muted))
            addView(sendReport); addView(checkServer); addView(diagnose)
            addView(periodicSummary); addView(configurePeriodic); addView(stopPeriodic)
        }
        val advancedContent = column().apply {
            addView(serverInput); addView(save); addView(clear); addView(technical); addView(forget)
            visibility = View.GONE
        }
        val layout = column().apply {
            background = design.shape(ui, design.background, 20, false)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            addView(heading); addView(label("Central de sincronização", 13f, design.muted))
            addCard(this, card().apply { addView(connection); addView(content) })
            addCard(this, setup); addCard(this, reports)
            addCard(this, card().apply { addView(advanced); addView(advancedContent); addView(help) })
            addView(closeButton)
        }
        val scroll = ScrollView(ui).apply { addView(layout); isFillViewport = true }
        val sheet = AlertDialog.Builder(ui).setView(scroll).create()
        fun render() {
            val result = runCatching { readId()?.let(::descriptor) }
            val data = result.getOrNull()
            val saved = runCatching { serverOrigin() }
            val origin = saved.getOrNull()
            val link = runCatching { LauncherSyncClient.read(activity) }
            val linked = link.getOrNull()
            val connected = linked != null && linked.origin == origin
            val expired = linked != null && !LauncherSyncPolicy.credentialCurrent(linked.expiresAt)
            connection.text = when {
                running -> "Conectando…"
                link.isFailure || saved.isFailure -> "Configuração indisponível"
                connected && expired -> "Vínculo vencido"
                connected && (status.startsWith("Conexão autenticada confirmada") || status.startsWith("Vínculo confirmado")) -> "Conectado"
                connected -> "Vínculo local salvo"
                linked != null -> "Endereço divergente"
                else -> "Não vinculado"
            }
            connection.setTextColor(if (connection.text == "Conectado") design.green else design.text)
            content.text = "Servidor: ${origin ?: LauncherSyncPolicy.DEFAULT_ORIGIN}\n$status\n${network().label}"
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
            periodicSummary.text = if (config == null) "Periódica: desativada" else "Periódica: a cada ${config.minutes} min, somente com launcher visível.\nHistórico: ${if (config.history) "autorizado" else "desativado"}.\n${periodic.status}"
            configurePeriodic.isEnabled = !running && connected && !expired
            stopPeriodic.visibility = if (config != null) View.VISIBLE else View.GONE
            forget.visibility = if (linked != null || link.isFailure) View.VISIBLE else View.GONE
            forget.isEnabled = !running
        }
        dialog = sheet
        sheet.setOnDismissListener { if (dialog === sheet) { dialog = null; periodic.changed = null }; invite.text.clear() }
        periodic.changed = { if (dialog === sheet && sheet.isShowing) render() }
        sheet.show()
        sheet.window?.setBackgroundDrawable(design.shape(ui, design.background, 20, false))
        sheet.window?.setLayout((activity.resources.displayMetrics.widthPixels - dp(24)).coerceAtMost(dp(560)), -2)
        closeButton.setOnClickListener { sheet.dismiss() }
        advanced.setOnClickListener {
            expanded = !expanded
            advancedContent.visibility = if (expanded) View.VISIBLE else View.GONE
            advanced.text = if (expanded) "Ocultar configurações avançadas" else "Configurações avançadas"
        }
        help.setOnClickListener {
            AlertDialog.Builder(ui).setTitle("Como conectar")
                .setMessage("No painel AL Sistemas 3.0.89, escolha Uai Sentinela em Gerar convite / QR Code. Copie o convite temporário e toque em Colar código neste celular, ou leia o QR exibido em outro aparelho. Não use a credencial técnica de 90 dias. Confirme o vínculo. O endereço padrão pode ser alterado nas configurações avançadas. O primeiro relatório não contém telemetria. Depois, escolha os dados a cada envio ou autorize relatórios técnicos periódicos enquanto o launcher estiver visível. Localização e aplicativos são sempre manuais. Não há execução remota.")
                .setPositiveButton("Entendi", null).show()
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
                            LauncherSyncClient.capabilities(activity.applicationContext, origin)
                            val version = activity.packageManager.getPackageInfo(activity.packageName, 0).versionName.orEmpty()
                            val receipt = LauncherSyncClient.report(activity.applicationContext, origin, version, false, false, false, false)
                            "Vínculo confirmado · relatório inicial ${receipt.sequence} aceito."
                        } catch (_: Exception) {
                            "Vínculo salvo; verificação ou relatório inicial não confirmado. Use Verificar conexão ou Enviar relatório sem categorias para tentar novamente."
                        }
                    }
                }.show()
        }
        checkServer.setOnClickListener {
            val origin = runCatching { serverOrigin() }.getOrNull() ?: return@setOnClickListener
            execute { val count = LauncherSyncClient.capabilities(activity.applicationContext, origin); "Conexão autenticada confirmada · protocolo 1 · $count extensões anunciadas." }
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
                }.show()
        }
        sendReport.setOnClickListener {
            val origin = runCatching { serverOrigin() }.getOrNull() ?: return@setOnClickListener
            val selected = booleanArrayOf(false, false, false, false, false, false, false)
            AlertDialog.Builder(ui).setTitle("Enviar relatório a $origin?")
                .setMultiChoiceItems(arrayOf(
                    "Bateria básica: nível, temperatura e carregamento",
                    "Bateria avançada: tensão, corrente, carga restante, saúde, fonte, estado e tecnologia",
                    "Recursos: RAM, armazenamento interno e processador",
                    "Rede: tipo, internet validada, rede tarifada, sinal Wi-Fi e banda estimada",
                    "Localização aproximada: amostra pontual com prévia",
                    "Aplicativos: escolha individual e revisão",
                    "Histórico técnico: bateria básica e/ou recursos por até 7 dias"
                ), selected) { _, which, checked -> selected[which] = checked }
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
                            .setPositiveButton("Fechar", null).show()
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
                    AlertDialog.Builder(ui).setTitle("Confirmar envio?")
                        .setMessage("O relatório contém versão, sequência e contadores zerados, além das categorias selecionadas. Um relatório pendente só será repetido com a mesma seleção. O servidor remove categorias omitidas em um novo relatório. Histórico somente se selecionado: até 50 amostras dos últimos 7 dias de bateria básica e/ou recursos. Omiti-lo em novo relatório remove o histórico do servidor. Se houver pendência periódica compatível, a confirmação também autoriza repetir o intervalo original.$preview$appPreview")
                        .setNegativeButton("Cancelar", null).setPositiveButton("Confirmar") confirm@{ _, _ ->
                    if (dialog !== sheet || !sheet.isShowing) return@confirm
                    execute(reportAction = true) {
                        check(serverOrigin() == origin)
                        val version = activity.packageManager.getPackageInfo(activity.packageName, 0).versionName.orEmpty()
                        val receipt = LauncherSyncClient.report(activity.applicationContext, origin, version, selected[0], selected[1], selected[2], selected[3], location, applications, shareHistory = selected[6])
                        if (receipt.duplicate) "Relatório ${receipt.sequence} já aceito anteriormente; confirmação recuperada."
                        else "Relatório ${receipt.sequence} aceito pelo servidor."
                    }
                        }.show()
                    }
                    if (!selected[5]) { confirmReport(null); return@setPositiveButton }
                    val catalog = runCatching { LauncherApps.load(activity).distinctBy { it.component.packageName } }.getOrElse {
                        Toast.makeText(activity, "Lista de aplicativos indisponível", Toast.LENGTH_LONG).show()
                        return@setPositiveButton
                    }
                    val packages = catalog.map { it.component.packageName }
                    val picks = BooleanArray(catalog.size)
                    val picker = AlertDialog.Builder(ui).setTitle("Escolha até ${LauncherSyncClient.MAX_SELECTED_APPS} aplicativos")
                        .setMultiChoiceItems(catalog.map { "${it.label} · ${it.component.packageName}" }.toTypedArray(), picks) { d, index, checked ->
                            picks[index] = checked
                            if (checked && picks.count { it } > LauncherSyncClient.MAX_SELECTED_APPS) {
                                picks[index] = false
                                (d as AlertDialog).listView.setItemChecked(index, false)
                                Toast.makeText(activity, "Limite de seleção atingido", Toast.LENGTH_SHORT).show()
                            }
                        }.setNegativeButton("Cancelar", null).setPositiveButton("Revisar", null).create()
                    picker.show()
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
                }.show()
        }
        configurePeriodic.setOnClickListener {
            val link = runCatching { LauncherSyncClient.read(activity) }.getOrNull() ?: return@setOnClickListener
            val intervals = LauncherSyncPolicy.intervals
            val current = periodic.options()
            var chosen = intervals.indexOf(current?.minutes ?: 30).coerceAtLeast(0)
            AlertDialog.Builder(ui).setTitle("Intervalo de sincronização")
                .setSingleChoiceItems(intervals.map { if (it < 60) "$it minutos" else "${it / 60} horas" }.toTypedArray(), chosen) { _, index -> chosen = index }
                .setNegativeButton("Cancelar", null).setPositiveButton("Continuar") interval@{ _, _ ->
                    if (dialog !== sheet || !sheet.isShowing) return@interval
                    val picks = BooleanArray(5) { if (it == 4) current?.history ?: false else current?.selected(it) ?: false }
                    AlertDialog.Builder(ui).setTitle("Dados técnicos periódicos")
                        .setMultiChoiceItems(arrayOf("Bateria básica", "Bateria avançada", "RAM, armazenamento e processador", "Rede e conectividade", "Histórico técnico (até 7 dias)"), picks) { _, index, checked -> picks[index] = checked }
                        .setNegativeButton("Cancelar", null).setPositiveButton("Revisar") scope@{ _, _ ->
                            if (dialog !== sheet || !sheet.isShowing) return@scope
                            val mask = (0 until 4).filter { picks[it] }.fold(0) { a, i -> a or (1 shl i) }
                            if (picks[4] && !picks[0] && !picks[2]) { Toast.makeText(activity, "Histórico exige bateria básica ou recursos", Toast.LENGTH_LONG).show(); return@scope }
                            if (mask == 0) { Toast.makeText(activity, "Selecione ao menos uma categoria", Toast.LENGTH_SHORT).show(); return@scope }
                            AlertDialog.Builder(ui).setTitle("Autorizar sincronização periódica?")
                                .setMessage("Enviar os dados técnicos selecionados a ${link.origin} a cada ${intervals[chosen]} minutos, somente enquanto o launcher estiver visível e a internet validada. Histórico: ${if (picks[4]) "autorizado (até 50 amostras dos últimos 7 dias de bateria básica e/ou recursos)" else "não autorizado"}. Localização e aplicativos nunca são enviados automaticamente. Um novo relatório remove as categorias e o histórico omitidos no servidor. Você pode desativar a qualquer momento; um envio já iniciado pode terminar.")
                                .setNegativeButton("Cancelar", null).setPositiveButton("Autorizar") { _, _ ->
                                    if (dialog === sheet && sheet.isShowing) {
                                        runCatching { periodic.configure(link, intervals[chosen], mask, picks[4]) }.onFailure {
                                            Toast.makeText(activity, "Não foi possível salvar a autorização", Toast.LENGTH_LONG).show()
                                        }
                                        render()
                                    }
                                }.show()
                        }.show()
                }.show()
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
                        try { status = if (runCatching { periodic.disable(); LauncherSyncClient.forget(activity) }.isSuccess) "Credencial local removida." else "Não foi possível remover a credencial." }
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

    fun close() { dialog?.dismiss(); dialog = null }
}
