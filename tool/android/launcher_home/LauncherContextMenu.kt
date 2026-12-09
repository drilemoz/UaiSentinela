package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView

/** Compact, shared contextual menu. No app catalog or workspace mutation here. */
internal class LauncherContextMenu(private val activity: Activity, private val design: LauncherDesign) {
    enum class Icon { DELETE, INFO, VISIBILITY, EDIT, REMOVE }
    data class Action(val title: String, val icon: Icon, val run: () -> Unit)
    private val ui = LauncherSettingsUi(activity, design)
    private fun dp(n: Int) = ui.dp(n)

    private fun panel(actions: List<Action>, close: () -> Unit): ScrollView {
        val body = ui.column().apply { setPadding(dp(6), dp(6), dp(6), dp(6)) }
        actions.forEach { action ->
            val row = LinearLayout(ui.context).apply {
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(LauncherDesign.TOUCH_DP)
                setPadding(dp(12), dp(4), dp(12), dp(4))
                background = design.interactive(ui.context, Color.TRANSPARENT, LauncherDesign.CONTROL_RADIUS_DP, false)
                isFocusable = true
                contentDescription = action.title
                addView(symbol(action.icon), LinearLayout.LayoutParams(dp(LauncherDesign.HEADER_ICON_DP), dp(LauncherDesign.HEADER_ICON_DP)))
                addView(ui.label(action.title, 14f).apply {
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    if (action.icon == Icon.DELETE) setTextColor(design.danger)
                }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(12) })
                setOnClickListener { close(); action.run() }
            }
            body.addView(row, LinearLayout.LayoutParams(-1, -2))
        }
        return ScrollView(ui.context).apply {
            background = design.shape(ui.context, design.surface, LauncherDesign.POPUP_RADIUS_DP, true)
            isFillViewport = false
            isVerticalScrollBarEnabled = true
            scrollBarStyle = View.SCROLLBARS_INSIDE_OVERLAY
            clipToOutline = true
            addView(body)
        }
    }

    private fun symbol(icon: Icon) = object : View(ui.context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (icon == Icon.DELETE) design.danger else design.text; style = Paint.Style.STROKE; strokeWidth = 1.8f
            strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        init { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas); canvas.save(); canvas.scale(width / 24f, height / 24f)
            when (icon) {
                Icon.DELETE -> { canvas.drawLine(3f, 6f, 21f, 6f, paint); canvas.drawRect(6f, 8f, 18f, 21f, paint); canvas.drawLine(9f, 3f, 15f, 3f, paint); canvas.drawLine(10f, 11f, 10f, 18f, paint); canvas.drawLine(14f, 11f, 14f, 18f, paint) }
                Icon.INFO -> { canvas.drawCircle(12f, 12f, 9f, paint); canvas.drawLine(12f, 11f, 12f, 16f, paint); canvas.drawPoint(12f, 7.5f, paint) }
                Icon.VISIBILITY -> { val path = Path().apply { moveTo(2f, 12f); quadTo(12f, -1f, 22f, 12f); quadTo(12f, 25f, 2f, 12f); close() }; canvas.drawPath(path, paint); canvas.drawCircle(12f, 12f, 3f, paint) }
                Icon.EDIT -> { val path = Path().apply { moveTo(4f, 20f); lineTo(5f, 14f); lineTo(16f, 3f); lineTo(21f, 8f); lineTo(10f, 19f); close() }; canvas.drawPath(path, paint); canvas.drawLine(14f, 5f, 19f, 10f, paint) }
                Icon.REMOVE -> { canvas.drawCircle(12f, 12f, 9f, paint); canvas.drawLine(7f, 12f, 17f, 12f, paint) }
            }
            canvas.restore()
        }
    }

    fun show(popup: PopupWindow, root: View, anchor: View?, actions: List<Action>, preview: Boolean) {
        val frame = Rect().also { root.getWindowVisibleDisplayFrame(it) }
        val width = minOf(dp(256), (frame.width() - dp(16)).coerceAtLeast(1))
        val body = panel(actions) { popup.dismiss() }
        body.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        val desiredHeight = maxOf(body.measuredHeight, dp(48))
        popup.contentView = body; popup.width = width
        popup.isFocusable = !preview; popup.isTouchable = !preview
        popup.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        popup.isOutsideTouchable = !preview; popup.elevation = dp(10).toFloat()
        popup.inputMethodMode = PopupWindow.INPUT_METHOD_NOT_NEEDED
        if (anchor != null && anchor.isAttachedToWindow && anchor.isShown) {
            val location = IntArray(2).also { anchor.getLocationOnScreen(it) }
            val placement = LauncherContextMenuPolicy.place(frame.left + dp(8), frame.top + dp(8),
                frame.right - dp(8), frame.bottom - dp(8), location[0], location[1], anchor.width, anchor.height,
                width, desiredHeight, dp(4))
            popup.width = placement.width; popup.height = placement.height
            popup.showAsDropDown(anchor, placement.xOffset, placement.yOffset, Gravity.LEFT)
        } else {
            popup.height = minOf(desiredHeight, (frame.height() - dp(16)).coerceAtLeast(1))
            popup.showAtLocation(root, Gravity.CENTER, 0, 0)
        }
    }

    fun showDialog(actions: List<Action>) {
        val dialog = AlertDialog.Builder(ui.context).create()
        dialog.setView(panel(actions) { dialog.dismiss() })
        dialog.show(); ui.style(dialog)
    }
}
