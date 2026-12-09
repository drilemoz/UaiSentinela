package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.ComponentName
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.GridView
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView

/** Shared local picker. Stable keys keep a draft selection independent of the visible filter. */
internal object LauncherAppNamesDialog {
    data class Item(val key: String, val label: String, val component: ComponentName?, val accessibleLabel: String = label)
    private fun item(app: LauncherApp) = Item(app.component.flattenToString(), app.label, app.component)

    fun show(activity: Activity, design: LauncherDesign, apps: List<LauncherApp>, title: String = "Nomes dos aplicativos", originalIcons: Boolean = false, onSelect: (LauncherApp) -> Unit) {
        val byKey = apps.associateBy { it.component.flattenToString() }
        showItems(activity, design, apps.map(::item), title, originalIcons = originalIcons) { row -> byKey[row.key]?.let(onSelect) }
    }

    fun showMultiple(activity: Activity, design: LauncherDesign, apps: List<LauncherApp>, title: String,
                     capacity: Int, onConfirm: (List<ComponentName>) -> Unit) {
        showPicker(activity, design, apps.map(::item), title, capacity, null, null) { rows ->
            onConfirm(rows.mapNotNull { it.component })
        }
    }

    fun showItems(activity: Activity, design: LauncherDesign, rows: List<Item>, title: String,
                  extraLabel: String? = null, extraAction: (() -> Unit)? = null, onLongPress: ((Item) -> Unit)? = null, backgroundOpacity: Int = 100, originalIcons: Boolean = false, folderGrid: Boolean = false, expandedFolder: Boolean = false, folderSurface: Boolean = expandedFolder, onSelect: (Item) -> Unit) {
        showPicker(activity, design, rows, title, null, extraLabel, extraAction, onLongPress, backgroundOpacity, originalIcons, folderGrid, expandedFolder, folderSurface) { selected ->
            selected.firstOrNull()?.let(onSelect)
        }
    }

