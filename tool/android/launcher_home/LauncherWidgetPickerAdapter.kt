package alsistemas.uaisentinela.launcher

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.DisplayMetrics
import android.util.LruCache
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.lang.ref.WeakReference
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.Future
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicBoolean
import alsistemas.uaisentinela.launcher.LauncherWidgetPreviewPolicy as PreviewPolicy

/** Only the visible/recycled list rows request static provider previews; no widget IDs are allocated here. */
internal class LauncherWidgetPickerAdapter(
    private val context: Context,
    private val design: LauncherDesign,
    private val providers: List<Pair<AppWidgetProviderInfo, String>>,
) : BaseAdapter() {
    private val appContext = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val closed = AtomicBoolean(false)
    private data class Preview(val bitmap: Bitmap?, val isPreview: Boolean)
    private val cache = object : LruCache<Int, Preview>(PreviewPolicy.CACHE_BYTES) {
        override fun sizeOf(key: Int, value: Preview) = value.bitmap?.allocationByteCount ?: 1
    }
    private val executor = ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
        ArrayBlockingQueue<Runnable>(PreviewPolicy.QUEUE_LIMIT), ThreadPoolExecutor.AbortPolicy())

    private class Row(val root: LinearLayout, val image: ImageView, val status: TextView, val name: TextView) {
        var token: Any? = null
        var task: Future<*>? = null
    }
    private val indexed = LauncherDrawerPolicy.index(providers.indices.toList(), { providers[it].second }, { "" })
    private var visible = providers.indices.toList()
    fun filter(query: String) {
        visible = LauncherDrawerPolicy.filter(indexed, query)
        notifyDataSetChanged()
    }
    override fun getCount() = visible.size
    override fun getItem(position: Int) = providers[visible[position]].first
    fun providerAt(position: Int): AppWidgetProviderInfo? = visible.getOrNull(position)?.let { providers[it].first }
    override fun getItemId(position: Int) = visible[position].toLong()
    override fun hasStableIds() = true
    private fun dp(n: Int) = LauncherDesign.dp(context, n)
    private fun createRow(): Row {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(108)
            setBackgroundColor(design.surface)
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = design.shape(context, design.raised, 12, false)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        val image = ImageView(context).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(6), dp(4), dp(6), dp(4))
        }
        val status = TextView(context).apply {
            textSize = 11f; gravity = Gravity.CENTER; setTextColor(design.muted)
        }
        panel.addView(image, LinearLayout.LayoutParams(-1, dp(68)))
        panel.addView(status, LinearLayout.LayoutParams(-1, -2))
        root.addView(panel, LinearLayout.LayoutParams(dp(116), -2))
        val name = TextView(context).apply {
            textSize = 16f; maxLines = 3; ellipsize = TextUtils.TruncateAt.END
            setTextColor(design.text)
        }
        root.addView(name, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(16) })
        return Row(root, image, status, name).also { root.tag = it }
    }
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = (convertView?.tag as? Row) ?: createRow()
        row.task?.cancel(true)
        row.task = null
        executor.purge()
        val token = Any()
        row.token = token
        val sourceIndex = visible[position]
        row.name.text = providers[sourceIndex].second
        row.image.setImageDrawable(null)
        row.status.text = "Carregando…"
        row.status.visibility = View.VISIBLE
        cache.get(sourceIndex)?.let { show(row, it); return row.root }
        val provider = getItem(position)
        val target = WeakReference(row)
        if (!closed.get()) try {
            row.task = executor.submit {
                if (closed.get() || Thread.currentThread().isInterrupted) return@submit
                val result = load(provider)
                if (!closed.get() && !Thread.currentThread().isInterrupted) main.post {
                    if (!closed.get()) {
                        cache.put(sourceIndex, result)
                        target.get()?.takeIf { it.token === token }?.let { show(it, result) }
                    }
                }
            }
        } catch (_: RejectedExecutionException) { show(row, Preview(null, false)) }
        return row.root
    }
    private fun show(row: Row, preview: Preview) {
        row.image.setImageBitmap(preview.bitmap)
        row.status.text = "Sem prévia"
        row.status.visibility = if (preview.isPreview) View.GONE else View.VISIBLE
    }
    private fun load(provider: AppWidgetProviderInfo): Preview {
        // Request low-density static resources to reduce temporary decode pressure.
        fun raster(preview: Boolean): Bitmap? = runCatching {
            val drawable = if (preview) provider.loadPreviewImage(appContext, DisplayMetrics.DENSITY_LOW)
                else provider.loadIcon(appContext, DisplayMetrics.DENSITY_LOW)
            if (drawable == null) return@runCatching null
            val size = PreviewPolicy.fit(drawable.intrinsicWidth, drawable.intrinsicHeight,
                if (preview) PreviewPolicy.MAX_PIXELS else 96)
            Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888).also {
                drawable.setBounds(0, 0, size.width, size.height)
                drawable.draw(Canvas(it))
            }
        }.getOrNull()
        raster(true)?.let { return Preview(it, true) }
        return Preview(raster(false), false)
    }
    // Main-thread cache operation: pending previews cannot grow beyond the smaller cap.
    fun trim(level: Int) {
        if (closed.get()) return
        LauncherMemoryPolicy.pressureBudget(PreviewPolicy.CACHE_BYTES, level)?.let { limit ->
            cache.resize(minOf(cache.maxSize(), limit))
            if (level >= LauncherMemoryPolicy.RUNNING_CRITICAL) cache.evictAll()
        }
    }
    // Called on main when the dialog closes or the HOME stops.
    fun close() {
        if (!closed.compareAndSet(false, true)) return
        executor.shutdownNow()
        main.removeCallbacksAndMessages(null)
        cache.evictAll()
    }
}
