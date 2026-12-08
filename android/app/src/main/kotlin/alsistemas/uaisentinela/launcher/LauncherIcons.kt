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

/** Visible tiles have priority; spare memory is used to prewarm the catalog. No Activity or View is retained by the cache. */
internal class LauncherIcons(context: Context, private val pixels: Int, private val iconPack: String = "", private val individual: Boolean = true) {
    private val appContext = context.applicationContext
    private val overrides = LauncherIconOverrides(appContext)
    private val individualPacks = object : LruCache<String, LauncherIconPack>(3) {}
    private val packRevision = AtomicInteger()
    // Worker-confined; do not parse the package again on every normal resume.
    private var loadedPackRevision = -1
    private var pack: LauncherIconPack? = null
    fun invalidatePack() { packRevision.incrementAndGet() }
    private fun currentPack(): LauncherIconPack {
        val revision = packRevision.get()
        if (loadedPackRevision != revision || pack == null) {
            individualPacks.evictAll()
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
    private class Binding(val component: ComponentName, val epoch: Int) { @Volatile var cancelled = false; var ready = false }
    private class IconTask(val target: WeakReference<ImageView>, val token: Binding, private val action: () -> Unit) : Runnable {
        // Only called on main; never inspect View properties from the worker.
        fun obsolete(): Boolean = token.cancelled || target.get()?.tag !== token
        override fun run() { if (!token.cancelled) action() }
    }
    private val executor = ThreadPoolExecutor(1, 1, LauncherMemoryPolicy.ICON_IDLE_SECONDS, TimeUnit.SECONDS,
        ArrayBlockingQueue<Runnable>(LauncherMemoryPolicy.ICON_QUEUE_LIMIT), ThreadPoolExecutor.DiscardOldestPolicy()).apply {
        allowCoreThreadTimeOut(true)
    }
    private fun pruneQueue() { executor.queue.removeIf { it is IconTask && it.obsolete() } }

    fun unbind(view: ImageView) {
        (view.tag as? Binding)?.cancelled = true
        view.tag = null
    }

    // Called on the main thread. The token protects recycled GridView cells.
    fun bind(view: ImageView, component: ComponentName) {
        val module = LauncherModuleTiles.resolve(appContext.packageName, component)
        if (module != null && LauncherIconOverridePolicy.useLocalModuleIcon(individual, overrides.get(component), iconPack)) {
            unbind(view)
            view.setImageResource(LauncherModuleTiles.icon(module))
            return
        }
        val old = view.tag as? Binding
        if (old != null && old.component == component && old.epoch == epoch.get() && !old.cancelled && old.ready && !suspended && !destroyed) return
        unbind(view)
        val token = Binding(component, epoch.get())
        view.tag = token
        pruneQueue()
        if (component.className == LauncherActivity::class.java.name && (!individual || overrides.get(component) == null)) {
            view.setImageResource(android.R.drawable.ic_menu_preferences)
            token.ready = true
            return
        }
        if (suspended || destroyed) {
            view.setImageResource(module?.let(LauncherModuleTiles::icon) ?: android.R.drawable.sym_def_app_icon)
            return
        }
        val ticket = epoch.get()
        synchronized(lock) { cache.get(component) }?.let { view.setImageBitmap(it); token.ready = true; return }
        if (module != null) view.setImageResource(LauncherModuleTiles.icon(module)) else view.setImageDrawable(null)
        val target = WeakReference(view)
        executor.execute(IconTask(target, token) task@{
            if (ticket != epoch.get() || suspended || destroyed || target.get() == null || token.cancelled) return@task
            val bitmap = synchronized(lock) { cache.get(component) } ?: loadBitmap(component)
            if (bitmap == null) {
                main.post {
                    if (ticket == epoch.get() && !suspended && !destroyed && !token.cancelled)
                        target.get()?.takeIf { it.tag === token }?.setImageResource(module?.let(LauncherModuleTiles::icon) ?: android.R.drawable.sym_def_app_icon)
                }
                return@task
            }
            synchronized(lock) {
                if (ticket != epoch.get() || suspended || destroyed) return@task
                cache.put(component, bitmap)
                // Serialize posting with invalidation, so stop cannot leave a late callback queued.
                main.post {
                    if (ticket == epoch.get() && !suspended && !destroyed && !token.cancelled)
                        target.get()?.takeIf { it.tag === token }?.let { it.setImageBitmap(bitmap); token.ready = true }
                }
            }
        })
    }

    private fun loadBitmap(component: ComponentName): Bitmap? = runCatching {
        fun raster(drawable: android.graphics.drawable.Drawable, fit: Boolean = false): Bitmap =
            Bitmap.createBitmap(pixels, pixels, Bitmap.Config.ARGB_8888).also {
                val w = if (fit) drawable.intrinsicWidth.coerceAtLeast(1) else 1
                val h = if (fit) drawable.intrinsicHeight.coerceAtLeast(1) else 1
                val scale = pixels.toFloat() / maxOf(w,h)
                val dw = (w*scale).toInt().coerceIn(1,pixels)
                val dh = (h*scale).toInt().coerceIn(1,pixels)
                val left = (pixels-dw)/2; val top = (pixels-dh)/2
                drawable.setBounds(left, top, left+dw, top+dh)
                drawable.draw(Canvas(it))
            }
        fun original(target: ComponentName): android.graphics.drawable.Drawable =
            LauncherModuleTiles.resolve(appContext.packageName, target)?.let { checkNotNull(appContext.getDrawable(LauncherModuleTiles.icon(it))) } ?:
            if (target.className == LauncherActivity::class.java.name && target.packageName == appContext.packageName)
                checkNotNull(appContext.getDrawable(android.R.drawable.ic_menu_preferences)) else runCatching { pm.getActivityIcon(target) }.getOrElse { pm.getApplicationIcon(target.packageName) }
        val choice = if (individual) overrides.get(component) else null
        val pack = if (individual) currentPack() else null
        val parts = choice?.split(':').orEmpty()
        val custom = runCatching {
            when (parts.firstOrNull()) {
                "original" -> original(component)
                "app" -> ComponentName.unflattenFromString(parts[1])?.let(::original)
                "pack" -> {
                    val selected = individualPacks.get(parts[1]) ?: LauncherIconPack(appContext, parts[1]).also { individualPacks.put(parts[1], it) }
                    ComponentName.unflattenFromString(parts[2])?.let(selected::drawable)
                }
                "image" -> overrides.image(component, checkNotNull(choice))
                else -> null
            }
        }.getOrNull()
        val drawable = custom ?: if (individual && component.className != LauncherActivity::class.java.name) pack?.drawable(component) ?: original(component) else original(component)
        runCatching { raster(drawable, custom != null && parts.firstOrNull() == "image") }.getOrElse { raster(original(component)) }
    }.getOrNull()

    // Warm only spare cache capacity. One queued item at a time, so visible binds retain priority.
    private var warmGeneration = 0
    fun prewarm(components: List<ComponentName>) {
        val run = ++warmGeneration
        val ticket = epoch.get()
        val candidates = components.distinct().take(LauncherMemoryPolicy.warmCapacity(budget, pixels))
        fun next(index: Int) {
            if (run != warmGeneration || ticket != epoch.get() || suspended || destroyed || index >= candidates.size) return
            if (executor.queue.isNotEmpty()) {
                main.postDelayed({ next(index) }, 40L)
                return
            }
            val component = candidates[index]
            if (synchronized(lock) { cache.get(component) != null }) {
                main.post { next(index + 1) }
                return
            }
            if (synchronized(lock) { cache.size().toLong() + pixels.toLong() * pixels * 4L > cache.maxSize() }) return
            executor.execute {
                if (ticket == epoch.get() && !suspended && !destroyed) {
                    val bitmap = loadBitmap(component)
                    synchronized(lock) {
                        if (ticket == epoch.get() && !suspended && !destroyed) {
                            if (bitmap != null && cache.get(component) == null &&
                                cache.size().toLong() + bitmap.allocationByteCount <= cache.maxSize()) cache.put(component, bitmap)
                            main.post { next(index + 1) }
                        }
                    }
                }
            }
        }
        main.post { next(0) }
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
        ++warmGeneration
        synchronized(lock) {
            epoch.incrementAndGet()
            if (retain) cache.resize(minOf(cache.maxSize(), LauncherMemoryPolicy.stoppedBudget(budget)))
            else cache.evictAll()
            executor.queue.clear()
            main.removeCallbacksAndMessages(null)
            // Release parsed individual-pack mappings while stopped, on their owning worker.
            // A later resume can reuse the global mapping and retained raster cache.
            if (suspended && !destroyed) executor.execute {
                individualPacks.evictAll()
                if (manager?.isLowRamDevice == true) { pack = null; loadedPackRevision = -1 }
            }
        }
    }

    fun destroy() {
        destroyed = true
        clear()
        executor.shutdownNow()
    }
}
