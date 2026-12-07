package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.AppDiagnostics
import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.util.AtomicFile
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.SeekBar
import android.widget.Toast
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt
import kotlin.math.ceil
import kotlin.math.floor
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as Policy

/** One optional external widget, with its own dedicated Android host and local journal. */
internal class LauncherExternalWidget(private val activity: Activity, private val design: LauncherDesign) {
    private val manager = AppWidgetManager.getInstance(activity)
    private val host = AppWidgetHost(activity, Policy.HOST_ID)
    private val journal = AtomicFile(File(activity.noBackupFilesDir, "launcher-external-widget-v1.json"))
    private var state = read()
    private var started = false
    private var listening = false
    private var shown: AppWidgetHostView? = null
    private var shownId = Policy.NONE
    private var lastWidth = 0
    private var lastHeight = 0
    private var pickerDialog: AlertDialog? = null
    private var pickerAdapter: LauncherWidgetPickerAdapter? = null
    val view = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }

    private fun read(): Policy.State = runCatching {
        val json = JSONObject(String(journal.readFully(), Charsets.UTF_8))
        Policy.State(json.getInt("active"), json.getInt("pending"),
            Policy.Stage.valueOf(json.getString("stage")), json.getString("provider"),
            json.getInt("height")).also { require(it.valid()) }
    }.getOrDefault(Policy.State())

    private fun save(next: Policy.State): Boolean = runCatching {
        require(next.valid())
        val bytes = JSONObject().put("active", next.active).put("pending", next.pending)
            .put("stage", next.stage.name).put("provider", next.provider).put("height", next.height)
            .toString().toByteArray(Charsets.UTF_8)
        val stream = journal.startWrite()
        try { stream.write(bytes); journal.finishWrite(stream) }
        catch (error: Exception) { journal.failWrite(stream); throw error }
        state = next
    }.isSuccess

    private fun message(text: String) = Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
    private fun owned(): IntArray? = runCatching { host.appWidgetIds }.getOrNull()
    private fun info(id: Int): AppWidgetProviderInfo? = runCatching {
        if (owned()?.contains(id) != true) null else manager.getAppWidgetInfo(id)
            ?.takeIf { it.provider.flattenToString() == state.provider }
    }.getOrNull()
    private fun delete(id: Int) { if (id > 0) runCatching { host.deleteAppWidgetId(id) } }

    fun onStart() {
        started = true
        owned()?.let { ids -> Policy.orphans(ids, state).forEach(::delete) }
        startIfNeeded()
        render()
    }
    private fun startIfNeeded() {
        if (started && !listening && (state.active > 0 || state.pending > 0)) {
            listening = runCatching { host.startListening(); true }.onFailure { AppDiagnostics.launcherFailure("widgetStart", it) }.getOrDefault(false)
        }
    }
    fun onStop() {
        pickerDialog?.dismiss()
        started = false
        if (listening) runCatching { host.stopListening() }
        listening = false
    }
    fun trimPreviews(level: Int) { pickerAdapter?.trim(level) }
    fun destroy() { onStop(); view.removeAllViews(); shown = null }
    fun setDrawer(drawer: Boolean) { view.visibility = if (!drawer && state.active > 0) View.VISIBLE else View.GONE }

    fun manage() {
        val ui = LauncherSettingsUi(activity, design)
        when {
            state.pending > 0 -> AlertDialog.Builder(ui.context).setTitle("Widget pendente")
                .setMessage("Se a configuração foi interrompida, cancele para adicionar novamente.")
                .setPositiveButton("Cancelar adição") { _, _ -> clear() }.setNegativeButton("Voltar", null).create().also { it.show(); ui.style(it) }
            state.active > 0 -> manageActive()
            else -> pick()
        }
    }
    private fun bounds(provider: AppWidgetProviderInfo): Policy.HeightBounds {
        val density = activity.resources.displayMetrics.density.coerceAtLeast(0.1f)
        val max = if (Build.VERSION.SDK_INT >= 31) floor(provider.maxResizeHeight / density).toInt() else 0
        return Policy.heightBounds(ceil(provider.minHeight / density).toInt(),
            ceil(provider.minResizeHeight / density).toInt(), max,
            provider.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL != 0)
    }
    private fun manageActive() {
        val range = info(state.active)?.let(::bounds)
        val adjustable = range?.adjustable == true
        val title = if (range == null) "Widget indisponível" else
            "Widget externo · ${range.clamp(state.height)} dp"
        val ui = LauncherSettingsUi(activity, design)
        val content = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        val dialog = AlertDialog.Builder(ui.context).setTitle(title).setView(content)
            .setNegativeButton("Fechar", null).create()
        if (adjustable && range != null) ui.append(content, ui.navigationRow("↕", "Redimensionar altura") {
            dialog.dismiss(); resizeDialog(range)
        })
        else ui.append(content, ui.label("Altura fixa ou widget indisponível.", 13f, true))
        ui.append(content, ui.navigationRow("×", "Remover widget") {
            val confirm = AlertDialog.Builder(ui.context).setTitle("Remover widget?")
                .setMessage("O aplicativo de origem não será removido.")
                .setPositiveButton("Remover") { _, _ -> clear(); dialog.dismiss() }
                .setNegativeButton("Cancelar", null).create()
            confirm.show(); ui.style(confirm)
        })
        dialog.show(); ui.style(dialog)
    }
    private fun resizeDialog(range: Policy.HeightBounds) {
        val id = state.active
        val ui = LauncherSettingsUi(activity, design)
        val dp = { n: Int -> ui.dp(n) }
        val content = LinearLayout(ui.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(12))
        }
        val label = ui.label("", 17f)
        val slider = SeekBar(ui.context).apply {
            max = range.maximum - range.minimum
            progress = range.clamp(state.height) - range.minimum
            contentDescription = "Altura do widget em dp"
        }
        fun updateLabel(progress: Int) { label.text = "${range.minimum + progress} dp · ${range.minimum} a ${range.maximum} dp" }
        updateLabel(slider.progress)
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) = updateLabel(progress)
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        content.addView(label)
        content.addView(slider, LinearLayout.LayoutParams(-1, -2))
        AlertDialog.Builder(ui.context).setTitle("Redimensionar widget")
            .setView(content).setNegativeButton("Cancelar", null)
            .setNeutralButton("Padrão", null).setPositiveButton("Salvar", null).create().apply {
                setOnShowListener {
                    ui.style(this)
                    getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { slider.progress = range.initial - range.minimum }
                    getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val currentRange = if (state.active == id) info(id)?.let(::bounds) else null
                        if (currentRange == null || !currentRange.adjustable) {
                            message("Widget não permite redimensionamento"); dismiss()
                        } else if (save(state.copy(height = currentRange.clamp(range.minimum + slider.progress)))) {
                            render(force = true); dismiss()
                        } else message("Não foi possível salvar a altura")
                    }
                }
            }.show()
    }
    private fun pick() {
        if (pickerDialog?.isShowing == true || activity.isFinishing || activity.isDestroyed) return
        val providers = runCatching { manager.installedProviders.filter {
            it.widgetCategory and AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN != 0
        }.map { provider ->
            val name = runCatching { provider.loadLabel(activity.packageManager) }.getOrNull()
            provider to LauncherWidgetPreviewPolicy.label(name)
        }.sortedBy { it.second.lowercase() } }.getOrElse {
            message("Não foi possível listar widgets"); return
        }
        if (providers.isEmpty()) { message("Nenhum widget disponível neste perfil"); return }
        val adapter = LauncherWidgetPickerAdapter(activity, design, providers)
        val ui = LauncherSettingsUi(activity, design)
        val root = ui.column().apply {
            setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)); isFocusableInTouchMode = true
        }
        val search = ui.searchField().apply { hint = "Buscar widget"; contentDescription = "Buscar widget" }
        root.addView(search)
        val resultCount = ui.label("${adapter.getCount()} widgets", 13f, true).apply {
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        root.addView(resultCount)
        val list = android.widget.ListView(ui.context).apply { this.adapter = adapter; divider = null }
        val height = (activity.resources.displayMetrics.heightPixels * 0.42f).toInt().coerceAtLeast(ui.dp(120))
        root.addView(list, LinearLayout.LayoutParams(-1, height))
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s?.toString().orEmpty())
                countLabel(adapter.getCount())
                list.setSelection(0)
            }
            private fun countLabel(total: Int) { resultCount.text = if (total == 0) "Nenhum widget encontrado" else "$total widgets" }
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
        val dialog = AlertDialog.Builder(ui.context).setTitle("Adicionar widget externo")
            .setView(root).setNegativeButton("Cancelar", null).create()
        list.setOnItemClickListener { _, _, index, _ ->
            val provider = adapter.providerAt(index) ?: return@setOnItemClickListener
            dialog.dismiss(); add(provider)
        }
        root.requestFocus()
        pickerDialog = dialog
        pickerAdapter = adapter
        dialog.setOnDismissListener {
            adapter.close()
            if (pickerDialog === dialog) { pickerDialog = null; pickerAdapter = null }
        }
        try { dialog.show(); ui.style(dialog) } catch (_: Exception) {
            adapter.close(); pickerDialog = null; pickerAdapter = null
            message("Não foi possível abrir o seletor de widgets")
        }
    }
    private fun add(provider: AppWidgetProviderInfo) {
        if (state.active > 0 || state.pending > 0) return
        val id = runCatching { host.allocateAppWidgetId() }.getOrDefault(Policy.NONE)
        if (id <= 0) { message("Não foi possível reservar o widget"); return }
        val height = bounds(provider).initial
        if (!save(Policy.State(pending = id, stage = Policy.Stage.BIND,
                provider = provider.provider.flattenToString(), height = height))) {
            delete(id); message("Não foi possível salvar a adição"); return
        }
        try {
            if (manager.bindAppWidgetIdIfAllowed(id, provider.provider)) configure()
            else activity.startActivityForResult(Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider.provider), Policy.REQUEST_BIND)
        } catch (_: Exception) { abort("Não foi possível vincular o widget") }
    }
    private fun configure() {
        val provider = info(state.pending) ?: run { abort("Widget indisponível"); return }
        if (provider.configure == null) { complete(); return }
        if (!save(state.copy(stage = Policy.Stage.CONFIG))) { abort("Não foi possível salvar a configuração"); return }
        try { host.startAppWidgetConfigureActivityForResult(activity, state.pending, 0, Policy.REQUEST_CONFIG, null) }
        catch (_: Exception) { abort("Configuração do widget indisponível") }
    }
    fun onResult(request: Int, result: Int, data: Intent?): Boolean {
        if (request != Policy.REQUEST_BIND && request != Policy.REQUEST_CONFIG) return false
        // Ignore late or unrelated callbacks; never trust an ID supplied by another activity.
        if (!Policy.accepts(state, request, null)) return true
        val returnedId = data?.takeIf { it.hasExtra(AppWidgetManager.EXTRA_APPWIDGET_ID) }
            ?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, Policy.NONE)
        if (result != Activity.RESULT_OK || !Policy.accepts(state, request, returnedId)) {
            clear(); return true
        }
        if (request == Policy.REQUEST_BIND) configure() else complete()
        return true
    }
    private fun complete() {
        if (info(state.pending) == null) { abort("Vínculo não confirmado pelo Android"); return }
        if (!save(Policy.activate(state))) { abort("Não foi possível salvar o widget"); return }
        startIfNeeded()
        render(force = true)
    }
    private fun abort(text: String) { clear(); message(text) }
    private fun clear() {
        val id = if (state.active > 0) state.active else state.pending
        if (!save(Policy.State())) { message("Não foi possível salvar a remoção"); return }
        delete(id)
        if (listening) runCatching { host.stopListening() }
        listening = false
        render(force = true)
    }
    fun render(force: Boolean = false) {
        val id = state.active
        if (id <= 0) {
            view.removeAllViews(); shown = null; shownId = Policy.NONE; view.visibility = View.GONE
            return
        }
        val provider = info(id)
        if (!force && provider != null && shownId == id && shown != null) return
        view.removeAllViews(); shown = null; shownId = Policy.NONE
        lastWidth = 0; lastHeight = 0
        val dp = { n: Int -> LauncherDesign.dp(activity, n) }
        val title = TextView(activity).apply {
            text = "Widget externo · gerenciar"; textSize = 13f; setTextColor(design.primary)
            minHeight = dp(48); gravity = android.view.Gravity.CENTER_VERTICAL
            setOnClickListener { manage() }; isFocusable = true
        }
        view.addView(title, LinearLayout.LayoutParams(-1, -2))
        val widget = provider?.let { runCatching { host.createView(activity, id, it) }.onFailure { error -> AppDiagnostics.launcherFailure("widgetCreate", error) }.getOrNull() }
        if (widget == null) {
            view.addView(TextView(activity).apply { text = "Widget indisponível. Abra Gerenciar para removê-lo."; setTextColor(design.muted) })
        } else {
            shown = widget; shownId = id
            view.addView(widget, LinearLayout.LayoutParams(-1, dp(provider?.let { bounds(it).clamp(state.height) } ?: state.height)))
            widget.addOnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
                if (shown !== widget) return@addOnLayoutChangeListener
                val density = activity.resources.displayMetrics.density
                val width = ((right - left) / density).roundToInt()
                val height = ((bottom - top) / density).roundToInt()
                if (width > 0 && height > 0 && (width != lastWidth || height != lastHeight)) {
                    lastWidth = width; lastHeight = height
                    runCatching { widget.updateAppWidgetSize(Bundle(), width, height, width, height) }
                        .onFailure { AppDiagnostics.launcherFailure("widgetResize", it) }
                }
            }
        }
        // Parent homePanel controls visibility when the drawer is open.
        view.visibility = View.VISIBLE
    }
}
