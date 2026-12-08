package alsistemas.uaisentinela.launcher

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/** Local vector fallback; no package icon download or text glyph. */
internal class HomeSearchGlyph(private val play: Boolean, private val tint: Int) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.isEmpty) return
        val save = canvas.save()
        canvas.translate(b.left.toFloat(), b.top.toFloat())
        canvas.scale(b.width() / 24f, b.height() / 24f)
        paint.color = tint
        if (play) {
            paint.style = Paint.Style.FILL
            fun triangle(color: Int, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
                paint.color = color
                canvas.drawPath(Path().apply { moveTo(x1,y1); lineTo(x2,y2); lineTo(x3,y3); close() }, paint)
            }
            triangle(0xFF4285F4.toInt(), 3f, 2f, 3f, 22f, 13f, 12f)
            triangle(0xFF34A853.toInt(), 3f, 2f, 17f, 9f, 13f, 12f)
            triangle(0xFFFBBC04.toInt(), 13f, 12f, 17f, 9f, 22f, 12f)
            triangle(0xFFFBBC04.toInt(), 13f, 12f, 22f, 12f, 17f, 15f)
            triangle(0xFFEA4335.toInt(), 3f, 22f, 13f, 12f, 17f, 15f)
        } else {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawCircle(10f, 10f, 6.2f, paint)
            canvas.drawLine(14.7f, 14.7f, 21f, 21f, paint)
        }
        canvas.restoreToCount(save)
    }
    override fun setAlpha(alpha: Int) { paint.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Deprecated in Android")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    override fun getIntrinsicWidth(): Int = 24
    override fun getIntrinsicHeight(): Int = 24
}
