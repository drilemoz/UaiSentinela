package alsistemas.uaisentinela.launcher

import android.app.ActivityManager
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
internal class LauncherIcons(context: Context, private val pixels: Int, private val iconPack: String = "") {
    private val appContext = context.applicationContext
    private val packRevision = AtomicInteger()
    // Worker-confined; do not parse the package again on every normal resume.
    private var loadedPackRevision = -1
    private var pack: LauncherIconPack? = null
    fun invalidatePack() { packRevision.incrementAndGet() }
    private fun currentPack(): LauncherIconPack {
        val revision = packRevision.get()
        if (loadedPackRevision != revision || pack == null) {
            pack = LauncherIconPack(appContext, iconPack)
            loadedPackRevision = revision
        }
        return checkNotNull(pack)
    }
    private val pm = context.applicationContext.packageManager
    private val manager = context.getSystemService(ActivityManager::class.java)
    private val budget = LauncherMemoryPolicy.iconBudget(manager?.memoryClass ?: 0, manager?.isLowRamDevice == true)
    @Volatile private var suspended = false
    @Volatile private var destroyed = false
    private val main = Handler(Looper.getMainLooper())
    private val epoch = AtomicInteger()
    private val lock = Any()
    private val cache = object : LruCache<ComponentName, Bitmap>(budget) {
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
        if (suspended || destroyed) {
            view.setImageResource(android.R.drawable.sym_def_app_icon)
            return
        }
        val ticket = epoch.get()
        synchronized(lock) { cache.get(component) }?.let { view.setImageBitmap(it); return }
        view.setImageResource(android.R.drawable.sym_def_app_icon)
        val target = WeakReference(view)
        executor.execute {
            if (ticket != epoch.get() || suspended || destroyed || target.get() == null) return@execute
            val bitmap = synchronized(lock) { cache.get(component) } ?: runCatching {
                fun raster(drawable: android.graphics.drawable.Drawable): Bitmap =
                    Bitmap.createBitmap(pixels, pixels, Bitmap.Config.ARGB_8888).also {
                        drawable.setBounds(0, 0, pixels, pixels)
                        drawable.draw(Canvas(it))
                    }
                val pack = currentPack()
                val drawable = pack.drawable(component) ?: pm.getActivityIcon(component)
                runCatching { raster(drawable) }.getOrElse { raster(pm.getActivityIcon(component)) }
            }.getOrNull() ?: return@execute
            synchronized(lock) {
                if (ticket != epoch.get() || suspended || destroyed) return@execute
                cache.put(component, bitmap)
                // Serialize posting with invalidation, so stop cannot leave a late callback queued.
                main.post {
                    if (ticket == epoch.get() && !suspended && !destroyed)
                        target.get()?.takeIf { it.tag === token }?.setImageBitmap(bitmap)
                }
            }
        }
    }

    // All lifecycle methods are called on main. Visible bitmaps are never recycled here.
    fun trim(level: Int) = synchronized(lock) {
        LauncherMemoryPolicy.pressureBudget(budget, level)?.let { limit ->
            cache.resize(minOf(cache.maxSize(), limit))
            if (LauncherMemoryPolicy.evictOnPressure(level)) cache.evictAll()
        }
    }

    fun suspend() {
        suspended = true
        clear(retain = true)
    }

    /** True only after a stop; refresh placeholders once on return. */
    fun resume(): Boolean {
        if (!suspended || destroyed) return false
        synchronized(lock) { cache.resize(budget); suspended = false }
        return true
    }

    fun clear(retain: Boolean = false) {
        synchronized(lock) {
            epoch.incrementAndGet()
            if (retain) cache.resize(minOf(cache.maxSize(), LauncherMemoryPolicy.stoppedBudget(budget)))
            else cache.evictAll()
            executor.queue.clear()
            main.removeCallbacksAndMessages(null)
        }
    }

    fun destroy() {
        destroyed = true
        clear()
        executor.shutdownNow()
    }
}
