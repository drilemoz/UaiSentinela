package alsistemas.uaisentinela.launcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import alsistemas.uaisentinela.launcher.LauncherWidgetGridPolicy as Policy

/** Explicit editing overlay: preview only; the host and journal remain unchanged until Save. */
internal class LauncherWidgetGridEditor(context: Context, design: LauncherDesign,
    initial: Policy.Cell, private val candidates: Map<Policy.Cell, Policy.Rect>,
    onCancel: () -> Unit, onSave: (Policy.Cell) -> Unit) : FrameLayout(context) {
    private var selected = initial
    private var anchor = initial
    private var startX = 0f
    private var startY = 0f
    private var tracking = false
    private var resizeRightEdge = false
    private var resizeTopEdge = false
    private val edge = LauncherDesign.dp(context, 24).toFloat()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val status = TextView(context).apply {
        textSize = 13f; setTextColor(design.text); gravity = Gravity.CENTER
    }
    private val surface = object : View(context) {
        override fun onDraw(canvas: Canvas) {
            val r = candidates[selected] ?: return
            paint.style = Paint.Style.FILL; paint.color = 0x4420B5A0
            canvas.drawRect(r.left.toFloat(),r.top.toFloat(),r.right.toFloat(),r.bottom.toFloat(),paint)
            paint.style = Paint.Style.STROKE; paint.strokeWidth = LauncherDesign.dp(context, 2).toFloat(); paint.color = Color.WHITE
            canvas.drawRect(r.left.toFloat(),r.top.toFloat(),r.right.toFloat(),r.bottom.toFloat(),paint)
            paint.style = Paint.Style.FILL; paint.color = 0xFF00897B.toInt()
            val radius = LauncherDesign.dp(context, 7).toFloat()
            canvas.drawCircle(r.right-radius, r.top+radius, radius, paint)
            canvas.drawCircle(r.right-radius, (r.top+r.bottom)/2f, radius, paint)
            canvas.drawCircle((r.left+r.right)/2f, r.top+radius, radius, paint)
        }
        override fun onTouchEvent(event: MotionEvent): Boolean {
            when(event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val r = candidates[selected] ?: return true
                    tracking = event.x >= r.left && event.x <= r.right && event.y >= r.top && event.y <= r.bottom
                    if (tracking) {
                        anchor = selected; startX = event.x; startY = event.y
                        this@LauncherWidgetGridEditor.resizeRightEdge = r.right-event.x <= minOf(edge,r.width/3f)
                        this@LauncherWidgetGridEditor.resizeTopEdge = event.y-r.top <= minOf(edge,r.height/3f)
                    }
                    parent?.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_MOVE -> if (tracking && event.pointerCount == 1) {
                    val origin = candidates[anchor] ?: return true
                    val next = Policy.snap(anchor, origin, candidates, event.x-startX,event.y-startY, this@LauncherWidgetGridEditor.resizeRightEdge, this@LauncherWidgetGridEditor.resizeTopEdge)
                    if (next != selected) { selected = next; update(); invalidate() }
                }
                MotionEvent.ACTION_POINTER_DOWN -> tracking = false
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    tracking = false; parent?.requestDisallowInterceptTouchEvent(false)
                }
            }
            return true
        }
    }.apply { isClickable = true; contentDescription = "Mover widget pelo centro; redimensionar pela borda superior ou direita" }
    init {
        isClickable = true
        addView(surface, LayoutParams(-1,-1))
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = design.shape(context, design.surface, radius = LauncherDesign.CARD_RADIUS_DP)
            val pad = LauncherDesign.dp(context, LauncherDesign.CARD_GAP_DP)
            setPadding(pad, pad, pad, pad)
            addView(status, LinearLayout.LayoutParams(-1,-2))
            addView(LinearLayout(context).apply {
                fun control(title: String, primary: Boolean, action: () -> Unit) = Button(context).apply {
                    text = title; textSize = 14f; gravity = Gravity.CENTER; isAllCaps = false
                    backgroundTintList = null; elevation = 0f; stateListAnimator = null
                    minimumHeight = LauncherDesign.dp(context, LauncherDesign.TOUCH_DP)
                    setTextColor(if (primary) (if (design.dark) design.background else Color.WHITE) else design.text)
                    background = design.interactive(context, if (primary) design.primary else design.raised)
                    isFocusable = true; setOnClickListener { action() }
                }
                addView(control("Cancelar", false) { onCancel() }, LinearLayout.LayoutParams(0,-2,1f))
                addView(control("Salvar", true) { onSave(selected) }, LinearLayout.LayoutParams(0,-2,1f).apply { marginStart = pad })
            })
        }
        // Keep controls away from the initial widget where possible.
        val r = candidates[initial]!!
        val mid = candidates.values.maxOf { it.bottom } / 2
        addView(panel, LayoutParams(-1,-2, if ((r.top+r.bottom)/2 > mid) Gravity.TOP else Gravity.BOTTOM))
        update()
    }
    private fun update() { status.text = "${selected.wide} × ${selected.tall} células · arraste o centro ou as bordas" }
}
