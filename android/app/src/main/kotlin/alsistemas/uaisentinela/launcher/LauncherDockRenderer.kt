package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.content.ComponentName
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/** Builds the dock; persistence and gesture dispatch remain with the owning activity. */
internal object LauncherDockRenderer {
    fun render(activity: Activity, dockRow: LinearLayout, components: List<ComponentName>,
        appsByComponent: Map<ComponentName, LauncherApp>, appearance: LauncherAppearance,
        design: LauncherDesign, organizing: Boolean, icons: LauncherIcons, drawerTag: Any,
        wallpaperLabel: (TextView, Int) -> Unit, ownsStream: () -> Boolean,
        openDrawer: () -> Unit, installDrawerGesture: (View) -> Unit,
        onAppClick: (LauncherApp, View) -> Unit, onAppHold: (LauncherApp, View) -> Unit,
        chooseDockApp: () -> Unit) {
        fun dp(value: Int) = LauncherDesign.dp(activity, value)
        fun label(value: String, size: Float, color: Int = design.text) = TextView(activity).apply {
            text = value; textSize = size; setTextColor(color)
        }
        fun dockCaption(text: String) = label(text, appearance.dockLabelSize.toFloat()).apply {
            wallpaperLabel(this, design.text)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        dockRow.removeAllViews()
        val stored = components
        // Keep five equally weighted slots, even when shortcuts are missing or removed.
        val slots = LauncherDockLayout.slots(stored)
        val iconHeight = dp(LauncherGridPolicy.dockSize(appearance.dockIconSize, appearance.iconSize))
        val dockPadding = dp(LauncherGridPolicy.spacing(appearance.dockGap, 4)) / 2
        val canAdd = (!appearance.desktop || organizing) && stored.size < LauncherDock.MAX_DOCK
        var addShown = false
        slots.forEachIndexed { index, key ->
            val app = key?.let { appsByComponent[key] }
            val tile = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }.apply {
                gravity = Gravity.CENTER
                minimumHeight = dp(56)
                setPadding(dockPadding, dp(3), dockPadding, dp(3))
                if (index == LauncherDockLayout.CENTER) {
                    tag = drawerTag
                    background = design.interactive(activity, Color.TRANSPARENT, radius = 14, outlined = false)
                    contentDescription = "Abrir aplicativos; deslize para cima"
                    isFocusable = true
                    addView(label("▦", (LauncherGridPolicy.dockSize(appearance.dockIconSize, appearance.iconSize) * 0.7f), design.text).apply {
                        gravity = Gravity.CENTER
                        wallpaperLabel(this, design.text)
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }, LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption("Aplicativos"), LinearLayout.LayoutParams(-1, -2))
                    setOnClickListener { openDrawer() }
                    installDrawerGesture(this)
                } else if (app != null) {
                    background = design.interactive(activity, Color.TRANSPARENT, radius = 14, outlined = false)
                    isFocusable = true
                    contentDescription = app.label
                    addView(ImageView(activity).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        // Width is determined by the weighted dock slot. Rasterize only after layout.
                        addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
                            val side = minOf(view.width - view.paddingLeft - view.paddingRight,
                                view.height - view.paddingTop - view.paddingBottom)
                            if (side > 0) icons.bind(view as ImageView, app.component, side)
                        }
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }, LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption(app.label), LinearLayout.LayoutParams(-1, -2))
                    tag = app.component
                    setOnClickListener {
                        if (!ownsStream()) {
                            onAppClick(app, this)
                        }
                    }
                    setOnLongClickListener {
                        if (!ownsStream()) {
                            onAppHold(app, this)
                        }
                        true
                    }
                } else if (key == null && canAdd && !addShown) {
                    addShown = true
                    isFocusable = true
                    background = design.interactive(activity, Color.TRANSPARENT, radius = 14, outlined = false)
                    contentDescription = "Adicionar aplicativo ao dock"
                    addView(label("+", 26f, design.text).apply {
                        gravity = Gravity.CENTER; wallpaperLabel(this, design.text)
                    }, LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption("Adicionar"), LinearLayout.LayoutParams(-1, -2))
                    setOnClickListener { chooseDockApp() }
                } else {
                    // Empty visual slot; do not delete unavailable stored shortcuts.
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    addView(View(activity), LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption(""), LinearLayout.LayoutParams(-1, -2))
                }
            }
            dockRow.addView(tile, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }
}
