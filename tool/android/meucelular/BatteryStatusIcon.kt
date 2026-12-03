package alsistemas.uaisentinela.meucelular

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.Icon

/** Monochrome status-bar mask: digits are white, everything else transparent. */
internal class BatteryStatusIcon {
    private var cachedPercent: Int? = null
    private var cachedIcon: Icon? = null

    fun forPercent(percent: Int?): Icon? {
        if (percent == null || percent !in 0..100) return null
        if (cachedPercent == percent) return cachedIcon
        val bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            textSize = 76f
            textAlign = Paint.Align.CENTER
        }
        val text = percent.toString()
        val width = paint.measureText(text)
        if (width > 86f) paint.textSize *= 86f / width
        val baseline = 48f - (paint.ascent() + paint.descent()) / 2f
        Canvas(bitmap).drawText(text, 48f, baseline, paint)
        return Icon.createWithBitmap(bitmap).also { cachedPercent = percent; cachedIcon = it }
    }
}
