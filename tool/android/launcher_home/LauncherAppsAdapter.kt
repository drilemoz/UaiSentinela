package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/** Shared HOME/drawer adapter. Owns cell data, binding and recycling; no Activity navigation. */
internal class LauncherAppsAdapter(
    private val context: Context,
    private val icons: LauncherIcons,
    private val workspaceFolderHover: LauncherWorkspaceFolderHover,
    private val sparseMode: () -> Boolean,
    private val columns: () -> Int,
    private val renderState: () -> RenderState,
    private val wallpaperLabel: (TextView, Int) -> Unit,
) : BaseAdapter() {
    data class RenderState(
        val design: LauncherDesign,
        val appearance: LauncherAppearance,
        val drawer: Boolean,
        val compact: Boolean,
        val wallpaperVisible: Boolean,
        val organizing: Boolean,
        val gridRowHeight: Int,
        val drawerRowLayout: LauncherGridPolicy.DrawerRows?,
        val appsByComponent: Map<ComponentName, LauncherApp>,
        val iconSize: Int,
        val labelSize: Int,
        val listDrawer: Boolean,
    )

    private fun dp(value: Int) = LauncherDesign.dp(context, value)

    var items = emptyList<LauncherApp>()
        private set
    var drawerResults = emptyList<LauncherApp>()
        private set
    var cells = emptyList<LauncherApp?>()
        private set
    var cellComponents = emptyList<ComponentName?>()
        private set
    var cellFolders = emptyList<LauncherFolder?>()
        private set
    fun submitDrawer(results: List<LauncherApp>, page: List<LauncherApp>) {
        drawerResults = results
        items = page
        notifyDataSetChanged()
    }

    fun submitWorkspace(items: List<LauncherApp>, components: List<ComponentName?>,
                        apps: Map<ComponentName, LauncherApp>, folders: Map<ComponentName, LauncherFolder>) {
        this.items = items
        cellComponents = components
        cells = components.map { key -> key?.let { apps[it] } }
        cellFolders = components.map { key -> key?.let { folders[it] } }
        notifyDataSetChanged()
    }

    fun boundFolder(grid: GridView, tile: View, position: Int): LauncherFolder? {
        if (grid.indexOfChild(tile) != position - grid.firstVisiblePosition) return null
        val bound = tile as? LauncherGridTile ?: return null
        if (bound.boundPosition != position) return null
        val id = bound.boundFolderId ?: return null
        return folderAt(position)?.takeIf { it.id == id }
    }
    private val sparse: Boolean get() = sparseMode()
    fun logicalPosition(position: Int) = if (sparse) LauncherGridPolicy.logical(position, cells.size, columns()) else position
    override fun getCount() = if (sparse) LauncherGridPolicy.paddedCount(cells.size, columns()) else items.size
    private fun folderAt(position: Int) = if (sparse) cellFolders.getOrNull(logicalPosition(position)) else items.getOrNull(position)?.folder
    override fun getItem(position: Int) = if (sparse) cells.getOrNull(logicalPosition(position)) else items.getOrNull(position)?.takeIf { it.folder == null }
    override fun getItemId(position: Int) = position.toLong()
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val state = renderState()
        val design = state.design
        val appearance = state.appearance
        val drawer = state.drawer
        val compact = state.compact
        val wallpaperVisible = state.wallpaperVisible
        val organizing = state.organizing
        val gridRowHeight = state.gridRowHeight
        val drawerRowLayout = state.drawerRowLayout
        val appsByComponent = state.appsByComponent
        val tile = (convertView as? LauncherGridTile) ?: LauncherGridTile(context).apply {
            gravity = Gravity.CENTER
            background = design.interactive(context, android.graphics.Color.TRANSPARENT, radius = 14, outlined = false)
            tag = Color.TRANSPARENT
            minimumHeight = dp(48)
            setPadding(dp(4), dp(if (compact || sparse) 3 else 6), dp(4), dp(if (compact || sparse) 3 else 6))
            addView(android.widget.FrameLayout(context).apply {
                addView(ImageView(context), android.widget.FrameLayout.LayoutParams(-1, -1))
            }, LinearLayout.LayoutParams(dp(state.iconSize), dp(state.iconSize)))
            addView(TextView(context).apply { text = ""; textSize = 12f; setTextColor(design.text) }.apply { gravity = Gravity.CENTER; maxLines = 2; minLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END }, LinearLayout.LayoutParams(-1, -2))
        }
        // GridView can recycle a pressed view into a different logical cell.
        workspaceFolderHover.resetRecycled(tile)
        tile.isPressed = false
        tile.isSelected = false
        tile.isActivated = false
        tile.jumpDrawablesToCurrentState()
        val isList = state.listDrawer
        tile.orientation = if (isList) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        tile.gravity = if (isList) Gravity.CENTER_VERTICAL else Gravity.CENTER
        tile.layoutParams = android.widget.AbsListView.LayoutParams(-1, gridRowHeight.coerceAtLeast(dp(48)))
        val plan = if (drawer && !isList) drawerRowLayout else null
        val verticalPad = plan?.padding ?: dp(if (compact || sparse) 3 else 6)
        tile.setPadding(dp(4), verticalPad, dp(4), verticalPad)
        val app = getItem(position)
        tile.boundPosition = position
        tile.boundComponent = app?.component
        val folder = folderAt(position)
        tile.boundFolderId = folder?.id
        val tileColor = LauncherOpacityPolicy.homeColor(appearance.homeTileOpacity, wallpaperVisible, design.raised, app != null || folder != null, drawer)
        if (tile.tag != tileColor) {
            tile.background = design.interactive(context, tileColor, radius = 14, outlined = false)
            tile.tag = tileColor
        }
        val frame = tile.getChildAt(0) as android.widget.FrameLayout
        val image = frame.getChildAt(0) as ImageView
        LauncherWorkspaceFolderPreview.clear(frame, icons)
        val caption = tile.getChildAt(1) as TextView
        val renderedIcon = plan?.icon ?: dp(state.iconSize)
        frame.layoutParams = LinearLayout.LayoutParams(renderedIcon, renderedIcon).apply { if (isList) marginEnd = dp(12) }
        caption.layoutParams = if (isList) LinearLayout.LayoutParams(0, -2, 1f) else LinearLayout.LayoutParams(-1, -2)
        caption.gravity = if (isList) Gravity.CENTER_VERTICAL else Gravity.CENTER
        caption.textSize = state.labelSize.toFloat()
        caption.includeFontPadding = plan == null
        caption.minLines = if (isList) 1 else plan?.lines ?: 2
        caption.maxLines = plan?.lines ?: 2
        if (folder != null) {
            icons.unbind(image)
            image.setImageDrawable(null)
            image.visibility = View.INVISIBLE
            LauncherWorkspaceFolderPreview.show(frame, folder, renderedIcon, design, icons, appsByComponent)
            caption.text = folder.name
            wallpaperLabel(caption, design.text)
            caption.visibility = if (drawer || appearance.showLabels) View.VISIBLE else View.GONE
            tile.contentDescription = "Pasta ${folder.name}, ${folder.members.size} atalhos"
            tile.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
            return tile
        }
        if (app == null) {
            tile.isPressed = false
            if (!organizing) { tile.background = null; tile.tag = null }
            // Invalidate asynchronous icon binding before recycling a tile into a vacant cell.
            icons.unbind(image)
            val logical = logicalPosition(position)
            val vacant = logical >= 0 && cellComponents.getOrNull(logical) == null
            image.setImageDrawable(null)
            image.visibility = if (organizing && logical >= 0) View.VISIBLE else View.INVISIBLE
            if (organizing) image.setImageResource(if (vacant) android.R.drawable.ic_input_add else android.R.drawable.sym_def_app_icon)
            caption.text = if (organizing && logical >= 0 && !vacant) "Indisponível" else ""
            wallpaperLabel(caption, design.muted)
            caption.visibility = if (drawer || appearance.showLabels) View.VISIBLE else View.GONE
            tile.contentDescription = if (organizing && logical >= 0) "Posição ${logical + 1}: ${if (vacant) "vazia" else "indisponível"}" else null
            tile.importantForAccessibility = if (organizing && logical >= 0) View.IMPORTANT_FOR_ACCESSIBILITY_YES else View.IMPORTANT_FOR_ACCESSIBILITY_NO
            return tile
        }
        image.visibility = View.VISIBLE
        tile.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
        val module = app.module
        icons.bind(image, app.component, renderedIcon)
        (tile.getChildAt(1) as TextView).apply {
            text = app.label
            wallpaperLabel(this, design.text)
            visibility = if (drawer || appearance.showLabels) View.VISIBLE else View.GONE
        }
        tile.contentDescription = app.label
        if (module != null) tile.contentDescription = "${app.label}, módulo do Sentinela"
        return tile
    }
}