    private fun showPicker(activity: Activity, design: LauncherDesign, rows: List<Item>, title: String,
                           capacity: Int?, extraLabel: String?, extraAction: (() -> Unit)?, onLongPress: ((Item) -> Unit)? = null, backgroundOpacity: Int = 100, originalIcons: Boolean = false, folderGrid: Boolean = false, expandedFolder: Boolean = false, folderSurface: Boolean = expandedFolder, onConfirm: (List<Item>) -> Unit) {
        require(!folderSurface || capacity == null)
        val ui = LauncherSettingsUi(activity, design)
        lateinit var dialog: Dialog
        val root = ui.column().apply {
            setPadding(ui.dp(if (folderSurface) 12 else 14), ui.dp(if (folderSurface) 12 else 8), ui.dp(if (folderSurface) 12 else 14), ui.dp(if (folderSurface) 12 else 8)); isFocusableInTouchMode = true
        }
        if (folderSurface) {
            if (expandedFolder) root.setBackgroundColor(design.surface)
            LauncherExpandedFolder.header(ui, root, title, extraAction?.let { action -> { dialog.dismiss(); action() } }) { dialog.dismiss() }
        }
        val search = if (folderSurface) null else ui.searchField("Buscar aplicativo").also { root.addView(it) }
        val count = ui.label("", 13f, true).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        root.addView(count)
        val iconSize = if (folderSurface && folderGrid) 64 else 40
        val loader = LauncherIcons(activity, ui.dp(iconSize).coerceIn(1, LauncherIconRasterPolicy.MAX_PIXELS), LauncherAppearance.read(activity).iconPack, individual = !originalIcons, budgetLimit = LauncherMemoryPolicy.PICKER_BUDGET)
        val collator = java.text.Collator.getInstance()
        val sorted = if (folderGrid || folderSurface) rows else rows.sortedWith { a, b -> collator.compare(a.label, b.label) }
        val indexed = LauncherDrawerPolicy.index(sorted, { it.label }, { "" })
        var items = sorted
        val selected = linkedMapOf<String, Item>()
        val screenWidth = activity.resources.configuration.screenWidthDp
        val folderColumns = if (folderSurface) LauncherFolderPolicy.compactColumns((screenWidth * (if (expandedFolder) 1f else .94f)).toInt() - 24) else LauncherFolderPolicy.columns((screenWidth * .82f).toInt())
        val density = activity.resources.displayMetrics.density
        val folderRowDp = iconSize + 8 + 4 + kotlin.math.ceil(ui.label("", 12f).lineHeight * 2 / density).toInt()
        val folderGapDp = 6
        val list: AbsListView = if (folderGrid) GridView(ui.context).apply {
            numColumns = folderColumns
            horizontalSpacing = ui.dp(4); verticalSpacing = ui.dp(if (folderSurface) folderGapDp else 4)
            if (folderSurface) {
                isVerticalScrollBarEnabled = true
                scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
                setSelector(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
            }
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            gravity = Gravity.CENTER
        } else ListView(ui.context).apply { divider = null }
        val adapter = object : BaseAdapter() {
            override fun getCount() = items.size
            override fun getItem(position: Int) = items[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                if (folderGrid) {
                    val cell = convertView as? LinearLayout ?: ui.column().apply {
                        gravity = Gravity.CENTER; minimumHeight = ui.dp(if (folderSurface) folderRowDp else 80)
                        if (folderSurface) layoutParams = AbsListView.LayoutParams(-1, ui.dp(folderRowDp))
                        setPadding(ui.dp(2), ui.dp(if (folderSurface) 4 else 6), ui.dp(2), ui.dp(if (folderSurface) 4 else 6))
                        background = design.interactive(ui.context, if (folderSurface) android.graphics.Color.TRANSPARENT else design.raised, 12, false)
                        addView(ImageView(ui.context).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }, LinearLayout.LayoutParams(ui.dp(iconSize), ui.dp(iconSize)))
                        addView(ui.label("", 12f).apply {
                            gravity = Gravity.CENTER; maxLines = 2; minLines = 2
                            if (folderSurface) includeFontPadding = false
                            ellipsize = android.text.TextUtils.TruncateAt.END
                            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(4) })
                    }
                    val app = getItem(position)
                    val image = cell.getChildAt(0) as ImageView
                    if (app.component != null) loader.bind(image, app.component) else {
                        image.tag = null; image.setImageResource(android.R.drawable.sym_def_app_icon)
                    }
                    (cell.getChildAt(1) as TextView).text = app.label
                    cell.contentDescription = app.accessibleLabel
                    return cell
                }
                val row = convertView as? LinearLayout ?: LinearLayout(ui.context).apply {
                    gravity = Gravity.CENTER_VERTICAL; minimumHeight = ui.dp(56)
                    setPadding(ui.dp(8), ui.dp(6), ui.dp(8), ui.dp(6))
                    background = design.interactive(ui.context, design.raised, 12, false)
                    addView(ImageView(ui.context).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }, LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)))
                    addView(ui.label("", 15f).apply { maxLines = 2 }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = ui.dp(12) })
                    addView(ui.label("", 22f, true).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO })
                }
                val app = getItem(position)
                val checked = app.key in selected
                (row.getChildAt(1) as TextView).text = app.label
                val image = row.getChildAt(0) as ImageView
                if (app.component != null) loader.bind(image, app.component) else {
                    image.tag = null; image.setImageResource(android.R.drawable.sym_def_app_icon)
                }
                (row.getChildAt(2) as TextView).text = if (capacity == null) "›" else if (checked) "✓" else "○"
                row.contentDescription = app.accessibleLabel + if (capacity == null) "" else if (checked) ", selecionado" else ", não selecionado"
                return row
            }
        }
        list.adapter = adapter
        val limit = (activity.resources.displayMetrics.heightPixels * 0.42f).toInt().coerceAtLeast(ui.dp(120))
        val height = if (folderSurface && folderGrid) {
            val heightDp = LauncherFolderPreferencesPolicy.popupHeightDp(rows.size, folderColumns, activity.resources.configuration.screenHeightDp, folderRowDp, folderGapDp)
            val visibleRows = (heightDp + folderGapDp) / (folderRowDp + folderGapDp)
            if (visibleRows == 0) ui.dp(heightDp) else visibleRows * ui.dp(folderRowDp) + (visibleRows - 1) * ui.dp(folderGapDp)
        } else if (folderGrid) {
            val columns = folderColumns
            minOf(limit, ui.dp(((rows.size + columns - 1) / columns).coerceAtLeast(1) * 96))
        } else limit
        root.addView(list, if (expandedFolder) LinearLayout.LayoutParams(-1, 0, 1f) else LinearLayout.LayoutParams(-1, height))
        fun refreshCount() {
            val found = if (items.isEmpty()) "Nenhum aplicativo encontrado" else "${items.size} aplicativos"
            count.text = if (capacity == null) found else "$found · ${selected.size}/$capacity selecionados"
            count.visibility = if (folderSurface && items.isNotEmpty()) View.GONE else View.VISIBLE
        }
        fun filter() {
            val query = LauncherDrawerPolicy.normalize(search?.text?.toString().orEmpty())
            items = LauncherDrawerPolicy.filter(indexed, query)
            refreshCount(); adapter.notifyDataSetChanged(); list.setSelection(0)
        }
        search?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = filter()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        val builder = AlertDialog.Builder(ui.context).setTitle(title).setView(root)
            .setNegativeButton(if (capacity == null) "Fechar" else "Cancelar", null)
        if (capacity != null) builder.setPositiveButton("Adicionar") { _, _ -> onConfirm(selected.values.toList()) }
        if (extraLabel != null && extraAction != null) builder.setNeutralButton(extraLabel) { _, _ -> extraAction() }
        dialog = if (folderSurface) LauncherExpandedFolder.dialog(activity, root, design, expandedFolder) else builder.create()
        list.setOnItemClickListener { _, _, position, _ ->
            val row = items.getOrNull(position) ?: return@setOnItemClickListener
            if (capacity == null) { dialog.dismiss(); onConfirm(listOf(row)) }
            else {
                if (selected.containsKey(row.key)) selected.remove(row.key)
                else if (selected.size < capacity) selected[row.key] = row
                else android.widget.Toast.makeText(activity, "Limite de seleção atingido", android.widget.Toast.LENGTH_SHORT).show()
                refreshCount(); adapter.notifyDataSetChanged()
                (dialog as? AlertDialog)?.getButton(AlertDialog.BUTTON_POSITIVE)?.isEnabled = selected.isNotEmpty()
            }
        }
        if (onLongPress != null) list.setOnItemLongClickListener { _, _, position, _ ->
            val row = items.getOrNull(position) ?: return@setOnItemLongClickListener false
            if (row.component == null) return@setOnItemLongClickListener false
            dialog.dismiss(); onLongPress(row); true
        }
        dialog.setOnDismissListener { root.animate().cancel(); loader.destroy() }
        filter(); root.requestFocus()
        try {
            dialog.show()
            if (expandedFolder) LauncherExpandedFolder.expand(dialog, design) else if (folderSurface) LauncherExpandedFolder.popup(dialog, activity, design, backgroundOpacity) else ui.style(dialog as AlertDialog, backgroundOpacity)
            if (folderGrid && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                // Native dialog remains immediately usable; only its content is animated.
                root.alpha = 0.8f
                root.animate().alpha(1f).setDuration(150L).start()
            }
            if (capacity != null) (dialog as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
        } catch (error: RuntimeException) {
            loader.destroy(); throw error
        }
    }
}
