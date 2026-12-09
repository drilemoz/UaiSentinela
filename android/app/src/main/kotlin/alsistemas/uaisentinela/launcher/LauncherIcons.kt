package alsistemas.uaisentinela.launcher

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import alsistemas.uaisentinela.R
import java.lang.ref.WeakReference
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/** Visible tiles have priority; spare memory is used to prewarm the catalog. No Activity or View is retained by the cache. */
internal class LauncherIcons(context: Context, private val pixels: Int, private val iconPack: String = "", private val individual: Boolean = true, budgetLimit: Int = Int.MAX_VALUE) {
    private val appContext = context.applicationContext
    private val overrides = LauncherIconOverrides(appContext)
    private val individualPacks = object : LruCache<String, LauncherIconPack>(3) {}
    private val packRevision = AtomicInteger()
    // Worker-confined; do not parse the package again on every normal resume.
    private var loadedPackRevision = -1
    private var pack: LauncherIconPack? = null
    fun invalidatePack() { packRevision.incrementAndGet(); clear() }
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
    private val budget = LauncherMemoryPolicy.iconBudget(manager?.memoryClass ?: 0, manager?.isLowRamDevice == true).coerceAtMost(budgetLimit.coerceAtLeast(1))
    @Volatile private var suspended = false
    @Volatile private var destroyed = false
    private val main = Handler(Looper.getMainLooper())
    private val epoch = AtomicInteger()
    private val lock = Any()
    private data class RasterKey(val component: ComponentName, val pixels: Int)
    private val cache = object : LruCache<RasterKey, Bitmap>(budget) {
        override fun sizeOf(key: RasterKey, value: Bitmap) = value.allocationByteCount
    }
    private class Binding(val component: ComponentName, val pixels: Int, val epoch: Int) { @Volatile var cancelled = false; var ready = false; @Volatile var pending = false }
    private class IconTask(val target: WeakReference<ImageView>, val token: Binding, private val onDropped: () -> Unit, private val action: () -> Unit) : Runnable {
        // Only called on main; never inspect View properties from the worker.
        fun obsolete(): Boolean = token.cancelled || target.get()?.tag !== token
        fun dropped() { token.pending = false; token.cancelled = true; onDropped() }
        override fun run() { try { if (!token.cancelled) action() } finally { token.pending = false } }
    }
    private val executor = ThreadPoolExecutor(1, 1, LauncherMemoryPolicy.ICON_IDLE_SECONDS, TimeUnit.SECONDS,
        ArrayBlockingQueue<Runnable>(LauncherMemoryPolicy.ICON_QUEUE_LIMIT), java.util.concurrent.RejectedExecutionHandler { task, pool ->
            if (!pool.isShutdown) {
                (pool.queue.poll() as? IconTask)?.dropped()
                if (!pool.queue.offer(task)) (task as? IconTask)?.dropped()
            } else (task as? IconTask)?.dropped()
        }).apply {
        allowCoreThreadTimeOut(true)
    }
    private fun pruneQueue() { executor.queue.removeIf { it is IconTask && it.obsolete() } }

    fun unbind(view: ImageView) {
        (view.tag as? Binding)?.cancelled = true
        view.tag = null
    }

    // Called on the main thread. The token protects recycled GridView cells.
    fun bind(view: ImageView, component: ComponentName, requestedPixels: Int = pixels, attempt: Int = 0) {
        val side = LauncherIconRasterPolicy.size(requestedPixels)
        val key = RasterKey(component, side)
        view.scaleType = ImageView.ScaleType.FIT_CENTER
        val module = LauncherModuleTiles.resolve(appContext.packageName, component)
        if (module != null && LauncherIconOverridePolicy.useLocalModuleIcon(individual, overrides.get(component), iconPack)) {
            unbind(view)
            view.setImageResource(LauncherModuleTiles.icon(module))
            return
        }
        val old = view.tag as? Binding
        if (old != null && old.component == component && old.pixels == side && old.epoch == epoch.get() && !old.cancelled && (old.ready || old.pending) && !suspended && !destroyed) return
        unbind(view)
        val token = Binding(component, side, epoch.get())
        view.tag = token
        pruneQueue()
        if (component.className == LauncherActivity::class.java.name && (!individual || overrides.get(component) == null)) {
            view.setImageResource(R.drawable.ic_module_launcher_settings)
            token.ready = true
            return
        }
        if (suspended || destroyed) {
            view.setImageResource(module?.let(LauncherModuleTiles::icon) ?: R.drawable.ic_module_placeholder)
            return
        }
        val ticket = epoch.get()
        synchronized(lock) { cache.get(key) }?.let { showBitmap(view, it); token.ready = true; return }
        if (module != null) view.setImageResource(LauncherModuleTiles.icon(module)) else view.setImageResource(R.drawable.ic_module_placeholder)
        val target = WeakReference(view)
        token.pending = true
        fun retry() {
            if (attempt >= 3 || ticket != epoch.get() || suspended || destroyed) return
            main.postDelayed({
                if (ticket == epoch.get() && !suspended && !destroyed) {
                    target.get()?.takeIf { it.tag === token && it.isAttachedToWindow }?.let {
                        token.cancelled = true
                        bind(it, component, side, attempt + 1)
                    }
                }
            }, 250L * (attempt + 1))
        }
        executor.execute(IconTask(target, token, ::retry) task@{
            if (ticket != epoch.get() || suspended || destroyed || target.get() == null || token.cancelled) return@task
            val bitmap = synchronized(lock) { cache.get(key) } ?: loadBitmap(component, side)
            if (bitmap == null) {
                main.post {
                    if (ticket == epoch.get() && !suspended && !destroyed && !token.cancelled)
                        target.get()?.takeIf { it.tag === token }?.let { retry() }
                }
                return@task
            }
            synchronized(lock) {
                if (ticket != epoch.get() || suspended || destroyed) return@task
                cache.put(key, bitmap)
                // Serialize posting with invalidation, so stop cannot leave a late callback queued.
                main.post {
                    if (ticket == epoch.get() && !suspended && !destroyed && !token.cancelled)
                        target.get()?.takeIf { it.tag === token }?.let { showBitmap(it, bitmap); token.ready = true }
                }
            }
        })
    }

