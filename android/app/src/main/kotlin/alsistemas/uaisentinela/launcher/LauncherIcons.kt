package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import java.lang.ref.WeakReference
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/** Only visible tiles request rasterized icons. No Activity or View is retained by the cache. */
internal class LauncherIcons(context: Context, private val pixels: Int) {
    private val pm = context.applicationContext.packageManager
    private val main = Handler(Looper.getMainLooper())
    private val epoch = AtomicInteger()
    private val lock = Any()
    private val cache = object : LruCache<ComponentName, Bitmap>(4 * 1024 * 1024) {
        override fun sizeOf(key: ComponentName, value: Bitmap) = value.allocationByteCount
    }
    private val executor = ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
        ArrayBlockingQueue<Runnable>(128), ThreadPoolExecutor.DiscardOldestPolicy())

    // Called on the main thread. The token protects recycled GridView cells.
    fun bind(view: ImageView, component: ComponentName) {
        val token = Any()
        view.tag = token
        if (component.className == LauncherActivity::class.java.name) {
            view.setImageResource(android.R.drawable.ic_menu_preferences)
            return
        }
        val ticket = epoch.get()
        synchronized(lock) { cache.get(component) }?.let { view.setImageBitmap(it); return }
        view.setImageResource(android.R.drawable.sym_def_app_icon)
        val target = WeakReference(view)
        executor.execute {
            if (ticket != epoch.get()) return@execute
            val bitmap = synchronized(lock) { cache.get(component) } ?: runCatching {
                val drawable = pm.getActivityIcon(component)
                Bitmap.createBitmap(pixels, pixels, Bitmap.Config.ARGB_8888).also {
                    drawable.setBounds(0, 0, pixels, pixels)
                    drawable.draw(Canvas(it))
                }
            }.getOrNull() ?: return@execute
            synchronized(lock) {
                if (ticket != epoch.get()) return@execute
                cache.put(component, bitmap)
            }
            main.post {
                if (ticket == epoch.get()) target.get()?.takeIf { it.tag === token }?.setImageBitmap(bitmap)
            }
        }
    }

    fun trim() = synchronized(lock) { cache.evictAll() }

    fun clear() {
        synchronized(lock) { epoch.incrementAndGet(); cache.evictAll() }
        executor.queue.clear()
        main.removeCallbacksAndMessages(null)
    }

    fun destroy() {
        clear()
        executor.shutdownNow()
    }
}
