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
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.SeekBar
import android.widget.Toast
import org.json.JSONObject
import org.json.JSONArray
import java.io.FileNotFoundException
import java.io.File
import kotlin.math.roundToInt
import kotlin.math.ceil
import kotlin.math.floor
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as Policy

/** Bounded external widgets in the scrollable HOME area, with one Android host. */
internal class LauncherExternalWidget(private val activity: Activity, private val design: LauncherDesign) {
    private val manager = AppWidgetManager.getInstance(activity)
    private val host = AppWidgetHost(activity, Policy.HOST_ID)
    private val journal = AtomicFile(File(activity.noBackupFilesDir, "launcher-external-widget-v1.json"))
    private var journalReadable = true
    private var state = read()
    private var started = false
    private var listening = false
    private var drawer = false
    private var page = 0
    private var pageCount = 1
    private val wrappers = mutableMapOf<Int, LinearLayout>()
    private var renderedProviders: Map<Int, AppWidgetProviderInfo?> = emptyMap()
    private val shown = mutableMapOf<Int, AppWidgetHostView>()
    private var rendered: List<Policy.State>? = null
    private var grid: GridView? = null
    private var gridLayer: FrameLayout? = null
    private var gridColumns: () -> Int = { 0 }
    private var occupiedSlots: () -> Set<Int> = { emptySet() }
    private var desktopMode: () -> Boolean = { false }
    private var refreshEmpty: () -> Unit = {}
    private val gridRejected = mutableSetOf<Int>()
    private var gridPosted = false
    private var gridStamp: List<Int>? = null
    private var gridEditor: LauncherWidgetGridEditor? = null
    private val gridUpdate = Runnable { gridPosted = false; updateGridPositions() }
    private var pickerDialog: AlertDialog? = null
    private var pickerAdapter: LauncherWidgetPickerAdapter? = null
    val view = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL; visibility = View.GONE
        addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right - left != oldRight - oldLeft) updateWidths()
        }
    }

    private fun decode(json: JSONObject) = Policy.State(json.getInt("active"), json.getInt("pending"),
        Policy.Stage.valueOf(json.getString("stage")), json.getString("provider"), json.getInt("height"),
        json.optInt("page", Policy.ALL_PAGES), json.optInt("widthPercent", 100), json.optString("alignment", "center"), json.optJSONObject("cell")?.let {
            LauncherWidgetGridPolicy.Cell(it.getInt("slot"), it.getInt("columns"), it.getInt("wide"), it.getInt("tall"))
        })
    private fun encode(record: Policy.State) = JSONObject().put("active", record.active).put("pending", record.pending)
        .put("stage", record.stage.name).put("provider", record.provider).put("height", record.height)
        .put("page", record.page).put("widthPercent", record.widthPercent).put("alignment", record.alignment).apply {
            record.cell?.let { put("cell", JSONObject().put("slot", it.slot).put("columns", it.columns).put("wide", it.wide).put("tall", it.tall)) }
        }
    private fun read(): Policy.Collection = try {
        val json = JSONObject(String(journal.readFully(), Charsets.UTF_8))
        val result = if (json.has("widgets")) {
            require(json.getInt("schema") in 2..4)
            val array = json.getJSONArray("widgets")
            require(array.length() <= Policy.MAX_WIDGETS)
            Policy.Collection(List(array.length()) { decode(array.getJSONObject(it)) }, decode(json.getJSONObject("transaction")))
        } else Policy.migrate(decode(json))
        require(result.valid()); result
    } catch (_: FileNotFoundException) {
        // Do not treat an existing but unreadable file as an empty journal.
        journalReadable = !journal.baseFile.exists() && !File(journal.baseFile.path + ".bak").exists() && !File(journal.baseFile.path + ".new").exists()
        Policy.Collection()
    } catch (error: Exception) {
        journalReadable = false
        AppDiagnostics.launcherFailure("widgetJournal", error)
        Policy.Collection()
    }

    private fun save(next: Policy.Collection): Boolean = runCatching {
        require(journalReadable && next.valid())
        val entries = JSONArray().apply { next.widgets.forEach { put(encode(it)) } }
        val bytes = JSONObject().put("schema", 4).put("widgets", entries)
            .put("transaction", encode(next.transaction)).toString().toByteArray(Charsets.UTF_8)
        val stream = journal.startWrite()
        try { stream.write(bytes); journal.finishWrite(stream) }
        catch (error: Exception) { journal.failWrite(stream); throw error }
        state = next
    }.isSuccess

    private fun message(text: String) = Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
    private fun owned(): IntArray? = runCatching { host.appWidgetIds }.getOrNull()
    private fun info(id: Int): AppWidgetProviderInfo? = runCatching {
        val record = state.record(id) ?: state.transaction.takeIf { it.pending == id }
        if (record == null || owned()?.contains(id) != true) null else manager.getAppWidgetInfo(id)
            ?.takeIf { it.provider.flattenToString() == record.provider }
    }.getOrNull()
    private fun delete(id: Int) { if (id > 0) runCatching { host.deleteAppWidgetId(id) } }

    fun onStart() {
        if (started) return
        started = true
        if (journalReadable) owned()?.let { ids -> Policy.orphans(ids, state).forEach(::delete) }
        startIfNeeded()
        render(retryMissing = true)
    }
    private fun startIfNeeded() {
        if (started && !listening && (state.widgets.isNotEmpty() || state.transaction.pending > 0)) {
            listening = runCatching { host.startListening(); true }.onFailure { AppDiagnostics.launcherFailure("widgetStart", it) }.getOrDefault(false)
        }
    }
    fun onStop() {
        cancelGridEdit()
        pickerDialog?.dismiss()
        started = false
        grid?.removeCallbacks(gridUpdate); gridPosted = false; gridStamp = null
        if (listening) runCatching { host.stopListening() }
        listening = false
    }
    fun trimPreviews(level: Int) { pickerAdapter?.trim(level) }
    fun destroy() { onStop(); grid?.removeCallbacks(gridUpdate); gridPosted = false; gridLayer?.removeAllViews(); grid = null; gridLayer = null; view.removeAllViews(); shown.clear(); wrappers.clear(); renderedProviders = emptyMap(); rendered = null }
    fun setDrawer(drawer: Boolean) {
        if (this.drawer == drawer) return
        if (drawer) cancelGridEdit()
        this.drawer = drawer
        applyPageVisibility()
    }
    fun setPage(index: Int, count: Int) {
        val nextCount = LauncherPagePolicy.count(count)
        val nextPage = LauncherPagePolicy.selected(index, nextCount)
        if (page == nextPage && pageCount == nextCount) return
        cancelGridEdit()
        page = nextPage; pageCount = nextCount
        gridRejected.clear()
        applyPageVisibility()
    }
    /** Overlay shares the measured grid rectangle, not the clock or dock. */
    fun attachGrid(grid: GridView, layer: FrameLayout, columns: () -> Int, occupied: () -> Set<Int>,
                   desktop: () -> Boolean, emptyChanged: () -> Unit) {
        this.grid = grid; gridLayer = layer; gridColumns = columns; occupiedSlots = occupied
        desktopMode = desktop; refreshEmpty = emptyChanged
        grid.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> scheduleGrid() }
        grid.setOnScrollListener(object : android.widget.AbsListView.OnScrollListener {
            override fun onScrollStateChanged(view: android.widget.AbsListView?, scrollState: Int) = Unit
            override fun onScroll(view: android.widget.AbsListView?, firstVisibleItem: Int, visibleItemCount: Int, totalItemCount: Int) {
                // Before a new frame, prevent a stale overlay from covering another cell.
                scheduleGrid()
            }
        })
    }
    fun hasVisibleWidgets() = !drawer && state.widgets.any { Policy.visible(it, page, pageCount) }
    fun refreshGrid() { cancelGridEdit(); gridRejected.clear(); applyPageVisibility() }
    fun cancelGridEdit(): Boolean {
        val editor = gridEditor ?: return false
        gridEditor = null
        (editor.parent as? FrameLayout)?.removeView(editor)
        return true
    }
    private fun gridRequests(): Map<Int, Set<Int>> {
        if (drawer || !desktopMode()) return emptyMap()
        val requests = state.widgets.mapNotNull { record ->
            val cell = record.cell ?: return@mapNotNull null
            if (record.active in gridRejected || !Policy.visible(record, page, pageCount) ||
                !gridResizable(renderedProviders[record.active])) null else record.active to cell
        }
        return if (requests.isEmpty()) emptyMap() else LauncherWidgetGridPolicy.resolve(occupiedSlots(), gridColumns(), requests)
    }
    private fun gridResizable(provider: AppWidgetProviderInfo?) = provider != null && horizontal(provider) &&
        provider.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL != 0
    private fun scheduleGrid(force: Boolean = false) {
        val target = grid ?: return
        val layer = gridLayer ?: return
        if (!started) return
        if (layer.childCount == 0) { gridStamp = null; return }
        val stamp = listOf(page, gridColumns(), target.width, target.height, target.firstVisiblePosition,
            target.paddingLeft, target.paddingTop, target.paddingRight, target.paddingBottom) +
            (0 until target.childCount).flatMap { i -> target.getChildAt(i).let { listOf(it.left, it.top, it.right, it.bottom) } }
        if (!force && stamp == gridStamp) return
        cancelGridEdit()
        gridStamp = stamp
        for (i in 0 until layer.childCount) layer.getChildAt(i).visibility = View.INVISIBLE
        if (!gridPosted) { gridPosted = true; target.post(gridUpdate) }
    }
    private fun applyPageVisibility() {
        val requests = gridRequests()
        var any = false
        state.widgets.forEach { record ->
            val visible = !drawer && Policy.visible(record, page, pageCount)
            val wrapper = wrappers[record.active] ?: return@forEach
            val inGrid = visible && record.active in requests && gridLayer != null
            val target = if (inGrid) gridLayer!! else view
            if (wrapper.parent !== target) {
                (wrapper.parent as? android.view.ViewGroup)?.removeView(wrapper)
                if (inGrid) target.addView(wrapper, FrameLayout.LayoutParams(1, 1))
                else target.addView(wrapper, LinearLayout.LayoutParams(-1, -2))
            }
            wrapper.getChildAt(0).visibility = if (inGrid) View.GONE else View.VISIBLE
            val widget = shown[record.active]
            if (widget != null) {
                val params = widget.layoutParams as LinearLayout.LayoutParams
                val height = if (inGrid) -1 else LauncherDesign.dp(activity, renderedProviders[record.active]?.let { bounds(it).clamp(record.height) } ?: record.height)
                if (params.height != height || (inGrid && params.width != -1)) {
                    params.height = height
                    if (inGrid) params.width = -1
                    widget.layoutParams = params
                }
            }
            wrappers[record.active]?.visibility = if (inGrid) View.INVISIBLE else if (visible) View.VISIBLE else View.GONE
            any = any || (visible && !inGrid)
        }
        // Only reorder the strip if the actual order changed, avoiding repeated layout passes.
        val ordered = state.widgets.mapNotNull { wrappers[it.active]?.takeIf { wrapper -> wrapper.parent === view } }
        if (ordered.indices.any { view.getChildAt(it) !== ordered[it] }) ordered.forEach { view.bringChildToFront(it) }
        view.visibility = if (any) View.VISIBLE else View.GONE
        if (any) updateWidths()
        scheduleGrid(force = true); refreshEmpty()
    }
    private fun updateGridPositions() {
        val target = grid ?: return
        val layer = gridLayer ?: return
        if (drawer || !desktopMode() || !started) return
        // Do not position against recycled children while a new adapter layout is pending.
        if (target.isLayoutRequested) { gridStamp = null; return }
        val columns = gridColumns()
        val requests = gridRequests()
        if (target.width <= 0 || target.height <= 0) {
            if (requests.isNotEmpty()) { gridRejected.addAll(requests.keys); applyPageVisibility() }
            return
        }
        val viewport = LauncherWidgetGridPolicy.Rect(target.paddingLeft, target.paddingTop, target.width - target.paddingRight, target.height - target.paddingBottom)
        val visible = (0 until target.childCount).mapNotNull { i ->
            val child = target.getChildAt(i)
            val logical = LauncherGridPolicy.logical(target.firstVisiblePosition + i, LauncherWidgetGridPolicy.SLOTS, columns)
            if (logical < 0) null else logical to LauncherWidgetGridPolicy.Rect(child.left, child.top, child.right, child.bottom)
        }.toMap()
        val sample = visible.values.firstOrNull { it.width > 0 && it.height > 0 } ?: run {
            if (requests.isNotEmpty()) { gridRejected.addAll(requests.keys); applyPageVisibility() }; return
        }
        var fallback = false
        requests.forEach { (id, cells) ->
            val wrapper = wrappers[id]?.takeIf { it.parent === layer } ?: return@forEach
            val cell = state.record(id)?.cell ?: return@forEach
            val provider = renderedProviders[id] ?: return@forEach
            val wantedWidth = sample.width * cell.wide + target.horizontalSpacing * (cell.wide - 1)
            val wantedHeight = sample.height * cell.tall + target.verticalSpacing * (cell.tall - 1)
            fun fits(w: Int, h: Int) = LauncherWidgetGridPolicy.fits(w, h,
                if (provider.minResizeWidth > 0) provider.minResizeWidth else provider.minWidth,
                if (provider.minResizeHeight > 0) provider.minResizeHeight else provider.minHeight,
                if (Build.VERSION.SDK_INT >= 31) provider.maxResizeWidth else 0,
                if (Build.VERSION.SDK_INT >= 31) provider.maxResizeHeight else 0)
            if (wantedWidth > viewport.width || wantedHeight > viewport.height || !fits(wantedWidth, wantedHeight)) {
                gridRejected.add(id); fallback = true; return@forEach
            }
            val rect = LauncherWidgetGridPolicy.rectangle(cells, visible, viewport) ?: return@forEach
            if (!fits(rect.width, rect.height)) { gridRejected.add(id); fallback = true; return@forEach }
            val params = wrapper.layoutParams as FrameLayout.LayoutParams
            if (params.width != rect.width || params.height != rect.height || params.leftMargin != rect.left || params.topMargin != rect.top || wrapper.left != rect.left || wrapper.top != rect.top || wrapper.width != rect.width || wrapper.height != rect.height) {
                params.width = rect.width; params.height = rect.height; params.gravity = android.view.Gravity.TOP or android.view.Gravity.LEFT
                params.leftMargin = rect.left; params.topMargin = rect.top; wrapper.layoutParams = params
                // Apply the same bounds immediately; a visible child must never use its old rectangle.
                wrapper.measure(View.MeasureSpec.makeMeasureSpec(rect.width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(rect.height, View.MeasureSpec.EXACTLY))
                wrapper.layout(rect.left, rect.top, rect.right, rect.bottom)
            }
            wrapper.visibility = View.VISIBLE
        }
        if (fallback) applyPageVisibility()
    }
    private fun pageLabel(record: Policy.State) = if (record.page == Policy.ALL_PAGES) "Todas as páginas"
        else "Página ${Policy.effectivePage(record.page, pageCount) + 1}"
    private fun horizontal(provider: AppWidgetProviderInfo) = provider.resizeMode and AppWidgetProviderInfo.RESIZE_HORIZONTAL != 0
    private fun updateWidths() {
        val density = activity.resources.displayMetrics.density.coerceAtLeast(0.1f)
        val available = floor((view.width - view.paddingLeft - view.paddingRight) / density).toInt()
        if (available <= 0) return
        state.widgets.forEach { record ->
            if (wrappers[record.active]?.parent !== view) return@forEach
            val widget = shown[record.active] ?: return@forEach
            val provider = renderedProviders[record.active] ?: return@forEach
            val minimum = ceil((if (provider.minResizeWidth > 0) provider.minResizeWidth else provider.minWidth) / density).toInt()
            val maximum = if (Build.VERSION.SDK_INT >= 31) floor(provider.maxResizeWidth / density).toInt() else 0
            val width = Policy.widthFor(available, record.widthPercent, minimum, maximum, horizontal(provider))
            val params = widget.layoutParams as LinearLayout.LayoutParams
            val pixels = (width * density).roundToInt().coerceAtMost(view.width - view.paddingLeft - view.paddingRight)
            val gravity = when(record.alignment) {
                "start" -> android.view.Gravity.START
                "end" -> android.view.Gravity.END
                else -> android.view.Gravity.CENTER_HORIZONTAL
            }
            // Only change layout when needed; the host receives measured size in its existing listener.
            if (params.width != pixels || params.gravity != gravity) {
                params.width = pixels; params.gravity = gravity; widget.layoutParams = params
            }
        }
    }

    fun manage() {
        if (!journalReadable) { message("Registro de widgets indisponível. Nenhum vínculo foi removido."); return }
        if (state.widgets.isEmpty() && state.canAdd()) { pick(); return }
        val ui = LauncherSettingsUi(activity, design)
        val content = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        val dialog = AlertDialog.Builder(ui.context).setTitle("Widgets externos · ${state.widgets.size}/${Policy.MAX_WIDGETS}")
            .setView(android.widget.ScrollView(ui.context).apply { addView(content) })
            .setNegativeButton("Fechar", null).create()
        state.widgets.forEachIndexed { index, record ->
            val size = record.cell?.let { "${it.wide} × ${it.tall} células" } ?: "${record.height} dp"
            ui.append(content, ui.navigationRow("▣", "${index + 1}. ${label(record.active)} · $size · ${pageLabel(record)}") {
                dialog.dismiss(); manageActive(record.active)
            })
        }
        if (state.canAdd()) ui.append(content, ui.navigationRow("+", "Adicionar widget externo") { dialog.dismiss(); pick() })
        if (state.transaction.pending > 0) {
            if (info(state.transaction.pending) != null) ui.append(content, ui.navigationRow("↻", "Retomar adição pendente", "Continuar configuração já vinculada") {
                dialog.dismiss()
                if (info(state.transaction.pending) != null) configure() else message("Vínculo indisponível; cancele a adição e tente novamente")
            })
            ui.append(content, ui.navigationRow("×", "Cancelar adição pendente") {
                clearPending(); dialog.dismiss(); manage()
            })
        }
        dialog.show(); ui.style(dialog)
    }
    private fun label(id: Int): String = LauncherWidgetPreviewPolicy.label(runCatching {
        info(id)?.loadLabel(activity.packageManager)
    }.getOrNull())
    private fun bounds(provider: AppWidgetProviderInfo): Policy.HeightBounds {
        val density = activity.resources.displayMetrics.density.coerceAtLeast(0.1f)
        val max = if (Build.VERSION.SDK_INT >= 31) floor(provider.maxResizeHeight / density).toInt() else 0
        return Policy.heightBounds(ceil(provider.minHeight / density).toInt(),
            ceil(provider.minResizeHeight / density).toInt(), max,
            provider.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL != 0)
    }
    private fun manageActive(id: Int) {
        val record = state.record(id) ?: return
        val range = info(id)?.let(::bounds)
        val adjustable = range?.adjustable == true
        val title = if (range == null) "Widget indisponível" else
            "${label(id)} · ${record.cell?.let { "${it.wide} × ${it.tall} células" } ?: "${range.clamp(record.height)} dp"}"
        val ui = LauncherSettingsUi(activity, design)
        val content = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        val dialog = AlertDialog.Builder(ui.context).setTitle(title).setView(content)
            .setNegativeButton("Fechar", null).create()
        if (record.cell != null) {
            val status = when {
                !Policy.visible(record, page, pageCount) -> "Posição guardada em ${pageLabel(record)}."
                wrappers[id]?.parent === gridLayer -> "Encaixe na grade; aparece quando todas as células estão visíveis."
                else -> "Na área de widgets: a posição guardada não cabe ou está ocupada."
            }
            ui.append(content, ui.label(status, 13f, true))
        }
        if (adjustable && range != null) ui.append(content, ui.navigationRow("↕", if (record.cell == null) "Redimensionar altura" else "Altura na área de widgets") {
            dialog.dismiss(); resizeDialog(id, range)
        })
        else ui.append(content, ui.label("Altura fixa ou widget indisponível.", 13f, true))
        ui.append(content, ui.navigationRow("▦", "Página, largura e alinhamento", pageLabel(record)) {
            dialog.dismiss(); placementDialog(id)
        })
        if (desktopMode() && !drawer && gridResizable(info(id))) ui.append(content, ui.navigationRow("▦", "Posicionar nas células da HOME", record.cell?.let { "${it.wide} × ${it.tall} células" } ?: "Página atual") {
            dialog.dismiss(); chooseGridSize(id)
        })
        if (record.cell != null && wrappers[id]?.parent === gridLayer && wrappers[id]?.visibility == View.VISIBLE && !drawer) {
            ui.append(content, ui.navigationRow("↔", "Editar diretamente na HOME", "Mover e redimensionar pela borda") {
                dialog.dismiss(); beginGridEdit(id)
            })
        }
        if (record.cell != null) ui.append(content, ui.navigationRow("↩", "Voltar à área de widgets") {
            if (save(state.placeCell(id, page, null))) { render(force = true); dialog.dismiss(); manage() }
            else message("Não foi possível salvar a posição")
        })
        if (shown[id] == null) ui.append(content, ui.navigationRow("↻", "Tentar carregar novamente", "Preserva o vínculo e a posição") {
            dialog.dismiss(); render(force = true); manageActive(id)
        })
        val index = state.widgets.indexOf(record)
        if (index > 0) ui.append(content, ui.navigationRow("↑", "Mover para cima") {
            if (save(state.move(id, -1))) { render(force = true); dialog.dismiss(); manage() }
            else message("Não foi possível salvar a posição")
        })
        if (index < state.widgets.lastIndex) ui.append(content, ui.navigationRow("↓", "Mover para baixo") {
            if (save(state.move(id, 1))) { render(force = true); dialog.dismiss(); manage() }
            else message("Não foi possível salvar a posição")
        })
        ui.append(content, ui.navigationRow("×", "Remover widget") {
            val confirm = AlertDialog.Builder(ui.context).setTitle("Remover widget?")
                .setMessage("O aplicativo de origem não será removido.")
                .setPositiveButton("Remover") { _, _ -> remove(id); dialog.dismiss() }
                .setNegativeButton("Cancelar", null).create()
            confirm.show(); ui.style(confirm)
        })
        dialog.show(); ui.style(dialog)
    }
    private fun availableCells(id: Int, wide: Int, tall: Int): List<LauncherWidgetGridPolicy.Cell> {
        val used = occupiedSlots() + state.widgets.filter { it.active != id && Policy.visible(it, page, pageCount) }
            .flatMap { record -> record.cell?.let { LauncherWidgetGridPolicy.slots(it, gridColumns()) }.orEmpty() }
        return LauncherWidgetGridPolicy.choices(used, gridColumns(), wide, tall)
    }
    private fun beginGridEdit(id: Int) {
        cancelGridEdit()
        val target = grid ?: return
        val layer = gridLayer ?: return
        val initial = state.record(id)?.cell ?: return
        val provider = info(id) ?: return
        if (drawer || !desktopMode() || !started || target.isLayoutRequested || !gridResizable(provider)) return
        val sourcePage = page; val columns = gridColumns()
        val viewport = LauncherWidgetGridPolicy.Rect(target.paddingLeft, target.paddingTop, target.width-target.paddingRight, target.height-target.paddingBottom)
        val visible = (0 until target.childCount).mapNotNull { i ->
            val slot = LauncherGridPolicy.logical(target.firstVisiblePosition+i, LauncherWidgetGridPolicy.SLOTS, columns)
            val child = target.getChildAt(i)
            if (slot < 0) null else slot to LauncherWidgetGridPolicy.Rect(child.left,child.top,child.right,child.bottom)
        }.toMap()
        val candidates = linkedMapOf<LauncherWidgetGridPolicy.Cell, LauncherWidgetGridPolicy.Rect>()
        for (wide in 1..LauncherWidgetGridPolicy.MAX_SPAN) for (tall in 1..LauncherWidgetGridPolicy.MAX_SPAN) {
            for (cell in availableCells(id,wide,tall)) {
                val slots = LauncherWidgetGridPolicy.slots(cell,columns) ?: continue
                val rect = LauncherWidgetGridPolicy.rectangle(slots,visible,viewport) ?: continue
                if (LauncherWidgetGridPolicy.fits(rect.width,rect.height,
                        if (provider.minResizeWidth > 0) provider.minResizeWidth else provider.minWidth,
                        if (provider.minResizeHeight > 0) provider.minResizeHeight else provider.minHeight,
                        if (Build.VERSION.SDK_INT >= 31) provider.maxResizeWidth else 0,
                        if (Build.VERSION.SDK_INT >= 31) provider.maxResizeHeight else 0)) candidates[cell] = rect
            }
        }
        if (initial !in candidates) { message("O widget precisa estar totalmente visível para editar."); return }
        val editor = LauncherWidgetGridEditor(activity, design, initial, candidates, { cancelGridEdit() }) { cell ->
            cancelGridEdit()
            if (drawer || !desktopMode() || page != sourcePage || columns != gridColumns() ||
                state.record(id)?.cell != initial || cell !in availableCells(id,cell.wide,cell.tall) || !gridResizable(info(id))) {
                message("A grade mudou. Tente novamente.")
            } else if (save(state.placeCell(id,sourcePage,cell))) { render(force = true) }
            else message("Não foi possível salvar a posição")
        }
        gridEditor = editor
        layer.addView(editor, FrameLayout.LayoutParams(-1,-1))
    }
    private fun chooseGridSize(id: Int) {
        if (drawer || !desktopMode() || !gridResizable(info(id))) return
        val sourcePage = page; val columns = gridColumns()
        val sizes = (1..LauncherWidgetGridPolicy.MAX_SPAN).flatMap { h ->
            (1..LauncherWidgetGridPolicy.MAX_SPAN).map { w -> w to h }
        }.filter { (w,h) -> availableCells(id,w,h).isNotEmpty() }
        val ui = LauncherSettingsUi(activity, design)
        if (sizes.isEmpty()) { ui.help("Posicionar widget", "Não há células livres nesta página."); return }
        ui.choices("Tamanho na grade (largura × altura)", sizes.map { "${it.first} × ${it.second} células" }) { index ->
            if (page != sourcePage || gridColumns() != columns || drawer || !desktopMode()) return@choices
            val (w,h) = sizes[index]
            val positions = availableCells(id,w,h)
            if (positions.isEmpty()) { message("As células não estão mais disponíveis"); return@choices }
            ui.choices("Página ${sourcePage + 1} · posição", positions.map { "Linha ${it.slot / columns + 1} de baixo, coluna ${it.slot % columns + 1}" }) { selected ->
                val cell = positions[selected]
                if (page != sourcePage || gridColumns() != columns || drawer || !desktopMode() ||
                    !gridResizable(info(id)) || cell !in availableCells(id,w,h)) message("A grade mudou. Tente novamente.")
                else if (save(state.placeCell(id, sourcePage, cell))) {
                    render(force = true)
                    message("Posição salva. Se não couber, o widget permanece na área de widgets.")
                } else message("Não foi possível salvar a posição")
            }
        }
    }
    private fun placementDialog(id: Int) {
        val record = state.record(id) ?: return
        val ui = LauncherSettingsUi(activity, design)
        val content = ui.column().apply { setPadding(ui.dp(18), ui.dp(8), ui.dp(18), ui.dp(8)) }
        val canResize = info(id)?.let(::horizontal) == true
        val pages = listOf("Todas as páginas") + (1..pageCount).map { "Página $it" }
        val pageSelector = android.widget.Spinner(ui.context).apply {
            adapter = android.widget.ArrayAdapter(ui.context, android.R.layout.simple_spinner_dropdown_item, pages)
            setSelection(Policy.effectivePage(record.page, pageCount) + 1)
            contentDescription = "Página do widget"
        }
        content.addView(ui.label("Exibir em", 15f)); content.addView(pageSelector)
        val widthLabel = ui.label("", 15f)
        val widthSlider = SeekBar(ui.context).apply {
            max = 75; progress = record.widthPercent - 25; isEnabled = canResize
            contentDescription = "Largura do widget em porcentagem"
        }
        fun updateLabel() { widthLabel.text = if (canResize) "Largura: ${25 + widthSlider.progress}% (limitada pelo provedor)" else "Largura fixa ou widget indisponível" }
        widthSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) = updateLabel()
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        updateLabel(); content.addView(widthLabel); content.addView(widthSlider)
        val alignments = listOf("start", "center", "end")
        val alignSelector = android.widget.Spinner(ui.context).apply {
            adapter = android.widget.ArrayAdapter(ui.context, android.R.layout.simple_spinner_dropdown_item, listOf("Esquerda", "Centro", "Direita"))
            setSelection(alignments.indexOf(record.alignment).coerceAtLeast(0)); isEnabled = canResize
            contentDescription = "Alinhamento do widget"
        }
        content.addView(ui.label("Alinhamento", 15f)); content.addView(alignSelector)
        content.addView(ui.label("Ao salvar aqui, o widget volta à área acima da grade. Se a página deixar de existir, aparece na última página disponível.", 13f, true))
        val dialog = AlertDialog.Builder(ui.context).setTitle("Posição do widget")
            .setView(android.widget.ScrollView(ui.context).apply { addView(content) })
            .setNegativeButton("Cancelar", null).setPositiveButton("Salvar", null).create()
        dialog.setOnShowListener {
            ui.style(dialog)
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val current = state.record(id) ?: run { dialog.dismiss(); return@setOnClickListener }
                val resize = info(id)?.let(::horizontal) == true && canResize
                val next = state.place(id, (pageSelector.selectedItemPosition - 1).coerceIn(Policy.ALL_PAGES, pageCount - 1),
                    if (resize) widthSlider.progress + 25 else current.widthPercent,
                    if (resize) alignments[alignSelector.selectedItemPosition.coerceIn(0, 2)] else current.alignment)
                if (save(next)) { render(force = true); dialog.dismiss() } else message("Não foi possível salvar a posição")
            }
        }
        dialog.show()
    }
    private fun resizeDialog(id: Int, range: Policy.HeightBounds) {
        val record = state.record(id) ?: return
        val ui = LauncherSettingsUi(activity, design)
        val dp = { n: Int -> ui.dp(n) }
        val content = LinearLayout(ui.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(12))
        }
        val label = ui.label("", 17f)
        val slider = SeekBar(ui.context).apply {
            max = range.maximum - range.minimum
            progress = range.clamp(record.height) - range.minimum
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
                        val currentRange = if (state.record(id) != null) info(id)?.let(::bounds) else null
                        if (currentRange == null || !currentRange.adjustable) {
                            message("Widget não permite redimensionamento"); dismiss()
                        } else if (save(state.resize(id, currentRange.clamp(range.minimum + slider.progress)))) {
                            render(force = true); dismiss()
                        } else message("Não foi possível salvar a altura")
                    }
                }
            }.show()
    }
    private fun pick() {
        if (!state.canAdd() || !journalReadable || pickerDialog?.isShowing == true || activity.isFinishing || activity.isDestroyed) return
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
        val search = ui.searchField("Buscar widget")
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
        if (!state.canAdd() || !journalReadable) return
        val id = runCatching { host.allocateAppWidgetId() }.getOrDefault(Policy.NONE)
        if (id <= 0) { message("Não foi possível reservar o widget"); return }
        val height = bounds(provider).initial
        if (!save(state.copy(transaction = Policy.State(pending = id, stage = Policy.Stage.BIND,
                provider = provider.provider.flattenToString(), height = height, page = page)))) {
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
        val provider = info(state.transaction.pending) ?: run { abort("Widget indisponível"); return }
        if (provider.configure == null) { complete(); return }
        if (!save(state.copy(transaction = state.transaction.copy(stage = Policy.Stage.CONFIG)))) { abort("Não foi possível salvar a configuração"); return }
        try { host.startAppWidgetConfigureActivityForResult(activity, state.transaction.pending, 0, Policy.REQUEST_CONFIG, null) }
        catch (_: Exception) { abort("Configuração do widget indisponível") }
    }
    fun onResult(request: Int, result: Int, data: Intent?): Boolean {
        if (request != Policy.REQUEST_BIND && request != Policy.REQUEST_CONFIG) return false
        // Ignore late or unrelated callbacks; never trust an ID supplied by another activity.
        if (!Policy.accepts(state.transaction, request, null)) return true
        val returnedId = data?.takeIf { it.hasExtra(AppWidgetManager.EXTRA_APPWIDGET_ID) }
            ?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, Policy.NONE)
        when (Policy.resultAction(state.transaction, request, returnedId, result == Activity.RESULT_OK)) {
            Policy.ResultAction.IGNORE -> return true
            Policy.ResultAction.CANCEL -> { clearPending(); return true }
            Policy.ResultAction.ADVANCE -> if (request == Policy.REQUEST_BIND) configure() else complete()
        }
        return true
    }
    private fun complete() {
        if (info(state.transaction.pending) == null) { abort("Vínculo não confirmado pelo Android"); return }
        if (!save(state.complete())) { abort("Não foi possível salvar o widget"); return }
        startIfNeeded()
        render(force = true)
    }
    private fun abort(text: String) { clearPending(); message(text) }
    private fun clearPending() {
        val id = state.transaction.pending
        if (id <= 0) return
        if (!save(state.copy(transaction = Policy.State()))) { message("Não foi possível cancelar a adição"); return }
        delete(id); stopIfEmpty(); render(force = true)
    }
    private fun remove(id: Int) {
        if (state.record(id) == null) return
        if (!save(state.remove(id))) { message("Não foi possível salvar a remoção"); return }
        delete(id); stopIfEmpty(); render(force = true)
    }
    /** Clear only the launcher-owned widget journal, then release its own IDs. */
    fun restoreDefaults(): Boolean {
        val ids = state.widgets.map { it.active } + state.transaction.pending
        if (!save(Policy.Collection())) return false
        ids.filter { it > 0 }.distinct().forEach(::delete)
        stopIfEmpty(); render(force = true)
        return true
    }
    private fun stopIfEmpty() {
        if (state.widgets.isEmpty() && state.transaction.pending <= 0) {
            if (listening) runCatching { host.stopListening() }
            listening = false
        }
    }
    fun render(force: Boolean = false, retryMissing: Boolean = false) {
        // On resume, retry a host that failed to start, without duplicating a live listener.
        startIfNeeded()
        // Keep the existing host views on ordinary HOME refreshes. Rebuild wrappers only for
        // changed records, provider availability changes or an explicit retry.
        val providers = state.widgets.associate { it.active to info(it.active) }
        val previousProviders = renderedProviders
        renderedProviders = providers
        val sameProviders = providers.mapValues { it.value?.provider } == previousProviders.mapValues { it.value?.provider }
        if (!force && rendered == state.widgets && sameProviders && (!retryMissing || state.widgets.all {
                providers[it.active] == null || shown.containsKey(it.active) })) {
            if (retryMissing) applyPageVisibility()
            return
        }
        val retained = shown.filter { (id, _) -> Policy.reuseView(previousProviders[id]?.provider?.flattenToString(),
            providers[id]?.provider?.flattenToString(), true) }
        // Detach retained views before destroying wrappers; keep their size listeners.
        retained.values.forEach { (it.parent as? android.view.ViewGroup)?.removeView(it) }
        cancelGridEdit()
        gridRejected.clear(); gridLayer?.removeAllViews(); view.removeAllViews(); shown.clear(); wrappers.clear(); rendered = state.widgets.toList()
        val dp = { n: Int -> LauncherDesign.dp(activity, n) }
        state.widgets.forEach { record ->
            val id = record.active
            val provider = providers[id]
            val title = TextView(activity).apply {
                text = "${label(id)} · gerenciar"; textSize = 13f; setTextColor(design.primary)
                minHeight = dp(48); gravity = android.view.Gravity.CENTER_VERTICAL
                setOnClickListener { manageActive(id) }; isFocusable = true
            }
            val wrapper = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            wrappers[id] = wrapper
            view.addView(wrapper, LinearLayout.LayoutParams(-1, -2))
            wrapper.addView(title, LinearLayout.LayoutParams(-1, -2))
            val reused = retained[id]
            val widget = reused ?: provider?.let { runCatching { host.createView(activity, id, it) }
                .onFailure { error -> AppDiagnostics.launcherFailure("widgetCreate", error) }.getOrNull() }
            if (widget == null) {
                wrapper.addView(TextView(activity).apply { text = "Widget indisponível. Abra Gerenciar para removê-lo."; setTextColor(design.muted) })
            } else {
                shown[id] = widget
                wrapper.addView(widget, LinearLayout.LayoutParams(-1, dp(provider?.let { bounds(it).clamp(record.height) } ?: record.height)))
                if (reused != null) return@forEach
                var lastWidth = 0
                var lastHeight = 0
                widget.addOnLayoutChangeListener { _, left, top, right, bottom, _, _, _, _ ->
                    if (shown[id] !== widget) return@addOnLayoutChangeListener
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
        }
        applyPageVisibility()
    }
}