    private fun showBitmap(view: ImageView, bitmap: Bitmap) {
        view.setImageBitmap(bitmap)
        view.drawable?.setFilterBitmap(true)
    }

    private fun loadBitmap(component: ComponentName, side: Int): Bitmap? = runCatching {
        fun raster(source: android.graphics.drawable.Drawable): Bitmap =
            Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888).also { result ->
                // Prevent BitmapDrawable/ImageView from applying an implicit density scale.
                result.density = Bitmap.DENSITY_NONE
                val drawable = source.mutate()
                val bitmap = (drawable as? BitmapDrawable)?.bitmap
                val bounds = LauncherIconRasterPolicy.fit(
                    bitmap?.width ?: drawable.intrinsicWidth,
                    bitmap?.height ?: drawable.intrinsicHeight, side)
                drawable.setFilterBitmap(true)
                drawable.setBounds(bounds.left, bounds.top, bounds.left + bounds.width, bounds.top + bounds.height)
                drawable.draw(Canvas(result))
            }
        fun original(target: ComponentName): android.graphics.drawable.Drawable =
            LauncherModuleTiles.resolve(appContext.packageName, target)?.let { checkNotNull(appContext.getDrawable(LauncherModuleTiles.icon(it))) } ?:
            if (target.className == LauncherActivity::class.java.name && target.packageName == appContext.packageName)
                checkNotNull(appContext.getDrawable(R.drawable.ic_module_launcher_settings)) else runCatching { pm.getActivityIcon(target) }.getOrElse { pm.getApplicationIcon(target.packageName) }
        val choice = if (individual) overrides.get(component) else null
        val pack = if (individual) currentPack() else null
        val parts = choice?.split(':').orEmpty()
        val custom = runCatching {
            when (parts.firstOrNull()) {
                "original" -> original(component)
                "app" -> ComponentName.unflattenFromString(parts[1])?.let(::original)
                "pack" -> {
                    val selected = individualPacks.get(parts[1]) ?: LauncherIconPack(appContext, parts[1]).also { individualPacks.put(parts[1], it) }
                    ComponentName.unflattenFromString(parts[2])?.let { selected.drawable(it, side) }
                }
                "image" -> overrides.image(component, checkNotNull(choice))
                else -> null
            }
        }.getOrNull()
        val drawable = custom ?: if (individual && component.className != LauncherActivity::class.java.name) pack?.drawable(component, side) ?: original(component) else original(component)
        runCatching { raster(drawable) }.getOrElse { raster(original(component)) }
    }.getOrNull()

    // Warm only spare cache capacity. One queued item at a time, so visible binds retain priority.
    @Volatile private var warmGeneration = 0
    fun stopPrewarm() = synchronized(lock) { ++warmGeneration; Unit }
    fun prewarm(components: List<ComponentName>) {
        val run = ++warmGeneration
        val ticket = epoch.get()
        val side = LauncherIconRasterPolicy.size(pixels)
        val candidates = components.distinct().take(LauncherMemoryPolicy.warmBatch(budget, side))
        fun next(index: Int) {
            if (run != warmGeneration || ticket != epoch.get() || suspended || destroyed || index >= candidates.size) return
            if (executor.queue.isNotEmpty()) {
                main.postDelayed({ next(index) }, 40L)
                return
            }
            val component = candidates[index]
            val key = RasterKey(component, side)
            if (synchronized(lock) { cache.get(key) != null }) {
                main.post { next(index + 1) }
                return
            }
            if (synchronized(lock) { cache.size().toLong() + side.toLong() * side * 4L > cache.maxSize() }) return
            executor.execute {
                if (run == warmGeneration && ticket == epoch.get() && !suspended && !destroyed) {
                    val bitmap = loadBitmap(component, side)
                    synchronized(lock) {
                        if (run == warmGeneration && ticket == epoch.get() && !suspended && !destroyed) {
                            if (bitmap != null && cache.get(key) == null &&
                                cache.size().toLong() + bitmap.allocationByteCount <= cache.maxSize()) cache.put(key, bitmap)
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
        ++warmGeneration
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
