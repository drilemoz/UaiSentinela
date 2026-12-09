package alsistemas.uaisentinela.launcher

import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

/** Renders HOME page controls; never changes the selected page or preferences. */
internal object LauncherHomePages {
    fun render(pageBar: LinearLayout, pageIndicator: Button, previousPage: Button, nextPage: Button,
               clockSurface: View, appearance: LauncherAppearance, drawer: Boolean, organizing: Boolean,
               count: Int, current: Int, loopPages: Boolean, dragging: Boolean) {
        if (drawer) {
            pageBar.visibility = View.GONE
            return
        }
        val policy = LauncherPageIndicatorPolicy
        val parent = pageBar.parent as? LinearLayout
        if (parent != null) {
            val above = policy.aboveGrid(appearance.pageIndicatorPosition, drawer)
            val barIndex = parent.indexOfChild(pageBar)
            val gridIndex = parent.indexOfChild(clockSurface)
            if (gridIndex >= 0 && barIndex >= 0 && (barIndex < gridIndex) != above) {
                val params = pageBar.layoutParams
                parent.removeView(pageBar)
                val destination = parent.indexOfChild(clockSurface) + (if (above) 0 else 1)
                parent.addView(pageBar, destination, params)
            }
        }
        pageBar.gravity = Gravity.CENTER_VERTICAL or (if (drawer) {
            if (appearance.desktop) Gravity.CENTER_HORIZONTAL else Gravity.START
        } else when (appearance.pageIndicatorAlignment) {
            "start" -> Gravity.START
            "end" -> Gravity.END
            else -> Gravity.CENTER_HORIZONTAL
        })
        // A weighted panel indicator would fill the row and defeat custom alignment.
        val centerParams = pageIndicator.layoutParams as LinearLayout.LayoutParams
        val weighted = !appearance.desktop && (drawer || appearance.pageIndicatorAlignment == "center")
        val width = if (weighted) 0 else -2
        val weight = if (weighted) 1f else 0f
        val height = if (drawer) LauncherDesign.dp(pageIndicator.context, 48) else -2
        if (centerParams.width != width || centerParams.weight != weight || centerParams.height != height) {
            centerParams.width = width; centerParams.weight = weight; centerParams.height = height
            pageIndicator.layoutParams = centerParams
        }
        val size = if (drawer) 14f else appearance.pageIndicatorSize.toFloat()
        if (pageIndicator.textSize != android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, size, pageIndicator.resources.displayMetrics)) {
            pageIndicator.textSize = size
        }
        pageBar.visibility = if (!drawer && policy.visible(appearance.pageIndicatorVisibility, appearance.desktop, count, organizing)) View.VISIBLE else View.GONE
        val loop = loopPages && count > 1
        previousPage.isEnabled = (current > 0 || loop) && !dragging
        nextPage.isEnabled = (current < count - 1 || loop) && !dragging
        pageIndicator.text = policy.text(appearance.pageIndicatorStyle, appearance.desktop, current, count)
        pageIndicator.contentDescription = "Página ${current + 1} de $count; gerenciar páginas; deslize lateralmente"
    }
}
