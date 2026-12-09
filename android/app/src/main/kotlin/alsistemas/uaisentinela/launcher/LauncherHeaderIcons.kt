package alsistemas.uaisentinela.launcher

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.widget.ImageButton
import android.widget.ImageView

/** Resolution-independent line icons with a uniform 24dp viewport in 48dp controls. */
internal object LauncherHeaderIcons {
    enum class Kind { BACK, SEARCH, HELP, CLOSE, SETTINGS, REFRESH }
    fun drawable(context: Context, kind: Kind, ink: Int): Drawable = object : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = ink; style = Paint.Style.STROKE; strokeWidth = 1.8f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        override fun getIntrinsicWidth() = LauncherDesign.dp(context, LauncherDesign.HEADER_ICON_DP)
        override fun getIntrinsicHeight() = getIntrinsicWidth()
        override fun draw(canvas: Canvas) {
            val size = minOf(bounds.width(), bounds.height()).toFloat()
            canvas.save(); canvas.translate(bounds.exactCenterX() - size / 2, bounds.exactCenterY() - size / 2); canvas.scale(size / 24, size / 24)
            fun line(x: Float, y: Float, x2: Float, y2: Float) = canvas.drawLine(x,y,x2,y2,paint)
            when (kind) {
                Kind.BACK -> { line(19f,12f,5f,12f); line(5f,12f,11f,6f); line(5f,12f,11f,18f) }
                Kind.SEARCH -> { canvas.drawCircle(10f,10f,6f,paint); line(14.5f,14.5f,20f,20f) }
                Kind.CLOSE -> { line(6f,6f,18f,18f); line(18f,6f,6f,18f) }
                Kind.HELP -> { canvas.drawCircle(12f,12f,9f,paint); canvas.drawPath(Path().apply { moveTo(9f,9f); cubicTo(9f,5f,16f,5f,15f,10f); cubicTo(14.5f,12f,12f,12f,12f,14f) },paint); line(12f,17f,12f,17.1f) }
                Kind.REFRESH -> { canvas.drawArc(4f,4f,20f,20f,40f,300f,false,paint); line(20f,3f,20f,10f); line(20f,10f,13f,10f) }
                Kind.SETTINGS -> { canvas.drawCircle(12f,12f,6.5f,paint); canvas.drawCircle(12f,12f,2.5f,paint); for(i in 0..7) { canvas.save(); canvas.rotate(i*45f,12f,12f); line(12f,3f,12f,5f); canvas.restore() } }
            }
            canvas.restore()
        }
        override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
        override fun setColorFilter(filter: ColorFilter?) { paint.colorFilter = filter; invalidateSelf() }
        @Suppress("DEPRECATION") override fun getOpacity() = PixelFormat.TRANSLUCENT
    }
    fun button(context: Context, design: LauncherDesign, kind: Kind, description: String, action: () -> Unit) = ImageButton(context).apply {
        setImageDrawable(drawable(context, kind, design.text)); scaleType = ImageView.ScaleType.CENTER_INSIDE
        val pad = LauncherDesign.dp(context, 12); setPadding(pad,pad,pad,pad)
        minimumWidth = LauncherDesign.dp(context, LauncherDesign.TOUCH_DP); minimumHeight = minimumWidth
        background = design.interactive(context, Color.TRANSPARENT, 12, false)
        contentDescription = description; setOnClickListener { action() }
    }
}
