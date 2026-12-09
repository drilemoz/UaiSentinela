package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Event as TraceEvent
import alsistemas.uaisentinela.launcher.LauncherInteractionHistory.Surface as TraceSurface

import android.app.Activity
import android.app.AlertDialog
import android.net.Uri
import android.os.Build
import android.view.inputmethod.InputMethodManager
import android.app.role.RoleManager
import android.content.Intent
import android.content.ClipData
import android.content.ComponentName
import android.view.DragEvent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.SystemClock
import androidx.core.content.ContextCompat
import java.util.concurrent.Future
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import alsistemas.uaisentinela.MainActivity
import alsistemas.uaisentinela.AppDiagnostics
import alsistemas.uaisentinela.meucelular.BatteryReader
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ScheduledThreadPoolExecutor

/** HOME nativo independente da Activity Flutter. A escolha de launcher é sempre do usuário. */
class LauncherActivity : Activity() {
    private lateinit var design: LauncherDesign
    private lateinit var appearance: LauncherAppearance
    private lateinit var grid: GridView
    private lateinit var root: LinearLayout
    private lateinit var controls: LinearLayout
    private lateinit var heading: LinearLayout
    private lateinit var sectionRow: LinearLayout
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var homeWeather: TextView
    private lateinit var desktopWeather: TextView
    private lateinit var desktopCharging: TextView
    private lateinit var homeSearchBar: LinearLayout
    private val homeExtras by lazy { getSharedPreferences("launcher_home_extras", Context.MODE_PRIVATE) }
    private var homeRecentSearch = false
    private val weatherCache by lazy { LauncherWeatherCache(applicationContext) }
    private val weatherWorker = java.util.concurrent.Executors.newSingleThreadExecutor()
    private var weatherTask: Future<*>? = null
    private var weatherGeneration = 0
    private var clockDialog: LauncherClockDialog? = null
    private var lastClockWeather: LauncherWeatherSnapshot? = null
    private var lastClockSync: String? = null
    private val weatherTick = Runnable { refreshHomeWeather() }
    private fun weatherVisible() = clockDialog != null || (!drawer && homeExtras.getBoolean("weather", true) &&
        (!appearance.desktop || (favorites.page() == 0 && names.clockVisible())))
    private fun stopHomeWeather() {
        weatherGeneration++
        handler.removeCallbacks(weatherTick)
        weatherTask?.cancel(true); weatherTask = null
    }
    private fun scheduleHomeWeather() {
        handler.removeCallbacks(weatherTick)
        if (!active || !weatherVisible()) { stopHomeWeather(); return }
        if (weatherTask == null) handler.post(weatherTick)
    }
    private fun refreshHomeWeather(force: Boolean = false) {
        if (!active || !weatherVisible() || weatherTask != null || weatherWorker.isShutdown) return
        handler.removeCallbacks(weatherTick)
        val ticket = ++weatherGeneration
        val includeSync = clockDialog != null
        fun publish(value: String, snapshot: LauncherWeatherSnapshot?, sync: String?) {
            handler.post {
                if (active && !isDestroyed && ticket == weatherGeneration && weatherVisible()) {
                    if (homeWeather.text.toString() != value) homeWeather.text = value
                    if (desktopWeather.text.toString() != value) desktopWeather.text = value
                    lastClockWeather = snapshot
                    clockDialog?.renderWeather(snapshot)
                    if (sync != null) { lastClockSync = sync; clockDialog?.renderSync(sync) }
                    homeWeather.contentDescription = "Última localização consultada: $value; abrir central do relógio"
                }
            }
        }
        weatherTask = weatherWorker.submit {
            try {
                val cached = weatherCache.readSnapshot()
                val sync = if (includeSync) runCatching { syncCenter.widgetSummary() }.getOrNull() else null
                publish(weatherCache.readLabel(cached), cached, sync)
                runCatching { weatherCache.refreshIfDue(force) }
                val updated = weatherCache.readSnapshot()
                publish(weatherCache.readLabel(updated), updated, sync)
            } finally {
                handler.post {
                    if (ticket == weatherGeneration && !isDestroyed) {
                        weatherTask = null
                        if (active && weatherVisible()) {
                            if (!includeSync && clockDialog != null) handler.post(weatherTick)
                            else handler.postDelayed(weatherTick, 60_000L)
                        }
                    }
                }
            }
        }
    }

    private lateinit var battery: TextView
    private lateinit var role: Button
    private lateinit var search: EditText
    private lateinit var searchRow: LinearLayout
    private lateinit var drawerSettingsButton: Button
    private lateinit var clearSearch: Button
    private lateinit var drawerBack: Button
    private lateinit var drawerSearchButton: android.widget.ImageButton
    private var searchExpanded = false
    private lateinit var drawerIndex: Button
    private var drawerEntries = emptyList<LauncherDrawerPolicy.Entry<LauncherApp>>()
    private val drawerResultCache = LauncherDrawerPolicy.ResultCache<LauncherApp>()
    private var recentInstalled = emptyList<LauncherApp>()
    private var warmPressured = false
    private val drawerWarm = Runnable {
        if (LauncherMemoryPolicy.shouldPrewarm(active, drawer, searchExpanded, loaded, warmPressured)) {
            icons.prewarm(apps.map { it.component })
        }
    }
    private fun scheduleDrawerWarm() {
        handler.removeCallbacks(drawerWarm)
        icons.stopPrewarm()
        if (LauncherMemoryPolicy.shouldPrewarm(active, drawer, searchExpanded, loaded, warmPressured)) {
            handler.postDelayed(drawerWarm, LauncherMemoryPolicy.WARM_DELAY_MS)
        }
    }
    private lateinit var adapter: AppsAdapter
    private lateinit var empty: TextView
    private lateinit var desktopEmpty: LinearLayout
    private lateinit var desktopEmptyLabel: TextView
    private lateinit var desktopClock: LinearLayout
    private lateinit var clockSurface: LauncherClockSurface
    private var clockDrag: Any? = null
    private var clockEdit: LauncherClockConfig? = null
    private var clockEditTouch = false
    private var clockEditBackground: android.graphics.drawable.Drawable? = null
    private var clockEditSplitParents = emptyList<Pair<android.view.ViewGroup, Boolean>>()
    private var appliedClockSize = -1
    private var appliedClockStyle: LauncherClockStyle? = null
    private var appliedClockFrame: LauncherClockStylePolicy.Frame? = null
    private lateinit var iconOverrides: LauncherIconOverrides
    private var pendingIconImage: ComponentName? = null
    private var iconEditGeneration = 0
    private lateinit var names: LauncherNames
    private lateinit var externalWidget: LauncherExternalWidget
    private lateinit var widgetStrip: LauncherWidgetStrip
    private lateinit var widgetConfig: LauncherWidgetConfig
    private lateinit var folders: LauncherFolders
    private lateinit var folderStrip: android.widget.HorizontalScrollView
    private lateinit var folderRow: LinearLayout
    private lateinit var favorites: LauncherFavorites
    private lateinit var dock: LauncherDock
    private lateinit var dockPanel: LinearLayout
    private lateinit var dockRow: LinearLayout
    private lateinit var gestureHandle: TextView
    private val DOCK_DRAWER_TAG = Any()
    private lateinit var homePanel: LinearLayout
    private lateinit var modeButton: Button
    private lateinit var sectionTitle: TextView
    private lateinit var pageBar: LinearLayout
    private lateinit var pageIndicator: Button
    private lateinit var previousPage: Button
    private lateinit var nextPage: Button
    private lateinit var diagnostics: LauncherDiagnostics
    private var backupRevision = LauncherBackupStore.revision
    private lateinit var updates: LauncherUpdateCenter
    private lateinit var syncCenter: LauncherSyncCenter
    private var energyDialog: LauncherEnergyDialog? = null
    private lateinit var organizeButton: Button
    private var organizing = false
    private enum class Area { FAVORITES, DOCK, DRAWER }
    private data class LocalDrag(val component: ComponentName, val area: Area, val source: View,
        val directPage: Int? = null, var changed: Boolean = false)
    private var localDrag: LocalDrag? = null
    private data class PendingAppPress(val app: LauncherApp, val tile: View, val drawer: Boolean, val page: Int, val x: Float, val y: Float, val area: Area = if (drawer) Area.DRAWER else Area.FAVORITES)
    private var gridPressPoint: Pair<Float, Float>? = null
    private var gridPressMoved = false
    private var gridScrollState = android.widget.AbsListView.OnScrollListener.SCROLL_STATE_IDLE
    private var traceTouchSurface: TraceSurface? = null
    private var pendingAppPress: PendingAppPress? = null
    private var appActionsPopup: android.widget.PopupWindow? = null
    private var heldAppMenu: android.widget.PopupWindow? = null
    private val iconGesture = LauncherIconGesture<PendingAppPress>()
    private val fallbackPress: PendingAppPress? get() = iconGesture.holdTarget
    private val fallbackHold = Runnable {
        val press = fallbackPress
        if (press != null && pendingAppPress == null && validAppPress(press)) {
            trace(TraceEvent.FALLBACK_HOLD)
            queueAppPress(press.tile, press.app)
        }
    }
    private var catalogAfterPopup: (() -> Unit)? = null
    private val appPressMenu = Runnable {
        val press = pendingAppPress
        if (press != null && validAppPress(press)) {
            // Keep the original pointer stream alive in the Activity. The preview is
            // non-touchable, so a later move can still become a local drag.
            gestureStart = null
            cancelGridTouch()
            trace(TraceEvent.MENU_PREVIEW)
            showAppActions(press.app, press.tile, preview = true)
        } else clearAppPress()
    }
    private var workspaceRefreshPending = false
    private var gestureStart: Pair<Float, Float>? = null
    private var verticalLoopEdge = 0
    private var gestureConsumed = false
    private var gestureStartedAt = 0L
    private var drawer = false
    private var drawerPage = 0
    private val drawerPosition by lazy { getSharedPreferences("launcher_drawer_position", Context.MODE_PRIVATE) }
    private var drawerRestorePending = false
    private fun rememberDrawer() = drawerPosition.getBoolean("remember", true)

    private fun saveDrawerPosition() {
        if (!drawer || searchExpanded || drawerRestorePending || !loaded || !rememberDrawer()) return
        val index = if (horizontalDrawer()) drawerPage * drawerPageSize else grid.firstVisiblePosition
        val anchor = adapter.drawerResults.getOrNull(index)?.component?.flattenToString() ?: return
        drawerPosition.edit().putString("anchor", anchor).putInt("index", index).apply()
    }

    private fun restoreDrawerPosition() {
        if (!drawerRestorePending || !drawer || searchExpanded || !loaded) return
        val index = if (rememberDrawer()) LauncherCatalogRestorePolicy.index(
            adapter.drawerResults.map { it.component.flattenToString() },
            drawerPosition.getString("anchor", null), drawerPosition.getInt("index", 0)) else 0
        drawerRestorePending = false
        if (horizontalDrawer()) {
            drawerPage = index / drawerPageSize.coerceAtLeast(1)
            filterDrawer(); renderPages(); grid.setSelection(0)
        } else grid.setSelection(index)
    }

    private var gridColumns = 1
    private var gridRowHeight = 0
    private var drawerRowLayout: LauncherGridPolicy.DrawerRows? = null
    private val labelMeasure by lazy { TextView(this) }
    private var gridRowLayoutHeight = -1
    // HOME, drawer and search can share the same GridView bounds temporarily.
    // Rebind only after the parent has applied the new visibility and insets.
    private var drawerGeometryDirty = true
    private val drawerGeometryPreDraw = android.view.ViewTreeObserver.OnPreDrawListener {
        if (!drawer || !drawerGeometryDirty || grid.width <= 0 || grid.height <= 0 ||
            gridPressPoint != null || pendingAppPress != null || localDrag != null || appActionsPopup != null) {
            true
        } else {
            drawerGeometryDirty = false
            updateGridColumns(refresh = false)
            filterDrawer()
            renderPages()
            if (horizontalDrawer() || searchExpanded) grid.setSelection(0)
            // Force recycled cells to use the final plan, outside GridView.onLayout.
            grid.invalidateViews()
            restoreDrawerPosition()
            grid.requestLayout()
            false // Do not display a frame with the previous surface's row geometry.
        }
    }
    private var drawerPageSize = 1
    private fun horizontalDrawer() = drawer && !searchExpanded && appearance.drawerMode == "horizontal"
    private fun listDrawer() = drawer && appearance.drawerMode == "list"
    private fun tileIconSize() = if (drawer) appearance.drawerIconSize else appearance.iconSize
    private fun tileLabelSize() = if (drawer) appearance.drawerLabelSize else appearance.homeLabelSize
    private fun gridGap(vertical: Boolean): Int = dp(if (drawer) LauncherGridPolicy.spacing(appearance.drawerGap, 4)
        else LauncherGridPolicy.homeSpacing(if (vertical) appearance.homeVerticalGap else appearance.homeHorizontalGap,
            if (vertical && !compact && !appearance.desktop) 8 else 4))

    /** Cancel all transforms before any new layout, touch, drag or lifecycle exit. */
    private fun resetDrawerMotion() {
        if (!::grid.isInitialized) return
        grid.animate().cancel()
        grid.alpha = 1f
        grid.translationY = 0f
        grid.translationX = 0f
        grid.scaleX = 1f
        grid.scaleY = 1f
    }

    /** Animate only the newly rendered grid, never the window, widget host or wallpaper. */
    private fun animateDrawerContent(pageChange: Boolean = false) {
        resetDrawerMotion()
        val plan = LauncherGridPolicy.drawerMotion(appearance.drawerTransition, drawer, pageChange,
            active && grid.isShown && grid.isAttachedToWindow && localDrag == null && !organizing &&
                (drawer || !externalWidget.hasVisibleWidgets()),
            android.animation.ValueAnimator.areAnimatorsEnabled()) ?: return
        grid.alpha = plan.alpha
        grid.translationY = plan.offsetDp * resources.displayMetrics.density
        grid.scaleX = plan.scale
        grid.scaleY = plan.scale
        grid.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .setDuration(plan.durationMs).start()
    }
    private fun animatePageContent(style: String, direction: Int) {
        resetDrawerMotion()
        val plan = LauncherGridPolicy.pageMotion(style, direction,
            active && grid.isShown && grid.isAttachedToWindow && localDrag == null && !organizing &&
                clockEdit == null && clockDrag == null && (drawer || !externalWidget.hasVisibleWidgets()),
            android.animation.ValueAnimator.areAnimatorsEnabled()) ?: return
        grid.alpha = plan.alpha
        grid.translationX = dp(plan.offsetDp).toFloat()
        grid.scaleX = plan.scale; grid.scaleY = plan.scale
        grid.animate().alpha(1f).translationX(0f).scaleX(1f).scaleY(1f)
            .setInterpolator(android.view.animation.DecelerateInterpolator()).setDuration(plan.durationMs).start()
    }
    private var loaded = false
    private var apps = emptyList<LauncherApp>()
    private var appsByComponent = emptyMap<android.content.ComponentName, LauncherApp>()
    private lateinit var icons: LauncherIcons
    private var appLoad: Future<*>? = null
    private var appsDirty = true
    private var lastAppsLoad = 0L
    private var packagesRegistered = false
    private val packageChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            AppDiagnostics.launcherStage("packageChanged")
            icons.invalidatePack()
            val draggingFromDrawer = localDrag?.area == Area.DRAWER
            finishClockEdit(false)
            cancelClockDrag()
            cancelOrganizationDrag()
            if (draggingFromDrawer) setOrganizing(false)
            appsDirty = true
            // A replacement may emit several broadcasts; discard stale work once and
            // coalesce the expensive catalog/icon refresh at the end of the burst.
            generation++
            appLoad?.cancel(true)
            appLoad = null
            handler.removeCallbacks(packageReload)
            if (active) handler.postDelayed(packageReload, LauncherRefreshPolicy.PACKAGE_DELAY_MS)
        }
    }
    private var backCallback: (() -> Unit)? = null
    private val handler = Handler(Looper.getMainLooper())
    private val worker = ScheduledThreadPoolExecutor(1).apply { removeOnCancelPolicy = true }
    private var active = false
    private var homeIntentSeen = false
    private val externalLaunchGate = LauncherLaunchGate<ComponentName>()
    private var lastWindowFocus: Boolean? = null
    private var generation = 0
    private val packageReload = Runnable { if (active && appsDirty) loadApps(force = true) }
    private fun dashboardClockVisible() = !drawer && !appearance.desktop
    private fun batteryVisible() = !drawer && !appearance.desktop && appearance.showBattery
    private fun desktopChargingVisible() = !drawer && appearance.desktop && favorites.page() == 0 && names.clockVisible() && homeExtras.getBoolean("charging", true)
    private var lastBatteryRefresh: Long? = null
    private fun telemetryDelay(): Long? = LauncherRefreshPolicy.nextDelay(
        active, dashboardClockVisible(), batteryVisible() || energyDialog != null || clockDialog != null || widgetStrip.energyVisible() || desktopChargingVisible(),
        widgetStrip.refreshDelay(), System.currentTimeMillis(),
        LauncherRefreshPolicy.remaining(lastBatteryRefresh, SystemClock.elapsedRealtime(), LauncherRefreshPolicy.BATTERY_MS))

    private fun restartTelemetry() {
        handler.removeCallbacks(tick)
        if (active && telemetryDelay() != null) handler.post(tick)
    }

    private val tick = object : Runnable {
        override fun run() {
            if (!active) return
            try { refreshTelemetry() }
            catch (error: Exception) { AppDiagnostics.launcherFailure("tick", error) }
            try { widgetStrip.refresh() }
            catch (error: Exception) { AppDiagnostics.launcherFailure("widgetTick", error) }
            telemetryDelay()?.let { handler.postDelayed(this, it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppDiagnostics.launcherStage("create")
        homeIntentSeen = savedInstanceState?.getBoolean("homeIntentSeen") == true || intent?.hasCategory(Intent.CATEGORY_HOME) == true
        appearance = LauncherAppearance.read(this)
        design = LauncherDesign.read(this)
        setTheme(if (design.dark) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar)
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        diagnostics = LauncherDiagnostics(this)
        updates = LauncherUpdateCenter(this)
        syncCenter = LauncherSyncCenter(this) {
            if (active && ::widgetStrip.isInitialized) { widgetStrip.invalidateReading(); restartTelemetry() }
        }
        iconOverrides = LauncherIconOverrides(this)
        pendingIconImage = savedInstanceState?.getString("pendingIconImage")?.takeIf(LauncherBackupPolicy::component)?.let(ComponentName::unflattenFromString)
        icons = LauncherIcons(this, LauncherIconRasterPolicy.size(dp(appearance.drawerIconSize)), appearance.iconPack)
        val packages = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        packagesRegistered = runCatching {
            ContextCompat.registerReceiver(this, packageChanges, packages, ContextCompat.RECEIVER_NOT_EXPORTED)
            true
        }.getOrDefault(false)
        externalWidget = LauncherExternalWidget(this, design)
        widgetConfig = LauncherWidgetSettings.read(this)
        folders = LauncherFolders(this)
        favorites = LauncherFavorites(this)
        dock = LauncherDock(this)
        names = LauncherNames(this)
        drawer = savedInstanceState?.getBoolean("drawer") ?: false
        drawerRestorePending = drawer
        AppDiagnostics.launcherStage("buildContent")
        searchExpanded = drawer && (savedInstanceState?.getBoolean("searchExpanded") == true || !savedInstanceState?.getString("search").isNullOrEmpty())
        homeRecentSearch = searchExpanded && savedInstanceState?.getBoolean("homeRecentSearch") == true
        buildContent(savedInstanceState?.getString("search").orEmpty())
        AppDiagnostics.launcherStage(if (savedInstanceState == null) "createdFresh" else "createdRestored")
        AppDiagnostics.launcherStage(if (isTaskRoot) "homeTaskRoot" else "homeNotTaskRoot")
    }

    override fun onStart() {
        super.onStart()
        AppDiagnostics.launcherStage("startWidgetHost")
        externalWidget.onStart()
        externalWidget.setDrawer(drawer)
    }

    override fun onStop() {
        AppDiagnostics.launcherStage("stop")
        externalWidget.onStop()
        icons.suspend()
        AppDiagnostics.launcherStage("iconCacheSuspended")
        super.onStop()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == LauncherIconOverridePolicy.REQUEST_IMAGE) {
            val target = pendingIconImage
            pendingIconImage = null
            val uri = if (resultCode == RESULT_OK) data?.data else null
            if (target != null && uri != null && uri.scheme == "content") {
                val ticket = ++iconEditGeneration
                worker.execute {
                    val bytes = runCatching { iconOverrides.decode(uri) }.getOrNull()
                    handler.post {
                        if (!isDestroyed && !isFinishing && ticket == iconEditGeneration && backupRevision == LauncherBackupStore.revision) {
                            if (bytes != null && iconTargetAvailable(target) && iconOverrides.install(target, bytes)) iconChanged()
                            else Toast.makeText(this, "Não foi possível importar a imagem", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            return
        }
        if (requestCode == LauncherSyncQrActivity.REQUEST) {
            val code = if (resultCode == RESULT_OK) data?.getStringExtra(LauncherSyncQrActivity.EXTRA_CODE) else null
            data?.removeExtra(LauncherSyncQrActivity.EXTRA_CODE)
            window.decorView.post {
                if (!isFinishing && !isDestroyed) syncCenter.show(code?.takeIf(LauncherSyncClient::validCode))
            }
            return
        }
        if (diagnostics.onResult(requestCode, resultCode, data)) return
        if (externalWidget.onResult(requestCode, resultCode, data)) externalWidget.setDrawer(drawer)
    }

    override fun onResume() {
        super.onResume()
        active = true
        warmPressured = false
        lastBatteryRefresh = null
        externalLaunchGate.reset()
        AppDiagnostics.launcherStage("resume")
        if (backupRevision != LauncherBackupStore.revision) {
            backupRevision = LauncherBackupStore.revision
            active = false
            recreate()
            return
        }
        val nextAppearance = LauncherAppearance.read(this)
        val next = LauncherDesign.read(this)
        if (next != design || nextAppearance != appearance) {
            active = false
            AppDiagnostics.launcherStage("recreateAppearance")
            recreate()
            return
        }
        refreshRole()
        val refreshIcons = icons.resume()
        if (workspaceRefreshPending) filterApps()
        else if (refreshIcons) {
            adapter.notifyDataSetChanged()
            renderDock()
            renderFolders()
        }
        scheduleDrawerWarm()
        externalWidget.render()
        externalWidget.setDrawer(drawer)
        val nextWidgets = LauncherWidgetSettings.read(this)
        if (nextWidgets != widgetConfig) {
            widgetConfig = nextWidgets
            widgetStrip.render(widgetConfig, drawer)
        }
        lastBatteryRefresh = null
        widgetStrip.invalidateReading()
        restartTelemetry()
        scheduleHomeWeather()
        loadApps()
        updates.onResume()
        syncCenter.resume()
        AppDiagnostics.launcherStage("resumed")
        if (intent.getBooleanExtra("open_launcher_settings", false)) {
            intent.removeExtra("open_launcher_settings")
            returnToWorkspace()
            showLauncherSettings()
        }
    }

    override fun onPause() {
        resetDrawerMotion()
        finishTraceTouch(TraceEvent.INTERRUPTED)
        saveDrawerPosition()
        stopHomeWeather()
        clearAppPress()
        AppDiagnostics.launcherStage("pause")
        active = false
        scheduleDrawerWarm()
        widgetStrip.invalidateReading()
        catalogAfterPopup = null
        appActionsPopup?.dismiss()
        appActionsPopup = null
        diagnostics.onPause()
        finishClockEdit(false)
        cancelClockDrag()
        cancelOrganizationDrag()
        if (organizing) setOrganizing(false)
        updates.onPause()
        syncCenter.pause()
        syncCenter.close()
        clockDialog?.dialog?.dismiss()
        clockDialog = null
        lastClockSync = null
        energyDialog?.dialog?.dismiss()
        energyDialog = null
        generation++
        appLoad?.cancel(true)
        appLoad = null
        handler.removeCallbacks(tick)
        handler.removeCallbacks(packageReload)
        super.onPause()
    }

    override fun onDestroy() {
        resetDrawerMotion()
        if (::grid.isInitialized && grid.viewTreeObserver.isAlive) {
            grid.viewTreeObserver.removeOnPreDrawListener(drawerGeometryPreDraw)
        }
        clearAppPress()
        AppDiagnostics.launcherStage(if (isChangingConfigurations) "destroyConfiguration" else if (isFinishing) "destroyFinishing" else "destroy")
        active = false
        catalogAfterPopup = null
        appActionsPopup?.dismiss()
        appActionsPopup = null
        finishClockEdit(false)
        cancelClockDrag()
        diagnostics.close()
        externalWidget.destroy()
        updates.destroy()
        syncCenter.pause()
        syncCenter.close()
        clockDialog?.dialog?.dismiss()
        clockDialog = null
        lastClockSync = null
        energyDialog?.dialog?.dismiss()
        energyDialog = null
        generation++
        handler.removeCallbacksAndMessages(null)
        updateBackCallback(false)
        if (packagesRegistered) unregisterReceiver(packageChanges)
        appLoad?.cancel(true)
        icons.destroy()
        drawerResultCache.clear()
        stopHomeWeather()
        weatherWorker.shutdownNow()
        worker.shutdownNow()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        saveDrawerPosition()
        outState.putBoolean("homeIntentSeen", homeIntentSeen)
        outState.putBoolean("drawer", drawer)
        outState.putString("search", search.text.toString())
        outState.putBoolean("searchExpanded", searchExpanded)
        outState.putBoolean("homeRecentSearch", homeRecentSearch && searchExpanded)
        pendingIconImage?.let { outState.putString("pendingIconImage", it.flattenToString()) }
        super.onSaveInstanceState(outState)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeIntentSeen = true
            AppDiagnostics.launcherStage("homeIntent")
            returnToWorkspace()
        } else if (intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
            AppDiagnostics.launcherStage("launcherIntent")
            returnToWorkspace()
        }
    }

    private fun returnToWorkspace() {
        clearAppPress()
        // HOME can arrive while this Activity is already on the workspace.
        // Do not reset the grid/scroll or rebuild widgets on redundant HOME intents.
        finishClockEdit(false)
        cancelClockDrag()
        if (localDrag?.directPage != null) cancelOrganizationDrag()
        if (drawer) showDrawer(false)
        if (organizing) setOrganizing(false)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (lastWindowFocus == hasFocus) return
        lastWindowFocus = hasFocus
        AppDiagnostics.launcherStage(if (hasFocus) "windowFocusGained" else "windowFocusLost")
    }

    private fun dp(value: Int) = LauncherDesign.dp(this, value)
    private val compact: Boolean get() = LauncherLayoutPolicy.compact(appearance.layoutStyle, resources.configuration.screenHeightDp)
    private fun gap() = if (compact) 6 else 10
    private fun label(value: String, size: Float, color: Int = design.text, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun button(value: String, onClick: () -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        textSize = 14f
        setTextColor(design.primary)
        background = design.interactive(this@LauncherActivity, design.raised)
        minHeight = dp(48)
        setPadding(dp(8), dp(8), dp(8), dp(8))
        setOnClickListener { onClick() }
    }

    /** Flat controls for the desktop; keep touch targets at least 48 dp. */
    private fun desktopButton(value: String, description: String, onClick: () -> Unit) = button(value, onClick).apply {
        contentDescription = description
        textSize = 23f
        setTextColor(design.text)
        background = design.interactive(this@LauncherActivity, android.graphics.Color.TRANSPARENT, outlined = false)
        stateListAnimator = null
        elevation = 0f
        minimumWidth = dp(48)
        minWidth = dp(48)
        setPadding(0, 0, 0, 0)
    }

    private fun vertical() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun add(view: View, top: Int = 0) {
        controls.addView(view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) })
    }

    private val wallpaperVisible: Boolean get() = LauncherWallpaperPolicy.visible(appearance.desktop, appearance.systemWallpaper, drawer) ||
        LauncherOpacityPolicy.drawerWallpaper(appearance.desktop, appearance.systemWallpaper, drawer, appearance.drawerOpacity)

    /** White labels with shadow on wallpaper; ordinary theme colors elsewhere. */
    private fun wallpaperLabel(view: TextView, normalColor: Int) {
        view.setTextColor(if (wallpaperVisible) Color.WHITE else normalColor)
        if (wallpaperVisible) view.setShadowLayer(dp(2).toFloat(), 0f, dp(1).toFloat(), Color.BLACK)
        else view.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT)
    }

    @Suppress("DEPRECATION")
    private fun renderWallpaper() {
        val visible = wallpaperVisible
        if (visible) window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        root.background = if (visible) ColorDrawable(if (drawer)
            LauncherOpacityPolicy.withOpacity(Color.BLACK, appearance.drawerOpacity)
            else LauncherWallpaperPolicy.scrim(appearance.wallpaperShade)) else design.backdrop()
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !visible && !design.dark
            isAppearanceLightNavigationBars = !visible && !design.dark
        }
        if (appearance.desktop) {
            listOf(previousPage, pageIndicator, nextPage).forEach { wallpaperLabel(it, design.muted) }
        }
        wallpaperLabel(gestureHandle, design.muted)
        wallpaperLabel(clock, design.text)
        wallpaperLabel(date, design.muted)
        if (appearance.desktop) for (i in 0 until desktopClock.childCount) wallpaperLabel(desktopClock.getChildAt(i) as TextView, design.text)
        wallpaperLabel(desktopEmptyLabel, design.muted)
        wallpaperLabel(sectionTitle, design.muted)
        wallpaperLabel(empty, design.muted)
        // Search field itself remains opaque; only surrounding flat controls need wallpaper contrast.
        for (i in 0 until searchRow.childCount) {
            val child = searchRow.getChildAt(i)
            if (child is Button) wallpaperLabel(child, design.text)
        }
        wallpaperLabel(drawerBack, design.text)
        drawerSearchButton.setColorFilter(if (visible) Color.WHITE else design.text)
        wallpaperLabel(drawerIndex, design.text)
        wallpaperLabel(drawerSettingsButton, design.text)
        dockPanel.background = if (!appearance.dockBackground) null else if (appearance.dockOpacity == 0) null else if (visible && appearance.dockOpacity == LauncherOpacityPolicy.AUTO)
            design.shape(this, LauncherWallpaperPolicy.dockColor(), radius = 24, outlined = false)
        else design.shape(this, LauncherOpacityPolicy.dockColor(appearance.dockOpacity, visible, design.surface), radius = 24,
            outlined = !appearance.desktop && appearance.dockOpacity == LauncherOpacityPolicy.AUTO)
    }

    private fun openWallpaperPicker() {
        launchSafely(Intent(Intent.ACTION_SET_WALLPAPER), "Seletor de papel de parede indisponível. Use as configurações do Android.")
    }

    private fun buildContent(query: String) {
        // Transparent surface, not a copied wallpaper bitmap. Opaque root in the drawer/panel.
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window.setFormat(PixelFormat.TRANSLUCENT)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !design.dark
            isAppearanceLightNavigationBars = !design.dark
        }
        root = vertical().apply {
            background = design.backdrop()
            isFocusableInTouchMode = true
            setOnDragListener { _, event -> handleDirectDrop(event) }
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            val horizontal = dp(LauncherLayoutPolicy.horizontalMargin(appearance.desktop, drawer, compact, appearance.homeHorizontalMargin))
            val vertical = dp(LauncherLayoutPolicy.verticalMargin(appearance.desktop, drawer, compact, appearance.homeVerticalMargin))
            view.setPadding(horizontal + bars.left, vertical + bars.top, horizontal + bars.right, vertical + maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        setContentView(root)
        ViewCompat.requestApplyInsets(root)
        root.requestFocus()
        controls = vertical()
        val landscape = !appearance.desktop && resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        if (landscape) {
            root.orientation = LinearLayout.HORIZONTAL
            val scroll = android.widget.ScrollView(this).apply { addView(controls) }
            root.addView(scroll, LinearLayout.LayoutParams(0, -1, 1f).apply { marginEnd = dp(16) })
        } else {
            // Measure against actual available height, including IME and multi-window insets.
            val scroll = object : android.widget.ScrollView(this) {
                override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                    val mode = View.MeasureSpec.getMode(heightMeasureSpec)
                    val size = View.MeasureSpec.getSize(heightMeasureSpec)
                    val bounded = if (mode == View.MeasureSpec.UNSPECIFIED || size <= 0) heightMeasureSpec
                        else View.MeasureSpec.makeMeasureSpec(LauncherLayoutPolicy.controlLimit(size, compact), View.MeasureSpec.AT_MOST)
                    super.onMeasure(widthMeasureSpec, bounded)
                }
            }.apply {
                isFillViewport = false
                isVerticalScrollBarEnabled = true
                addView(controls)
            }
            root.addView(scroll, LinearLayout.LayoutParams(-1, -2))
        }
        heading = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        modeButton = button("Aplicativos") { showDrawer(!drawer) }
        heading.addView(modeButton, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(8) })
        heading.addView(button("⚙") { showLauncherSettings() }.apply {
            contentDescription = "Configurações do launcher"
            textSize = 22f
        }, LinearLayout.LayoutParams(dp(52), dp(48)))
        add(heading)
        homePanel = vertical()
        add(homePanel, if (appearance.desktop) 0 else gap())
        val hero = vertical().apply {
            background = design.shape(this@LauncherActivity, design.surface, radius = 22)
            setPadding(dp(14), dp(if (compact) 6 else 12), dp(14), dp(if (compact) 6 else 12))
        }
        clock = label("", if (compact) 32f else 44f, bold = true).apply {
            setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL))
            minHeight = dp(48)
            gravity = Gravity.CENTER_VERTICAL
            contentDescription = "Relógio; abrir central de horário, clima e bateria"
        }
        date = label("", 13f, design.muted)
        val timeColumn = vertical().apply { addView(clock); addView(date) }
        homeWeather = label("Clima · abrir para atualizar", 13f, design.muted).apply {
            gravity = Gravity.CENTER; minHeight = dp(48); maxLines = 3
            contentDescription = "Previsão da última localização consultada; abrir central do relógio"
            setOnClickListener { openModule(LauncherModule.CLOCK) }
            visibility = if (homeExtras.getBoolean("weather", true)) View.VISIBLE else View.GONE
        }
        hero.addView(LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(timeColumn, LinearLayout.LayoutParams(0, -2, 1.2f))
            addView(homeWeather, LinearLayout.LayoutParams(0, -2, 1f))
        })
        hero.visibility = if (appearance.desktop) View.GONE else View.VISIBLE
        homePanel.addView(hero)
        battery = label("Lendo bateria…", 15f, bold = true).apply {
            background = design.interactive(this@LauncherActivity, design.surface, radius = 16)
            setPadding(dp(14), dp(gap()), dp(14), dp(gap()))
            minimumHeight = dp(48)
            isFocusable = true
            setOnClickListener { showEnergy() }
        }
        battery.visibility = if (appearance.showBattery && !appearance.desktop) View.VISIBLE else View.GONE
        homePanel.addView(battery, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(gap()) })
        val actions = LinearLayout(this)
        actions.addView(button("Abrir Sentinela") { openSentinela() }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(6) })
        role = button("Definir início") { requestHome() }
        actions.addView(role, LinearLayout.LayoutParams(0, -2, 1f))
        actions.visibility = if (appearance.desktop) View.GONE else View.VISIBLE
        homePanel.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(gap()) })
        homeSearchBar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            val surfaceColor = if (wallpaperVisible) (design.surface and 0x00FFFFFF) or 0xD9000000.toInt() else design.raised
            background = design.shape(this@LauncherActivity, surfaceColor, radius = 26, outlined = false)
            val searchControl = button("Pesquisar aplicativos") {
                homeRecentSearch = true
                showDrawer(true); setDrawerSearch(true)
            }.apply {
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                setTextColor(design.muted)
                textSize = 14f
                setSingleLine(true)
                ellipsize = android.text.TextUtils.TruncateAt.END
                background = design.interactive(this@LauncherActivity, Color.TRANSPARENT, radius = 26, outlined = false)
                stateListAnimator = null
                elevation = 0f
                setPaddingRelative(dp(16), 0, dp(6), 0)
                val magnifier = HomeSearchGlyph(false, design.muted).apply { setBounds(0, 0, dp(22), dp(22)) }
                setCompoundDrawablesRelative(magnifier, null, null, null)
                compoundDrawablePadding = dp(10)
                contentDescription = "Pesquisar aplicativos"
            }
            addView(searchControl, LinearLayout.LayoutParams(0, dp(48), 1f))
            addView(View(this@LauncherActivity).apply { setBackgroundColor(design.border) }, LinearLayout.LayoutParams(dp(1), dp(24)))
            addView(android.widget.ImageButton(this@LauncherActivity).apply {
                background = design.interactive(this@LauncherActivity, Color.TRANSPARENT, radius = 24, outlined = false)
                stateListAnimator = null
                elevation = 0f
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(12), dp(12), dp(12), dp(12))
                setImageDrawable(runCatching { packageManager.getApplicationIcon("com.android.vending") }.getOrNull()
                    ?: HomeSearchGlyph(true, design.primary))
                contentDescription = "Abrir Google Play Store"
                tooltipText = "Google Play Store"
                setOnClickListener { openPlayStore() }
            }, LinearLayout.LayoutParams(dp(48), dp(48)))
            visibility = if (homeExtras.getBoolean("search", true)) View.VISIBLE else View.GONE
        }
        homePanel.addView(homeSearchBar, LinearLayout.LayoutParams(-1, -2))
        homePanel.addView(externalWidget.view, LinearLayout.LayoutParams(-1, -2))
        search = LauncherSettingsUi(this, design).searchField("Buscar aplicativos").apply {
            // The drawer retains its existing surface and search IME behavior.
            background = design.shape(this@LauncherActivity, design.surface, radius = 24, outlined = false)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setText(query)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                    getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(windowToken, 0)
                    clearFocus()
                    root.requestFocus()
                    true
                } else false
            }
        }
        searchRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        searchRow.addView(search, LinearLayout.LayoutParams(0, dp(48), 1f))
        clearSearch = desktopButton("×", "Fechar pesquisa e limpar filtro") { setDrawerSearch(false) }
        searchRow.addView(clearSearch, LinearLayout.LayoutParams(dp(48), dp(48)))
        sectionTitle = label("Favoritos", 15f, design.muted, true)
        sectionRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        drawerBack = desktopButton("‹", "Voltar à tela inicial") { showDrawer(false) }
        sectionRow.addView(drawerBack, LinearLayout.LayoutParams(dp(48), dp(48)))
        sectionRow.addView(sectionTitle, LinearLayout.LayoutParams(0, -2, 1f))
        organizeButton = button("Organizar") { setOrganizing(!organizing) }
        sectionRow.addView(organizeButton, LinearLayout.LayoutParams(-2, -2))
        drawerSearchButton = android.widget.ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_search)
            setColorFilter(design.text)
            background = design.interactive(this@LauncherActivity, Color.TRANSPARENT, outlined = false)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(12), dp(12), dp(12), dp(12))
            contentDescription = "Buscar aplicativos"
            setOnClickListener { setDrawerSearch(!searchExpanded) }
        }
        sectionRow.addView(drawerSearchButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        drawerIndex = desktopButton("A–Z", "Índice alfabético de aplicativos") { showDrawerIndex() }.apply { textSize = 13f }
        sectionRow.addView(drawerIndex, LinearLayout.LayoutParams(dp(56), dp(48)))
        drawerSettingsButton = desktopButton("⚙", "Configurações da gaveta") { showDrawerSettings() }
        sectionRow.addView(drawerSettingsButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        add(sectionRow, 2)
        add(searchRow)
        empty = label("Carregando aplicativos…", 14f, design.muted)
        add(empty, 6)
        adapter = AppsAdapter()
        grid = GridView(this).apply {
            // Avoid platform selection rectangles on empty desktop cells.
            setSelector(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
            numColumns = GridView.AUTO_FIT
            columnWidth = tileWidth()
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            verticalSpacing = dp(if (compact) 4 else 8)
            horizontalSpacing = dp(4)
            gravity = Gravity.CENTER
            adapter = this@LauncherActivity.adapter
            setOnScrollListener(object : android.widget.AbsListView.OnScrollListener {
                override fun onScrollStateChanged(view: android.widget.AbsListView?, state: Int) { gridScrollState = state }
                override fun onScroll(view: android.widget.AbsListView?, first: Int, visible: Int, total: Int) = Unit
            })
            setOnItemClickListener { _, _, position, _ ->
                val app = this@LauncherActivity.adapter.getItem(position)
                trace(if (app != null) TraceEvent.GRID_CLICK_APP else TraceEvent.GRID_CLICK_EMPTY, gridTraceSurface())
                if (app != null) {
                    // Physical icon taps are owned by routeTouchEvent; native callbacks remain for accessibility/keyboard.
                    if (!iconGesture.ownsStream) activateGridApp(app, grid.getChildAt(position - grid.firstVisiblePosition))
                } else if (organizing && appearance.desktop && !drawer && !iconGesture.ownsStream) chooseCellApp(this@LauncherActivity.adapter.logicalPosition(position))
            }
            setOnItemLongClickListener { _, tile, position, _ ->
                if (iconGesture.ownsStream) return@setOnItemLongClickListener true
                trace(TraceEvent.GRID_LONG_CLICK, gridTraceSurface())
                this@LauncherActivity.adapter.getItem(position)?.let {
                    if (drawer && appearance.desktop && getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled != true) queueAppPress(tile, it)
                    else if (appearance.desktop && !drawer && loaded &&
                        getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled != true) {
                        queueAppPress(tile, it)
                    } else if (organizing && !drawer && !appearance.desktop) beginOrganizationDrag(tile, it, Area.FAVORITES)
                    else showAppActions(it, tile)
                } ?: if (appearance.desktop && !drawer && !organizing) showDesktopActions() else Unit
                true
            }
        }
        grid.setOnDragListener { _, event -> handleOrganizationDrop(event, Area.FAVORITES) }
        grid.addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            val boundsChanged = right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop
            if (drawer) {
                if (boundsChanged || grid.height != gridRowLayoutHeight) drawerGeometryDirty = true
            } else if (boundsChanged || grid.height != gridRowLayoutHeight) updateGridColumns()
        }
        grid.viewTreeObserver.addOnPreDrawListener(drawerGeometryPreDraw)
        // The grid keeps its own vertical scroll; the dock stays outside it.
        val workspace = vertical()
        root.addView(workspace, if (landscape) LinearLayout.LayoutParams(0, -1, 1f)
            else LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(8) })
        widgetStrip = LauncherWidgetStrip(this, design, { showEnergy() }, { openModule(LauncherModule.UPDATES) }, ::openModule, { syncCenter.show() }, { deliver ->
            try {
                worker.execute {
                    val summary = runCatching { syncCenter.widgetSummary() }
                        .getOrElse { LauncherSyncWidgetText.summary(null, null, false) }
                    handler.post {
                        if (!isDestroyed) { deliver(summary); if (active) restartTelemetry() }
                    }
                }
            } catch (_: java.util.concurrent.RejectedExecutionException) {
                deliver(LauncherSyncWidgetText.summary(null, null, false))
            }
        }) { intent ->
            launchSafely(intent, "Configurações indisponíveis")
        }
        desktopClock = vertical().apply {
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(2), dp(4), dp(2))
            addView(android.widget.TextClock(this@LauncherActivity).apply {
                gravity = Gravity.CENTER
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                maxLines = 1
            }, LinearLayout.LayoutParams(-1, 0, 3f))
            addView(android.widget.TextClock(this@LauncherActivity).apply {
                format12Hour = "EEEE, d 'de' MMMM"; format24Hour = format12Hour
                gravity = Gravity.CENTER; maxLines = 1
                setAutoSizeTextTypeUniformWithConfiguration(8, 16, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            }, LinearLayout.LayoutParams(-1, 0, 1f))
            desktopWeather = label("Clima · abrir para atualizar", 12f, design.muted).apply {
                gravity = Gravity.CENTER; maxLines = 1
                setAutoSizeTextTypeUniformWithConfiguration(8, 13, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                visibility = if (homeExtras.getBoolean("weather", true)) View.VISIBLE else View.GONE
            }
            addView(desktopWeather, LinearLayout.LayoutParams(-1, 0, 1f))
            desktopCharging = label("", 12f, design.text).apply {
                gravity = Gravity.CENTER; maxLines = 1; visibility = View.GONE
                setAutoSizeTextTypeUniformWithConfiguration(8, 13, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            }
            addView(desktopCharging, LinearLayout.LayoutParams(-1, 0, 1f))
            contentDescription = "Relógio; toque para abrir central, mantenha pressionado para mover"
            isFocusable = true
            setOnClickListener { openModule(LauncherModule.CLOCK) }
            setOnLongClickListener { beginClockDrag(); true }
        }
        workspace.addView(widgetStrip.view, LinearLayout.LayoutParams(-1, -2))
        folderRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        folderStrip = android.widget.HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(folderRow, android.widget.FrameLayout.LayoutParams(-2, -2))
        }
        workspace.addView(folderStrip, LinearLayout.LayoutParams(-1, -2))
        pageBar = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        previousPage = button("‹") { stepPage(-1) }.apply { contentDescription = "Página anterior" }
        nextPage = button("›") { stepPage(1) }.apply { contentDescription = "Próxima página" }
        pageIndicator = button("Página 1/1") { if (horizontalDrawer()) showDrawerIndex() else managePages() }
        pageIndicator.apply {
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        installPageGesture(pageIndicator)
        if (appearance.desktop) {
            pageBar.gravity = Gravity.CENTER
            listOf(previousPage, pageIndicator, nextPage).forEach { control ->
                control.background = design.interactive(this, android.graphics.Color.TRANSPARENT, outlined = false)
                control.stateListAnimator = null
                control.elevation = 0f
                control.setTextColor(design.muted)
                control.setPadding(0, 0, 0, 0)
            }
        }
        pageBar.addView(previousPage, LinearLayout.LayoutParams(dp(48), dp(48)))
        pageBar.addView(pageIndicator, if (appearance.desktop) LinearLayout.LayoutParams(-2, -2) else LinearLayout.LayoutParams(0, -2, 1f))
        pageBar.addView(nextPage, LinearLayout.LayoutParams(dp(48), dp(48)))
        // The desktop has a dedicated empty-state overlay, not a dashboard heading.
        val appSurface = LauncherClockSurface(this)
        clockSurface = appSurface
        appSurface.addView(grid, android.widget.FrameLayout.LayoutParams(-1, -1))
        val widgetCells = android.widget.FrameLayout(this).apply { isClickable = false; isFocusable = false }
        appSurface.addView(widgetCells, android.widget.FrameLayout.LayoutParams(-1, -1))
        appSurface.widgets = widgetCells
        desktopEmptyLabel = label("", 14f, design.muted).apply { gravity = Gravity.CENTER }
        desktopEmpty = vertical().apply {
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(8), dp(16), dp(8))
            addView(desktopEmptyLabel, LinearLayout.LayoutParams(-1, -2))
            setOnLongClickListener { showDesktopActions(); true }
            visibility = View.GONE
        }
        appSurface.addView(desktopEmpty, android.widget.FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
        appSurface.addView(desktopClock, android.widget.FrameLayout.LayoutParams(-2, -2))
        appSurface.apps = grid
        appSurface.clock = desktopClock
        appSurface.empty = desktopEmpty
        externalWidget.attachGrid(grid, widgetCells, { gridColumns },
            { favorites.slots().mapIndexedNotNull { i, item -> if (item != null) i else null }.toSet() },
            { appearance.desktop }, { renderDesktopEmpty() })
        appSurface.setOnDragListener { _, event -> handleClockDrop(event) }
        appSurface.setOnLongClickListener {
            if (appearance.desktop && !drawer && !organizing && clockDrag == null) { showDesktopActions(); true } else false
        }
        workspace.addView(appSurface, LinearLayout.LayoutParams(-1, 0, 1f))
        workspace.addView(pageBar, LinearLayout.LayoutParams(-1, -2))
        dockPanel = vertical().apply {
            background = if (appearance.dockBackground) design.shape(this@LauncherActivity, radius = 24, outlined = !appearance.desktop) else null
            setPadding(dp(2), dp(if (compact) 2 else 4), dp(2), dp(if (compact) 2 else 4))
        }
        dockRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        dockRow.setOnDragListener { _, event -> handleOrganizationDrop(event, Area.DOCK) }
        dockPanel.addView(dockRow, LinearLayout.LayoutParams(-1, -2))
        workspace.addView(dockPanel, LinearLayout.LayoutParams(-1, -2))
        gestureHandle = label("", 13f, design.muted, true).apply {
            background = design.interactive(this@LauncherActivity, android.graphics.Color.TRANSPARENT, radius = 16, outlined = false)
            gravity = Gravity.CENTER
            minHeight = dp(48)
            isFocusable = true
            setOnClickListener { showDrawer(!drawer) }
            installDrawerGesture(this)
        }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        if (appearance.desktop) gestureHandle.textSize = 24f
        bottom.addView(gestureHandle, LinearLayout.LayoutParams(0, dp(48), 1f))
        workspace.addView(bottom, LinearLayout.LayoutParams(-1, -2))
        grid.setOnLongClickListener {
            if (iconGesture.ownsStream || pendingAppPress != null) true
            else if (!drawer && !organizing) { if (appearance.desktop) showDesktopActions() else showLauncherSettings(); true } else false
        }
        // Clock also acts as a gesture surface, without stealing grid scrolling.
        clock.setOnClickListener { openModule(LauncherModule.CLOCK) }
        installDrawerGesture(clock)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (drawer && searchExpanded) {
                    drawerPage = 0
                    if (gridPressPoint != null || pendingAppPress != null || appActionsPopup != null || localDrag != null) {
                        drawerGeometryDirty = true
                        grid.requestLayout()
                    } else { filterDrawer(); renderPages(); grid.setSelection(0) }
                }
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        renderMode()
        refreshRole()
    }

    private fun loadApps(force: Boolean = false) {
        if (!active) return
        if (!force && LauncherRefreshPolicy.catalogFresh(loaded, appsDirty, packagesRegistered, lastAppsLoad, SystemClock.elapsedRealtime())) return
        if (!force && appLoad != null) return
        appLoad?.cancel(true)
        val ticket = ++generation
        AppDiagnostics.launcherStage("loadApps")
        val seedDock = dock.needsSeed()
        appLoad = worker.submit {
            val result = runCatching {
                val catalog = LauncherApps.load(applicationContext)
                catalog to if (seedDock) LauncherApps.defaultDock(applicationContext, catalog) else emptyList()
            }
            fun publish() {
                if (!active || ticket != generation || isDestroyed) return
                // Keep the anchor attached while the edit menu is visible.
                if (appActionsPopup != null) { catalogAfterPopup = { publish() }; return }
                // Avoid rebinding the grid during recognition of tap/hold or drag.
                if (gridPressPoint != null || pendingAppPress != null || localDrag != null) {
                    handler.postDelayed({ publish() }, 120L)
                    return
                }
                appLoad = null
                result.onSuccess { (catalog, defaults) ->
                    val changed = appsDirty || apps != catalog || !packagesRegistered
                    apps = catalog
                    if (changed) refreshAppNames()
                    dock.seedIfUnconfigured(defaults)
                    loaded = true
                    if (drawerRestorePending && drawer && !searchExpanded) drawerGeometryDirty = true
                    appsDirty = false
                    lastAppsLoad = SystemClock.elapsedRealtime()
                    if (changed) {
                        val draggingFromDrawer = localDrag?.area == Area.DRAWER
                        cancelOrganizationDrag(); icons.clear()
                        if (draggingFromDrawer) setOrganizing(false) else filterApps()
                    }
                    scheduleDrawerWarm()
                }.onFailure {
                    AppDiagnostics.launcherFailure("loadApps", it)
                    appsDirty = true
                    if (!loaded) {
                        empty.visibility = View.VISIBLE
                        empty.text = "Não foi possível atualizar a lista de aplicativos."
                        desktopEmptyLabel.text = empty.text
                        if (appearance.desktop && !drawer && !organizing) empty.visibility = View.GONE
                    }
                }
            }
            handler.post { publish() }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= LauncherMemoryPolicy.RUNNING_LOW) {
            AppDiagnostics.launcherStage("trimMemory:$level")
            warmPressured = true
            if (::icons.isInitialized) {
                scheduleDrawerWarm()
                icons.trim(level)
            }
            if (::externalWidget.isInitialized) externalWidget.trimPreviews(level)
            if (!active && level >= LauncherMemoryPolicy.BACKGROUND) drawerResultCache.clear()
            // Displayed bitmaps stay valid; in-flight loads respect the reduced budget.
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        AppDiagnostics.launcherStage("launcherLowMemory")
        warmPressured = true
        if (::icons.isInitialized) {
            scheduleDrawerWarm()
            icons.trim(LauncherMemoryPolicy.RUNNING_CRITICAL)
        }
        if (::externalWidget.isInitialized) externalWidget.trimPreviews(LauncherMemoryPolicy.RUNNING_CRITICAL)
    }

    private fun showDrawer(open: Boolean) {
        clearAppPress()
        AppDiagnostics.launcherStage(if (open) "openDrawer" else "closeDrawer")
        if (open) { finishClockEdit(false); cancelClockDrag() }
        if (open && localDrag?.directPage != null) cancelOrganizationDrag()
        if (open && organizing) setOrganizing(false)
        val changed = drawer != open
        if (changed) {
            if (!open) saveDrawerPosition()
            drawerPage = 0
            drawerRestorePending = open
        }
        drawer = open
        if (!open) setDrawerSearch(false)
        renderMode()
        if (changed) animateDrawerContent()
        if (changed) scheduleDrawerWarm()
    }

    /** Search stays collapsed until explicitly opened; closing it restores the complete catalog. */
    private fun setDrawerSearch(open: Boolean) {
        if (open && drawer && !searchExpanded) saveDrawerPosition()
        searchExpanded = open && drawer
        if (!searchExpanded) homeRecentSearch = false
        scheduleDrawerWarm()
        if (drawer) {
            drawerGeometryDirty = true
            drawerRestorePending = !searchExpanded
        }
        searchRow.visibility = if (searchExpanded) View.VISIBLE else View.GONE
        drawerSearchButton.contentDescription = if (searchExpanded) "Fechar pesquisa" else "Buscar aplicativos"
        drawerSearchButton.isSelected = searchExpanded
        if (searchExpanded) {
            search.requestFocus()
            search.post {
                if (drawer && searchExpanded && search.hasFocus() && search.isShown) {
                    getSystemService(InputMethodManager::class.java)?.showSoftInput(search, InputMethodManager.SHOW_IMPLICIT)
                }
            }
        } else {
            getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(search.windowToken, 0)
            search.clearFocus()
            if (search.text.isNotEmpty()) search.text.clear()
            root.requestFocus()
        }
        if (drawer) {
            drawerPage = 0
            grid.isFastScrollEnabled = !horizontalDrawer()
            grid.isVerticalScrollBarEnabled = !horizontalDrawer()
            updateGridColumns(refresh = false)
            filterDrawer()
            renderPages()
            grid.setSelection(0)
        }
    }

    private fun renderMode() {
        renderWallpaper()
        ViewCompat.requestApplyInsets(root)
        resetDrawerMotion()
        if (drawer) drawerGeometryDirty = true
        heading.visibility = if (appearance.desktop || drawer) View.GONE else View.VISIBLE
        sectionRow.visibility = if (appearance.desktop && !drawer && !organizing) View.GONE else View.VISIBLE
        homePanel.visibility = if (drawer) View.GONE else View.VISIBLE
        searchRow.visibility = if (drawer && searchExpanded) View.VISIBLE else View.GONE
        drawerBack.visibility = if (drawer) View.VISIBLE else View.GONE
        drawerSearchButton.visibility = if (drawer) View.VISIBLE else View.GONE
        drawerSearchButton.contentDescription = if (searchExpanded) "Fechar pesquisa" else "Buscar aplicativos"
        drawerSearchButton.isSelected = searchExpanded
        drawerIndex.visibility = if (drawer) View.VISIBLE else View.GONE
        drawerSettingsButton.visibility = if (drawer) View.VISIBLE else View.GONE
        modeButton.text = if (drawer) "← Início" else "Aplicativos"
        sectionTitle.maxLines = if (drawer) 1 else Int.MAX_VALUE
        sectionTitle.ellipsize = if (drawer) android.text.TextUtils.TruncateAt.END else null
        sectionTitle.text = if (drawer) "Todos os aplicativos" else if (organizing) "Segure e arraste" else "Favoritos"
        organizeButton.visibility = if (drawer) View.GONE else View.VISIBLE
        organizeButton.text = if (organizing) "Concluir" else "Organizar"
        dockPanel.visibility = if (drawer || !appearance.showDock) View.GONE else View.VISIBLE
        // Only HOME without a dock needs the bottom access handle.
        gestureHandle.visibility = if (!drawer && !appearance.showDock) View.VISIBLE else View.GONE
        (gestureHandle.parent as View).visibility = gestureHandle.visibility
        grid.setStackFromBottom(appearance.desktop && !drawer)
        grid.verticalSpacing = gridGap(true)
        grid.horizontalSpacing = gridGap(false)
        updateGridColumns(refresh = false)
        renderDesktopClock()
        grid.isFastScrollEnabled = drawer && !horizontalDrawer()
        grid.isVerticalScrollBarEnabled = drawer && !horizontalDrawer()
        gestureHandle.text = if (appearance.desktop) "▦" else "⌃  Todos os aplicativos"
        gestureHandle.contentDescription = "Abrir aplicativos; deslize para cima"
        updateBackCallback(true)
        widgetStrip.render(widgetConfig, drawer)
        externalWidget.setDrawer(drawer)
        filterApps()
        selectGridStart()
        lastBatteryRefresh = null
        restartTelemetry()
    }

    private fun tileWidth(): Int {
        val requested = if (drawer) appearance.drawerColumns else appearance.homeColumns
        return dp(maxOf(if (requested == 0) 76 else 48, tileIconSize() + 12))
    }

    private fun selectGridStart() {
        grid.setSelection(if (appearance.desktop && !drawer) (adapter.count - 1).coerceAtLeast(0) else 0)
    }

    private fun updateGridColumns(refresh: Boolean = true) {
        val requested = if (drawer) appearance.drawerColumns else appearance.homeColumns
        val width = grid.width - grid.paddingLeft - grid.paddingRight
        val height = grid.height - grid.paddingTop - grid.paddingBottom
        val count = if (listDrawer()) 1 else LauncherGridPolicy.columns(requested, width, tileWidth(), gridGap(false))
        val rows = if (drawer) appearance.drawerRows else appearance.homeRows
        // Use Android's actual sp conversion (including nonlinear font scaling on newer Android).
        val labelHeight = labelMeasure.apply { textSize = tileLabelSize().toFloat() }.lineHeight * 2 + dp(6)
        val minHeight = if (listDrawer()) maxOf(dp(maxOf(48, tileIconSize() + 12)), labelHeight + dp(12)) else
            dp(tileIconSize() + 16) + (if (drawer || appearance.showLabels) labelHeight else 0)
        val gap = gridGap(true)
        val plan = if (drawer && !listDrawer()) {
            val line = labelMeasure.apply { includeFontPadding = false }.lineHeight
            if (searchExpanded) LauncherGridPolicy.searchRows(dp(tileIconSize()), line, dp(2), dp(48))
            else LauncherGridPolicy.drawerRows(rows, height, gap, dp(tileIconSize()), dp(32), line, dp(2), dp(48))
        } else null
        // Restore the measurement mode for HOME and list; the grid uses no font padding.
        labelMeasure.includeFontPadding = true
        val rowHeight = plan?.height ?: if (!drawer && appearance.desktop) {
            val compactMinimum = maxOf(dp(48), dp(tileIconSize()) + 2 * dp(3) +
                if (appearance.showLabels) labelMeasure.lineHeight * 2 + dp(2) else 0)
            LauncherGridPolicy.homeRowHeight(appearance.homeDistribution, rows, height, gap,
                LauncherFavorites.MAX_FAVORITES, count, compactMinimum, minHeight)
        } else if (rows > 0 && height > 0 && !listDrawer()) maxOf(minHeight, (height - gap * (rows - 1)) / rows) else minHeight
        val size = if (plan != null) count * plan.rows else LauncherGridPolicy.pageSize(count, height, rowHeight, gap)
        val columnsChanged = gridColumns != count
        val changed = columnsChanged || gridRowHeight != rowHeight || drawerPageSize != size || drawerRowLayout != plan
        drawerRowLayout = plan
        gridColumns = count
        gridRowHeight = rowHeight
        gridRowLayoutHeight = grid.height
        drawerPageSize = size
        if (grid.numColumns != count) grid.numColumns = count
        if (changed && refresh) {
            resetDrawerMotion()
            if (drawer) { filterDrawer(); renderPages(); if (horizontalDrawer()) grid.setSelection(0) } else {
                adapter.notifyDataSetChanged()
                if (columnsChanged) externalWidget.refreshGrid()
                selectGridStart()
            }
        }
    }

    private fun updateBackCallback(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= 33) {
            if (enabled && backCallback == null) {
                backCallback = LauncherBackApi33.register(this) { handleBack() }
            } else if (!enabled) {
                backCallback?.invoke()
                backCallback = null
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        handleBack()
    }

    private fun handleBack() {
        when {
            externalWidget.cancelGridEdit() -> Unit
            clockEdit != null -> finishClockEdit(false)
            clockDrag != null -> cancelClockDrag()
            localDrag?.directPage != null -> cancelOrganizationDrag()
            drawer && searchExpanded -> setDrawerSearch(false)
            drawer -> showDrawer(false)
            organizing -> setOrganizing(false)
            else -> {
                val status = homeStatus()
                // Fail closed: a transient resolution failure must not finish HOME.
                if (LauncherHomePolicy.mayFinishPreview(homeIntentSeen, status.roleHeld,
                        status.isDefault, status.resolved != null && status.resolved.packageName != packageName &&
                        status.resolved.packageName != "android")) {
                    AppDiagnostics.launcherStage("finishPreview")
                    finish()
                }
            }
        }
    }

    private fun filterDrawer() {
        clearAppPress()
        val query = if (searchExpanded) search.text.toString().trim() else ""
        val complete = drawerResultCache.get(drawerEntries, query) { LauncherDrawerPolicy.filter(drawerEntries, query) }
        val hidden = hiddenApps()
        val recent = homeRecentSearch && searchExpanded && query.isBlank()
        val recentApps = if (recent) recentInstalled.filterNot { it.component.flattenToString() in hidden } else emptyList()
        val filtered = if (recent && recentApps.isNotEmpty()) recentApps else complete.filterNot { it.component.flattenToString() in hidden }
        adapter.drawerResults = filtered
        drawerPage = drawerPage.coerceIn(0, LauncherGridPolicy.pageCount(filtered.size, drawerPageSize) - 1)
        adapter.items = if (horizontalDrawer()) LauncherDrawerPolicy.page(filtered, drawerPage, drawerPageSize) else filtered
        adapter.notifyDataSetChanged()
        clearSearch.isEnabled = true // Closing an empty search must also be possible.
        drawerIndex.isEnabled = adapter.items.isNotEmpty()
        sectionTitle.text = if (!loaded) "Aplicativos" else if (recent && recentApps.isNotEmpty()) "Últimos instalados" else "${filtered.size} ${if (filtered.size == 1) "item" else "itens"}"
        empty.visibility = if (adapter.items.isEmpty()) View.VISIBLE else View.GONE
        empty.text = when {
            !loaded -> "Carregando aplicativos…"
            query.isBlank() -> "Nenhum aplicativo disponível"
            else -> "Nenhum resultado"
        }
    }

    private fun showDrawerIndex() {
        val ui = LauncherSettingsUi(this, design)
        if (!drawer) return
        val keys = LauncherDrawerPolicy.sections(adapter.drawerResults.map { it.label }).keys.toList()
        if (keys.isEmpty()) return
        ui.choices("Ir para a letra", keys, symbol = { keys[it] }) { which ->
                if (drawer) {
                    val position = LauncherDrawerPolicy.sections(adapter.drawerResults.map { it.label })[keys[which]]
                    if (position != null) {
                        getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(search.windowToken, 0)
                        search.clearFocus()
                        root.requestFocus()
                        if (horizontalDrawer()) { drawerPage = position / drawerPageSize; filterDrawer(); renderPages(); grid.setSelection(0) } else grid.setSelection(position)
                    }
                }
            }
    }

    private fun filterApps() {
        clearAppPress()
        clearGridPressedState()
        if (!drawer) workspaceRefreshPending = false
        if (drawer) filterDrawer() else {
            adapter.items = favorites.components().mapNotNull { key -> appsByComponent[key] }
            adapter.cellComponents = if (appearance.desktop) favorites.slots() else emptyList()
            adapter.cells = adapter.cellComponents.map { key -> key?.let { appsByComponent[it] } }
            adapter.notifyDataSetChanged()
        }
        renderPages()
        renderDesktopClock()
        renderDock()
        renderFolders()
        empty.visibility = if (adapter.items.isEmpty() && (!appearance.desktop || drawer || organizing)) View.VISIBLE else View.GONE
        externalWidget.refreshGrid()
        renderDesktopEmpty()
        if (!drawer && appearance.desktop) selectGridStart()
        if (!drawer) empty.text = if (!loaded) "Carregando aplicativos…"
            else "Página ${favorites.page() + 1} vazia. Abra Aplicativos, segure um ícone e solte para opções ou arraste para fixá-lo."
    }

    private fun renderDesktopClock() {
        val config = clockEdit ?: names.clockConfig()
        val style = names.clockStyle()
        clockSurface.configure(config, style.date != "hidden")
        val time = desktopClock.getChildAt(0) as android.widget.TextClock
        val dateView = desktopClock.getChildAt(1) as android.widget.TextClock
        if (appliedClockStyle != style) {
            time.typeface = clockTypeface(style.font)
            time.format12Hour = LauncherClockStylePolicy.timePattern(style, false)
            time.format24Hour = LauncherClockStylePolicy.timePattern(style, true)
            val pattern = LauncherClockStylePolicy.datePattern(style)
            dateView.format12Hour = pattern; dateView.format24Hour = pattern
            dateView.visibility = if (style.date == "hidden") View.GONE else View.VISIBLE
            appliedClockStyle = style
        }
        for (view in listOf(time, dateView)) {
            wallpaperLabel(view, design.text)
            if (style.color != "auto") {
                val color = LauncherClockStylePolicy.color(style, design.text)
                view.setTextColor(color); view.setShadowLayer(dp(2).toFloat(), 0f, dp(1).toFloat(), LauncherClockStylePolicy.shadow(color))
            }
        }
        val frame = LauncherClockStylePolicy.frame(style.model, time.currentTextColor)
        if (clockEdit == null && appliedClockFrame != frame) {
            desktopClock.background = if (frame.fill == 0 && frame.strokeDp == 0) null else android.graphics.drawable.GradientDrawable().apply {
                setColor(frame.fill); cornerRadius = dp(frame.radiusDp).toFloat()
                if (frame.strokeDp > 0) setStroke(dp(frame.strokeDp), frame.stroke)
            }
            desktopClock.setPadding(dp(4), dp(2), dp(4), dp(2))
            appliedClockFrame = frame
        }
        if (appliedClockSize != config.size) {
            time.setAutoSizeTextTypeUniformWithConfiguration(12, config.size, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
            appliedClockSize = config.size
        }
        val wasVisible = desktopClock.visibility == View.VISIBLE
        desktopClock.visibility = if (appearance.desktop && !drawer && favorites.page() == 0 && names.clockVisible()) View.VISIBLE else View.GONE
        if (desktopClock.visibility != View.VISIBLE) { finishClockEdit(false); cancelClockDrag() }
        wallpaperLabel(desktopWeather, design.text)
        wallpaperLabel(desktopCharging, design.text)
        if (!desktopChargingVisible()) desktopCharging.visibility = View.GONE
        if (wasVisible != (desktopClock.visibility == View.VISIBLE)) {
            lastBatteryRefresh = null; restartTelemetry()
        }
        scheduleHomeWeather()
    }

    private fun beginClockEdit() {
        externalWidget.cancelGridEdit()
        if (!active || drawer || organizing || localDrag != null || clockDrag != null || clockEdit != null) return
        if (!appearance.desktop || !names.clockVisible() || favorites.page() != 0 ||
            getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled == true) {
            showClockEditor(); return
        }
        val ui = LauncherSettingsUi(this, design)
        val initial = names.clockConfig()
        clockEdit = initial
        // Keep all pointers in the same target, even when the second finger lands outside the clock.
        val parents = mutableListOf<Pair<android.view.ViewGroup, Boolean>>()
        var ancestor: android.view.ViewParent? = clockSurface
        while (ancestor is android.view.ViewGroup) {
            parents.add(ancestor to ancestor.isMotionEventSplittingEnabled)
            ancestor.setMotionEventSplittingEnabled(false)
            ancestor = ancestor.parent
        }
        clockEditSplitParents = parents
        gestureStart = null; gestureConsumed = false
        clockEditBackground = desktopClock.background
        desktopClock.background = android.graphics.drawable.GradientDrawable().apply {
            setColor(android.graphics.Color.TRANSPARENT); cornerRadius = dp(8).toFloat(); setStroke(dp(2), design.primary)
        }
        val info = ui.label("Editar relógio · ${initial.size} sp", 13f)
        val bar = ui.column().apply {
            background = design.shape(ui.context, design.surface, 12)
            isClickable = true
            setPadding(dp(8), dp(4), dp(8), dp(4))
            addView(info)
            addView(LinearLayout(ui.context).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(ui.button("Cancelar") { finishClockEdit(false) }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(ui.button("Salvar", style = LauncherSettingsUi.ActionStyle.PRIMARY) { finishClockEdit(true) }, LinearLayout.LayoutParams(0, -2, 1f))
            }, LinearLayout.LayoutParams(-1, -2))
        }
        clockSurface.setEditor(bar) { next ->
            clockEdit = next
            info.text = "Editar relógio · ${next.size} sp · ${next.x / 10}% × ${next.y / 10}%"
            renderDesktopClock()
        }
        Toast.makeText(this, "Arraste com um dedo ou use dois dedos para mudar o tamanho.", Toast.LENGTH_LONG).show()
        renderDesktopClock()
    }

    private fun finishClockEdit(save: Boolean) {
        val draft = clockEdit ?: return
        clockEdit = null; clockEditTouch = false
        gestureStart = null; gestureConsumed = false
        clockSurface.setEditor(null, null)
        clockEditSplitParents.forEach { (view, split) -> view.setMotionEventSplittingEnabled(split) }
        clockEditSplitParents = emptyList()
        desktopClock.background = clockEditBackground; clockEditBackground = null; appliedClockFrame = null
        if (save) names.setClockConfig(LauncherClockPolicy.normalize(draft.x, draft.y, draft.size))
        renderDesktopClock()
    }

    private fun beginClockDrag() {
        externalWidget.cancelGridEdit()
        if (!active || drawer || organizing || localDrag != null || clockDrag != null || clockEdit != null || favorites.page() != 0) return
        if (getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled == true) {
            showClockActions(); return
        }
        val token = Any()
        clockDrag = token
        gestureStart = null
        val started = runCatching { desktopClock.startDragAndDrop(ClipData.newPlainText("Relógio", ""),
            View.DragShadowBuilder(desktopClock), token, 0) }
            .onFailure { AppDiagnostics.launcherFailure("clockDrag", it) }.getOrDefault(false)
        if (!started) { clockDrag = null; showClockActions() }
    }

    private fun cancelClockDrag() {
        if (clockDrag == null) return
        clockDrag = null
        if (::desktopClock.isInitialized) runCatching { desktopClock.cancelDragAndDrop() }
    }

    private fun handleClockDrop(event: DragEvent): Boolean {
        val token = clockDrag ?: return false
        if (event.localState !== token) return false
        when (event.action) {
            DragEvent.ACTION_DRAG_STARTED -> return !drawer && favorites.page() == 0
            DragEvent.ACTION_DROP -> {
                if (!active || drawer || organizing || favorites.page() != 0 ||
                    event.x < 0 || event.y < 0 || event.x >= clockSurface.width || event.y >= clockSurface.height) return false
                names.setClockConfig(clockSurface.drop(event.x, event.y))
                renderDesktopClock()
                return true
            }
            DragEvent.ACTION_DRAG_ENDED -> clockDrag = null
        }
        return true
    }

    private fun showClockActions() {
        if (clockDrag != null || clockEdit != null || localDrag != null) return
        val visible = names.clockVisible()
        val ui = LauncherSettingsUi(this, design)
        val content = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        val config = names.clockConfig()
        val toggle = ui.switch(content, "Mostrar relógio", visible)
        ui.append(content, ui.label("${config.size} sp · posição ${config.x / 10}% × ${config.y / 10}%", 13f, true))
        val dialog = AlertDialog.Builder(ui.context).setTitle("Relógio da área de trabalho")
            .setView(android.widget.ScrollView(ui.context).apply { addView(content) }).setNegativeButton("Fechar", null).create()
        toggle.setOnCheckedChangeListener { _, checked ->
            names.setClockVisible(checked)
            if (checked && !drawer) selectPage(0)
            renderDesktopClock()
        }
        if (appearance.desktop && visible && !drawer && !organizing) ui.append(content,
            ui.navigationRow("↔", "Editar diretamente na HOME", "Arrastar e redimensionar com dois dedos") {
                dialog.dismiss(); selectPage(0); beginClockEdit()
            })
        ui.append(content, ui.navigationRow("↔", "Posição e tamanho") { dialog.dismiss(); showClockEditor() })
        ui.append(content, ui.navigationRow("◉", "Aparência do relógio", "Modelo, fonte, cor, horário e data") { dialog.dismiss(); showClockStyleEditor() })
        ui.append(content, ui.navigationRow("↻", "Restaurar posição e tamanho") {
            val confirm = AlertDialog.Builder(ui.context).setTitle("Restaurar relógio?")
                .setMessage("Somente posição e tamanho serão restaurados.")
                .setPositiveButton("Restaurar") { _, _ ->
                    names.setClockConfig(LauncherClockConfig()); renderDesktopClock(); dialog.dismiss()
                }.setNegativeButton("Cancelar", null).create()
            confirm.show(); ui.style(confirm)
        })
        ui.append(content, ui.helpRow("Como mover o relógio") {
            ui.help("Relógio", "Ajuste a posição na prévia, arraste com um dedo ou use dois dedos para redimensionar. Na HOME, escolha Editar diretamente na HOME para mover ou redimensionar e confirme em Salvar. O toque prolongado continua permitindo mover. A grade permanece fora da área do relógio.")
        })
        dialog.show(); ui.style(dialog)
    }

    private fun showClockStyleEditor() {
        val ui = LauncherSettingsUi(this, design)
        val content = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        val original = names.clockStyle()
        val preview = LauncherClockPreview(ui.context, design, clockSurface.width, clockSurface.height, names.clockConfig(), original, editable = false) { }
        content.addView(preview, LinearLayout.LayoutParams(-1, ui.dp(200)))
        val model = ui.selector(content, "Modelo", LauncherClockStylePolicy.modelLabels, LauncherClockStylePolicy.models.indexOf(original.model))
        val font = ui.selector(content, "Fonte", listOf("Fina", "Normal", "Negrito", "Serifada", "Monoespaçada", "Condensada", "Média", "Casual"), LauncherClockStylePolicy.fonts.indexOf(original.font))
        val color = ui.selector(content, "Cor", listOf("Automática", "Branca", "Preta", "Dourada", "Ciano", "Verde"), LauncherClockStylePolicy.colors.indexOf(original.color))
        val format = ui.selector(content, "Horário", listOf("Sistema", "24 horas", "12 horas"), LauncherClockStylePolicy.formats.indexOf(original.format))
        val seconds = ui.switch(content, "Mostrar segundos", original.seconds)
        val date = ui.selector(content, "Data", listOf("Completa", "Abreviada", "Numérica", "Oculta"), LauncherClockStylePolicy.dates.indexOf(original.date))
        fun draft() = LauncherClockStyle(LauncherClockStylePolicy.fonts[font.selectedItemPosition.coerceAtLeast(0)],
            LauncherClockStylePolicy.colors[color.selectedItemPosition.coerceAtLeast(0)],
            LauncherClockStylePolicy.formats[format.selectedItemPosition.coerceAtLeast(0)], seconds.isChecked,
            LauncherClockStylePolicy.dates[date.selectedItemPosition.coerceAtLeast(0)], LauncherClockStylePolicy.models[model.selectedItemPosition.coerceAtLeast(0)])
        val listener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) { preview.configureStyle(draft()) }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
        }
        listOf(model, font, color, format, date).forEach { it.onItemSelectedListener = listener }
        seconds.setOnCheckedChangeListener { _, _ -> preview.configureStyle(draft()) }
        ui.append(content, ui.button("Restaurar aparência") {
            model.setSelection(0); font.setSelection(0); color.setSelection(0); format.setSelection(0); seconds.isChecked = false; date.setSelection(0)
            preview.configureStyle(LauncherClockStyle())
        })
        ui.append(content, ui.label("A prévia usa o fundo do tema. As cores personalizadas têm sombra de contraste. Os segundos aumentam a frequência de atualização do relógio.", 12f, true))
        val dialog = AlertDialog.Builder(ui.context).setTitle("Aparência do relógio")
            .setView(android.widget.ScrollView(ui.context).apply { addView(content) })
            .setPositiveButton("Salvar") { _, _ -> names.setClockStyle(draft()); renderDesktopClock() }
            .setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

    private fun showClockEditor() {
        val config = names.clockConfig()
        val ui = LauncherSettingsUi(this, design)
        val content = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        var draft = config
        var onPreviewChanged: (LauncherClockConfig) -> Unit = {}
        val preview = LauncherClockPreview(ui.context, design, clockSurface.width, clockSurface.height, config, names.clockStyle()) { next ->
            draft = next
            // Sliders are synced below after they have been created.
            onPreviewChanged(next)
        }
        content.addView(preview, LinearLayout.LayoutParams(-1, ui.dp(240)))
        content.addView(ui.label("Arraste o relógio ou use dois dedos para mudar o tamanho. A prévia não altera a HOME até salvar.", 12f, true))
        fun slider(title: String, min: Int, max: Int, value: Int, change: (Int) -> LauncherClockConfig): android.widget.SeekBar {
            val label = ui.label("$title: $value", 14f)
            content.addView(label)
            return android.widget.SeekBar(ui.context).apply {
                this.max = max - min; progress = value - min
                contentDescription = title
                progressTintList = android.content.res.ColorStateList.valueOf(design.primary)
                thumbTintList = android.content.res.ColorStateList.valueOf(design.primary)
                minimumHeight = ui.dp(48)
                setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(bar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                        label.text = "$title: ${progress + min}"
                        if (fromUser) { draft = change(progress + min); preview.configure(draft) }
                    }
                    override fun onStartTrackingTouch(bar: android.widget.SeekBar?) = Unit
                    override fun onStopTrackingTouch(bar: android.widget.SeekBar?) = Unit
                })
                content.addView(this)
            }
        }
        val x = slider("Horizontal (%)", 0, 100, config.x / 10) { draft.copy(x = it * 10) }
        val y = slider("Vertical (%)", 0, 100, config.y / 10) { draft.copy(y = it * 10) }
        val size = slider("Tamanho (sp)", LauncherClockPolicy.MIN_SIZE, LauncherClockPolicy.MAX_SIZE, config.size) { draft.copy(size = it) }
        onPreviewChanged = { next ->
            x.progress = next.x / 10; y.progress = next.y / 10
            size.progress = next.size - LauncherClockPolicy.MIN_SIZE
        }
        val dialog = AlertDialog.Builder(ui.context).setTitle("Ajustar relógio").setView(android.widget.ScrollView(ui.context).apply { addView(content) })
            .setMessage("A grade ocupa o maior espaço disponível acima ou abaixo do relógio, sem sobrepor os atalhos.")
            .setPositiveButton("Salvar") { _, _ ->
                names.setClockConfig(LauncherClockPolicy.normalize(draft.x, draft.y, draft.size))
                names.setClockVisible(true)
                if (!drawer) selectPage(0)
                renderDesktopClock()
            }.setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

    private fun renderDesktopEmpty() {
        val show = appearance.desktop && !drawer && !organizing && adapter.items.isEmpty() && !externalWidget.hasVisibleWidgets()
        desktopEmpty.visibility = if (show) View.VISIBLE else View.GONE
        desktopEmptyLabel.text = if (loaded) "Área de trabalho vazia" else "Carregando aplicativos…"
        desktopEmptyLabel.text = if (loaded) "Deslize para cima para abrir aplicativos" else "Carregando aplicativos…"
    }

    private fun chooseCellApp(position: Int) {
        if (!organizing || drawer || localDrag != null || !loaded) return
        val page = favorites.page()
        val slots = favorites.slots()
        if (position !in slots.indices || slots[position] != null) return
        val candidates = appsByComponent.values.filter { it.component !in slots }
        if (candidates.isEmpty()) return
        LauncherAppNamesDialog.show(this, design, candidates.map { it.copy(label = names.label(it)) }, "Adicionar nesta posição") { app ->
            if (page == favorites.page() && organizing && !drawer && app.component in appsByComponent &&
                favorites.slots().getOrNull(position) == null && app.component !in favorites.components()) {
                if (favorites.placeAt(app.component, position)) filterApps()
            }
        }
    }

    private fun showDesktopActions() {
        val ui = LauncherSettingsUi(this, design)
        if (drawer || organizing || localDrag != null) return
        ui.choices("Área de trabalho", listOf("Adicionar aplicativos", "Organizar", "Widgets externos", "Criar pasta", "Páginas", "Configurações", "Papel de parede", "Relógio"),
            negative = "Fechar", symbol = { listOf("+", "▦", "▣", "▱", "▤", "⚙", "▧", "◷")[it] }) { index ->
                when (index) {
                    0 -> showAddApps()
                    1 -> setOrganizing(true)
                    2 -> externalWidget.manage()
                    3 -> folderNameDialog()
                    4 -> managePages()
                    5 -> showLauncherSettings()
                    6 -> openWallpaperPicker()
                    7 -> showClockActions()
                }
            }
    }

    /** Explicit multi-selection: no automatic pins and no writes until confirmation. */
    private fun showAddApps() {
        if (drawer || localDrag != null || !loaded) return
        val page = favorites.page()
        val existing = favorites.components()
        val candidates = appsByComponent.values.filter { it.component !in existing }
        val capacity = LauncherWorkspacePolicy.remaining(existing.size, LauncherFavorites.MAX_FAVORITES)
        if (capacity == 0 || candidates.isEmpty()) {
            Toast.makeText(this, "Página cheia ou nenhum aplicativo disponível para adicionar.", Toast.LENGTH_SHORT).show()
            return
        }
        LauncherAppNamesDialog.showMultiple(this, design, candidates.map { it.copy(label = names.label(it)) },
            "Adicionar à página ${page + 1} ($capacity vagas)", capacity) { selected ->
            if (page == favorites.page() && !drawer) {
                val additions = LauncherWorkspacePolicy.additions(favorites.components(), selected, appsByComponent.keys, LauncherFavorites.MAX_FAVORITES)
                additions.forEach { favorites.place(it, null) }
                filterApps()
            }
        }
    }

    private fun renderPages() {
        externalWidget.setPage(favorites.page(), favorites.pageCount())
        if (drawer) {
            pageBar.visibility = View.GONE
            return
        }
        val policy = LauncherPageIndicatorPolicy
        val parent = pageBar.parent as? LinearLayout
        if (parent != null) {
            val above = policy.aboveGrid(appearance.pageIndicatorPosition, drawer)
            val barIndex = parent.indexOfChild(pageBar)
            val gridIndex = parent.indexOfChild(clockSurface)
            if (gridIndex >= 0 && barIndex >= 0 && (barIndex < gridIndex) != above) {
                val params = pageBar.layoutParams
                parent.removeView(pageBar)
                val destination = parent.indexOfChild(clockSurface) + (if (above) 0 else 1)
                parent.addView(pageBar, destination, params)
            }
        }
        pageBar.gravity = Gravity.CENTER_VERTICAL or (if (drawer) {
            if (appearance.desktop) Gravity.CENTER_HORIZONTAL else Gravity.START
        } else when (appearance.pageIndicatorAlignment) {
            "start" -> Gravity.START
            "end" -> Gravity.END
            else -> Gravity.CENTER_HORIZONTAL
        })
        // A weighted panel indicator would fill the row and defeat custom alignment.
        val centerParams = pageIndicator.layoutParams as LinearLayout.LayoutParams
        val weighted = !appearance.desktop && (drawer || appearance.pageIndicatorAlignment == "center")
        val width = if (weighted) 0 else -2
        val weight = if (weighted) 1f else 0f
        val height = if (drawer) dp(48) else -2
        if (centerParams.width != width || centerParams.weight != weight || centerParams.height != height) {
            centerParams.width = width; centerParams.weight = weight; centerParams.height = height
            pageIndicator.layoutParams = centerParams
        }
        val size = if (drawer) 14f else appearance.pageIndicatorSize.toFloat()
        if (pageIndicator.textSize != android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, size, resources.displayMetrics)) {
            pageIndicator.textSize = size
        }
        val count = favorites.pageCount()
        val current = favorites.page()
        pageBar.visibility = if (!drawer && policy.visible(appearance.pageIndicatorVisibility, appearance.desktop, count, organizing)) View.VISIBLE else View.GONE
        val loop = favorites.loopPages() && count > 1
        previousPage.isEnabled = (current > 0 || loop) && localDrag == null
        nextPage.isEnabled = (current < count - 1 || loop) && localDrag == null
        pageIndicator.text = policy.text(appearance.pageIndicatorStyle, appearance.desktop, current, count)
        pageIndicator.contentDescription = "Página ${current + 1} de $count; gerenciar páginas; deslize lateralmente"
    }

    private fun selectPage(index: Int) {
        clearAppPress()
        if (clockEdit != null) finishClockEdit(false)
        if (clockDrag != null) return
        if (drawer || localDrag != null || !favorites.selectPage(index)) return
        filterApps()
        selectGridStart()
    }

    private fun stepPage(delta: Int) {
        if (localDrag != null || clockEdit != null || clockDrag != null) return
        if (horizontalDrawer()) {
            val next = LauncherGridPolicy.drawerStep(drawerPage,
                LauncherGridPolicy.pageCount(adapter.drawerResults.size, drawerPageSize), delta, appearance.drawerLoop)
            if (next != drawerPage) {
                resetDrawerMotion()
                drawerPage = next; filterDrawer(); renderPages(); grid.setSelection(0)
                animatePageContent(appearance.drawerTransition, delta)
            }
        } else if (!drawer) {
            val before = favorites.page()
            selectPage(LauncherPagePolicy.step(before, favorites.pageCount(), delta, favorites.loopPages()))
            if (favorites.page() != before) animatePageContent(appearance.homeTransition, delta)
        }
    }

    /** Horizontal swipe only on the page indicator: no interception of app/widget gestures. */
    private fun installPageGesture(view: View) {
        var startX = 0f
        var startY = 0f
        var tracking = false
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        val threshold = maxOf(dp(40), slop * 3)
        view.setOnTouchListener { target, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX; startY = event.rawY; tracking = true
                    target.isPressed = true
                    target.parent?.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_POINTER_DOWN -> { tracking = false; target.isPressed = false }
                MotionEvent.ACTION_MOVE -> {
                    if (kotlin.math.abs(event.rawX - startX) > slop || kotlin.math.abs(event.rawY - startY) > slop) target.isPressed = false
                }
                MotionEvent.ACTION_UP -> {
                    val dx = event.rawX - startX
                    val dy = event.rawY - startY
                    target.isPressed = false
                    if (tracking) {
                        if (kotlin.math.abs(dx) >= threshold && kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.5f) stepPage(if (dx < 0) 1 else -1)
                        else if (kotlin.math.abs(dx) <= slop && kotlin.math.abs(dy) <= slop) target.performClick()
                    }
                    tracking = false
                    target.parent?.requestDisallowInterceptTouchEvent(false)
                }
                MotionEvent.ACTION_CANCEL -> {
                    tracking = false; target.isPressed = false
                    target.parent?.requestDisallowInterceptTouchEvent(false)
                }
            }
            true
        }
    }

    private fun managePages() {
        if (localDrag != null || clockDrag != null || isDestroyed) return
        if (drawer) showDrawer(false)
        val count = favorites.pageCount()
        val ui = LauncherSettingsUi(this, design)
        val form = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        form.addView(ui.heading("Páginas da tela inicial ($count/${LauncherPagePolicy.MAX_PAGES})"))
        val dialog = AlertDialog.Builder(ui.context).setView(ScrollView(ui.context).apply { addView(form) })
            .setNegativeButton("Fechar", null).create()
        for (index in 0 until count) {
            val apps = favorites.components(index)
            val preview = apps.take(3).joinToString(", ") { appsByComponent[it]?.label ?: "Aplicativo indisponível" }
            val detail = if (apps.isEmpty()) "Sem atalhos" else "${apps.size} atalhos · $preview${if (apps.size > 3) "…" else ""}"
            val state = (if (index == favorites.page()) " · atual" else "") + (if (index == 0) " · principal" else "")
            ui.append(form, ui.navigationRow("▦", "Página ${index + 1}$state", detail) {
                dialog.dismiss(); managePage(index)
            })
        }
        if (count < LauncherPagePolicy.MAX_PAGES) ui.append(form, ui.button("+ Criar página", style = LauncherSettingsUi.ActionStyle.PRIMARY) {
            dialog.dismiss()
            if (favorites.addPage()) { filterApps(); selectGridStart() }
            managePages()
        })
        ui.switch(form, "Rolagem circular", favorites.loopPages()).setOnCheckedChangeListener { _, checked ->
            favorites.setLoopPages(checked); renderPages()
        }
        dialog.show(); ui.style(dialog)
    }

    private fun managePage(index: Int) {
        val ui = LauncherSettingsUi(this, design)
        if (localDrag != null || clockDrag != null || index !in 0 until favorites.pageCount()) return
        val count = favorites.pageCount()
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        actions.add("Abrir página" to { selectPage(index) })
        if (index > 1) actions.add("Mover para a esquerda" to { changePageOrder { favorites.movePage(index, index - 1) } })
        if (index in 1 until count - 1) actions.add("Mover para a direita" to { changePageOrder { favorites.movePage(index, index + 1) } })
        if (index > 0 && favorites.isPageEmpty(index)) actions.add("Excluir página vazia" to {
            AlertDialog.Builder(ui.context).setTitle("Excluir página ${index + 1}?")
                .setMessage("As outras páginas e seus atalhos serão preservados.")
                .setPositiveButton("Excluir") { _, _ -> changePageOrder { favorites.removePage(index) } }
                .setNegativeButton("Cancelar") { _, _ -> managePages() }.show().also(ui::style)
        })
        if (index == 0) actions.add("Página principal fixa (relógio)" to { managePages() })
        else if (!favorites.isPageEmpty(index)) actions.add("Para excluir, retire os atalhos primeiro" to { managePage(index) })
        ui.choices("Página ${index + 1}", actions.map { it.first }, negative = "Voltar", onNegative = { managePages() }) { which -> actions[which].second() }
    }

    private fun changePageOrder(change: () -> Boolean) {
        if (localDrag != null || clockDrag != null || drawer) return
        if (change()) { filterApps(); selectGridStart() }
        else Toast.makeText(this, "Não foi possível alterar a página.", Toast.LENGTH_SHORT).show()
        managePages()
    }

    private fun transferToPage(app: LauncherApp, move: Boolean) {
        val ui = LauncherSettingsUi(this, design)
        val pages = (0 until favorites.pageCount()).filter { it != favorites.page() }
        if (pages.isEmpty()) return
        ui.choices(if (move) "Mover ${app.label}" else "Fixar ${app.label} em outra página",
            pages.map { "Página ${it + 1} (${favorites.components(it).size}/24)" }, symbol = { "▤" }) { which ->
                if (favorites.transfer(app.component, pages[which], move)) {
                    filterApps()
                    Toast.makeText(this, "Atalho na página ${pages[which] + 1}", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(this, "Destino cheio, duplicado ou indisponível", Toast.LENGTH_SHORT).show()
            }
    }

    /** Deliberate vertical gestures on dedicated surfaces; taps remain accessible. */
    /** Observe only the desktop grid. Cancel its touch stream before executing a swipe. */
    private fun clearAppPress() {
        handler.removeCallbacks(fallbackHold)
        val owned = iconGesture.ownsStream
        iconGesture.clear()
        handler.removeCallbacks(appPressMenu)
        gridPressPoint = null
        gridPressMoved = false
        pendingAppPress = null
        val preview = heldAppMenu
        heldAppMenu = null
        preview?.dismiss()
        if (owned && ::grid.isInitialized) cancelGridTouch()
    }

    private fun queueAppPress(tile: View, app: LauncherApp) {
        handler.removeCallbacks(fallbackHold)
        iconGesture.markHeld()
        if (pendingAppPress?.app?.component == app.component) return
        val point = gridPressPoint
        if (gridPressMoved) trace(TraceEvent.PRESS_REJECTED)
        if (gridPressMoved) return
        gestureStart = null
        if (point == null || !loaded) { showAppActions(app, tile); return }
        pendingAppPress = PendingAppPress(app, tile, drawer, favorites.page(), point.first, point.second,
            if (tile.parent === dockRow) Area.DOCK else if (drawer) Area.DRAWER else Area.FAVORITES)
        handler.removeCallbacks(appPressMenu)
        handler.postDelayed(appPressMenu, LauncherWorkspaceInteraction.MENU_GRACE_MS)
    }

    private fun activateGridApp(app: LauncherApp, tile: View?) {
        if (organizing) showAppActions(app, tile) else {
            if (drawer) showDrawer(false)
            launchApp(app)
        }
    }

    private fun gridIconAt(x: Int, y: Int): Pair<LauncherApp, View>? {
        if (!::grid.isInitialized || !grid.isShown || !loaded) return null
        val bounds = android.graphics.Rect()
        fun hit(view: View) = view.isShown && view.getGlobalVisibleRect(bounds) && bounds.contains(x, y)
        if (!hit(grid)) return null
        if (!drawer) {
            if (hit(desktopClock) || hit(desktopEmpty)) return null
            val widgets = clockSurface.widgets as? android.view.ViewGroup
            if (widgets != null && (0 until widgets.childCount).any { hit(widgets.getChildAt(it)) }) return null
        }
        val location = IntArray(2).also { grid.getLocationOnScreen(it) }
        val position = grid.pointToPosition(x - location[0], y - location[1])
        val index = position - grid.firstVisiblePosition
        if (index !in 0 until grid.childCount) return null
        val tile = grid.getChildAt(index)
        val app = adapter.getItem(position) ?: return null
        return if (hit(tile)) app to tile else null
    }

    private fun dockIconAt(x: Int, y: Int): Pair<LauncherApp, View>? {
        if (!::dockRow.isInitialized || !dockRow.isShown || drawer || !loaded) return null
        val bounds = android.graphics.Rect()
        for (i in 0 until dockRow.childCount) {
            val tile = dockRow.getChildAt(i)
            val component = tile.tag as? ComponentName ?: continue
            if (tile.isShown && tile.getGlobalVisibleRect(bounds) && bounds.contains(x, y)) {
                return appsByComponent[component]?.let { it to tile }
            }
        }
        return null
    }

    private fun iconAt(x: Int, y: Int) = dockIconAt(x, y) ?: gridIconAt(x, y)

    private fun validAppPress(press: PendingAppPress): Boolean =
        active && !isDestroyed && press.drawer == drawer && press.page == favorites.page() &&
            press.tile.isAttachedToWindow && press.app.component in appsByComponent && localDrag == null &&
            (if (press.area == Area.DOCK) {
                !drawer && press.tile.parent === dockRow && press.tile.tag == press.app.component && press.app.component in dock.components()
            } else grid.indexOfChild(press.tile) >= 0 &&
                adapter.getItem(grid.firstVisiblePosition + grid.indexOfChild(press.tile))?.component == press.app.component)

    private fun cancelGridTouch() {
        val now = SystemClock.uptimeMillis()
        val cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
        try { super.dispatchTouchEvent(cancel) } finally { cancel.recycle() }
        clearGridPressedState()
    }

    private fun clearGridPressedState() {
        if (!::grid.isInitialized) return
        grid.isPressed = false
        grid.cancelLongPress()
        for (i in 0 until grid.childCount) {
            grid.getChildAt(i).isPressed = false
            grid.getChildAt(i).cancelLongPress()
            grid.getChildAt(i).jumpDrawablesToCurrentState()
        }
        grid.jumpDrawablesToCurrentState()
        if (::dockRow.isInitialized) for (i in 0 until dockRow.childCount) {
            val tile = dockRow.getChildAt(i)
            tile.isPressed = false; tile.cancelLongPress(); tile.jumpDrawablesToCurrentState()
        }
    }

    private fun gridTraceSurface() = if (drawer) TraceSurface.DRAWER else TraceSurface.HOME

    private fun trace(event: TraceEvent, surface: TraceSurface = traceTouchSurface ?: TraceSurface.NONE) =
        LauncherInteractionTrace.record(event, surface)

    private fun finishTraceTouch(event: TraceEvent) {
        traceTouchSurface?.let { trace(event, it) }
        traceTouchSurface = null
    }

    /** Observation only: does not intercept, consume, reschedule or synthesize touch events. */
    private fun observeInteraction(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                finishTraceTouch(TraceEvent.INTERRUPTED)
                val x = event.rawX.toInt(); val y = event.rawY.toInt()
                val bounds = android.graphics.Rect()
                if (::grid.isInitialized && grid.isShown && grid.getGlobalVisibleRect(bounds) && bounds.contains(x, y)) {
                    traceTouchSurface = gridTraceSurface()
                    val hit = gridIconAt(x, y) != null
                    trace(if (hit) TraceEvent.DOWN_APP else TraceEvent.DOWN_OTHER)
                } else if (::dockRow.isInitialized && dockRow.isShown && dockRow.getGlobalVisibleRect(bounds) && bounds.contains(x, y)) {
                    traceTouchSurface = TraceSurface.DOCK
                    trace(if (dockIconAt(x, y) != null) TraceEvent.DOWN_APP else TraceEvent.DOWN_OTHER)
                }
            }
            MotionEvent.ACTION_UP -> traceTouchSurface?.let { trace(TraceEvent.UP, it) }
            MotionEvent.ACTION_CANCEL -> traceTouchSurface?.let { trace(TraceEvent.CANCEL, it) }
        }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN && localDrag == null) resetDrawerMotion()
        observeInteraction(event)
        return try { routeTouchEvent(event) } finally {
            if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                iconGesture.clear(); traceTouchSurface = null
            }
        }
    }

    private fun routeTouchEvent(event: MotionEvent): Boolean {
        if (clockEdit != null) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN && traceTouchSurface != null) trace(TraceEvent.CLOCK_EDIT)
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                val bounds = android.graphics.Rect()
                clockEditTouch = clockSurface.getGlobalVisibleRect(bounds) && bounds.contains(event.rawX.toInt(), event.rawY.toInt())
            }
            if (clockEditTouch) super.dispatchTouchEvent(event)
            return true // Do not launch apps or route workspace swipes during direct editing.
        }
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            clearAppPress()
            if (::grid.isInitialized && localDrag == null) {
                val bounds = android.graphics.Rect()
                val x = event.rawX.toInt(); val y = event.rawY.toInt()
                if ((grid.getGlobalVisibleRect(bounds) && bounds.contains(x, y)) ||
                    (::dockRow.isInitialized && dockRow.getGlobalVisibleRect(bounds) && bounds.contains(x, y))) {
                    gridPressPoint = event.rawX to event.rawY
                    if (loaded && active && (dockIconAt(x, y) != null ||
                        gridScrollState != android.widget.AbsListView.OnScrollListener.SCROLL_STATE_FLING) &&
                        getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled != true) {
                        iconAt(x, y)?.let { (app, tile) ->
                            val area = if (tile.parent === dockRow) Area.DOCK else if (drawer) Area.DRAWER else Area.FAVORITES
                            iconGesture.begin(PendingAppPress(app, tile, drawer, favorites.page(), event.rawX, event.rawY, area),
                                event.rawX, event.rawY, event.eventTime)
                            handler.postDelayed(fallbackHold, ViewConfiguration.getLongPressTimeout().toLong())
                        }
                    }
                }
            }
            gestureConsumed = false
            gestureStart = null
            verticalLoopEdge = if (::grid.isInitialized && drawer && !horizontalDrawer())
                LauncherGridPolicy.verticalLoopEdge(appearance.drawerLoop && loaded,
                    grid.canScrollVertically(-1), grid.canScrollVertically(1)) else 0
            if (::grid.isInitialized && (horizontalDrawer() || (appearance.desktop && !drawer) || verticalLoopEdge != 0) &&
                (drawer || fallbackPress == null) && !organizing && localDrag == null &&
                getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled != true) {
                val bounds = android.graphics.Rect()
                if (grid.getGlobalVisibleRect(bounds) && bounds.contains(event.rawX.toInt(), event.rawY.toInt())) {
                    gestureStart = event.rawX to event.rawY
                    gestureStartedAt = event.eventTime
                }
            }
        }
        if (iconGesture.ownsStream && pendingAppPress == null) {
            val slop = ViewConfiguration.get(this).scaledTouchSlop.toFloat()
            val candidate = fallbackPress
            when (event.actionMasked) {
                MotionEvent.ACTION_MOVE -> {
                    iconGesture.move(event.rawX, event.rawY, slop)
                    if (candidate != null && fallbackPress == null) trace(TraceEvent.ICON_MOVED)
                    if (fallbackPress == null) handler.removeCallbacks(fallbackHold)
                }
                MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_POINTER_UP -> {
                    iconGesture.interrupt(); handler.removeCallbacks(fallbackHold)
                }
                MotionEvent.ACTION_UP -> {
                    handler.removeCallbacks(fallbackHold)
                    if (candidate != null) {
                        val hit = iconAt(event.rawX.toInt(), event.rawY.toInt())
                        val valid = validAppPress(candidate) && hit?.first?.component == candidate.app.component && hit?.second === candidate.tile
                        when (iconGesture.release(event.rawX, event.rawY, event.eventTime, slop,
                            ViewConfiguration.getLongPressTimeout().toLong(), valid)) {
                            LauncherIconGesture.Release.TAP -> {
                                clearAppPress(); gestureStart = null
                                trace(TraceEvent.TAP_ROUTED)
                                if (candidate.area == Area.DOCK) {
                                    trace(TraceEvent.DOCK_CLICK, TraceSurface.DOCK)
                                    if (organizing) showAppActions(candidate.app, candidate.tile) else launchApp(candidate.app)
                                } else {
                                    trace(TraceEvent.GRID_CLICK_APP, gridTraceSurface())
                                    activateGridApp(candidate.app, candidate.tile)
                                }
                                return true
                            }
                            LauncherIconGesture.Release.HOLD -> queueAppPress(candidate.tile, candidate.app)
                            LauncherIconGesture.Release.REJECT -> {
                                clearAppPress(); gestureStart = null
                                trace(TraceEvent.TAP_REJECTED)
                                return true
                            }
                            LauncherIconGesture.Release.SCROLL -> Unit
                        }
                    } else if (iconGesture.wasInterrupted) {
                        // A cancelled or non-scrolling moved touch must never become a delayed native click.
                        clearAppPress(); gestureStart = null
                        trace(TraceEvent.TAP_REJECTED)
                        return true
                    }
                }
                MotionEvent.ACTION_CANCEL -> { handler.removeCallbacks(fallbackHold); iconGesture.clear() }
            }
        }
        pendingAppPress?.let { press ->
            val valid = validAppPress(press)
            val decision = LauncherWorkspaceInteraction.pressDecision(valid, event.actionMasked == MotionEvent.ACTION_MOVE,
                event.actionMasked == MotionEvent.ACTION_UP, event.actionMasked == MotionEvent.ACTION_CANCEL ||
                    event.actionMasked == MotionEvent.ACTION_POINTER_DOWN || event.actionMasked == MotionEvent.ACTION_POINTER_UP,
                event.rawX - press.x, event.rawY - press.y, ViewConfiguration.get(this).scaledTouchSlop.toFloat())
            if (decision != LauncherWorkspaceInteraction.Press.WAIT) {
                trace(when (decision) {
                    LauncherWorkspaceInteraction.Press.DRAG -> TraceEvent.PRESS_DRAG
                    LauncherWorkspaceInteraction.Press.MENU -> TraceEvent.PRESS_MENU
                    else -> TraceEvent.PRESS_CANCEL
                })
                val owned = iconGesture.ownsStream
                clearAppPress(); gestureStart = null
                if (decision == LauncherWorkspaceInteraction.Press.DRAG) {
                    val it = press.app
                    val tile = press.tile
                    if (press.drawer) beginDrawerDrag(tile, it)
                    else if (organizing) beginOrganizationDrag(tile, it, press.area)
                    else if (press.area == Area.DOCK) beginDirectWorkspaceDrag(tile, it, Area.DOCK)
                    else beginDirectWorkspaceDrag(tile, it)
                }
                // Clear GridView's pressed state, without dispatching a normal click.
                if (!owned) {
                    val cancel = MotionEvent.obtain(event)
                    cancel.action = MotionEvent.ACTION_CANCEL
                    try { super.dispatchTouchEvent(cancel) } finally { cancel.recycle() }
                    clearGridPressedState()
                }
                if (decision == LauncherWorkspaceInteraction.Press.MENU) {
                    showAppActions(press.app, press.tile)
                }
                if (event.actionMasked != MotionEvent.ACTION_UP && event.actionMasked != MotionEvent.ACTION_CANCEL) gestureConsumed = true
            }
            return true
        }
        // Preserve ACTION_DOWN coordinates; scrolling must not become a fresh long press.
        if (event.actionMasked == MotionEvent.ACTION_MOVE) gridPressPoint?.let { point ->
            if (kotlin.math.hypot(event.rawX - point.first, event.rawY - point.second) > ViewConfiguration.get(this).scaledTouchSlop) {
                gridPressMoved = true
            }
        }
        if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN || event.actionMasked == MotionEvent.ACTION_POINTER_UP) {
            gridPressMoved = true
        }
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
            gridPressPoint = null
            gridPressMoved = false
            if (event.actionMasked == MotionEvent.ACTION_CANCEL) clearGridPressedState()
        }
        if (gestureConsumed) {
            if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) trace(TraceEvent.CONSUMED)
            if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) gestureConsumed = false
            return true
        }
        if (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN || event.actionMasked == MotionEvent.ACTION_CANCEL ||
            (drawer && !horizontalDrawer() && verticalLoopEdge == 0) || organizing || localDrag != null) gestureStart = null
        val start = gestureStart
        if ((event.actionMasked == MotionEvent.ACTION_MOVE || event.actionMasked == MotionEvent.ACTION_UP) && start != null) {
            val elapsed = event.eventTime - gestureStartedAt
            if (event.actionMasked == MotionEvent.ACTION_UP) gestureStart = null
            if (elapsed < 0 || elapsed >= ViewConfiguration.getLongPressTimeout()) gestureStart = null
            else {
                val threshold = LauncherGesturePolicy.swipeThreshold(dp(48), dp(32),
                    ViewConfiguration.get(this).scaledTouchSlop, elapsed)
                val direction = LauncherGesturePolicy.direction(event.rawX - start.first, event.rawY - start.second, threshold)
                if (direction != null) {
                    gestureStart = null
                    if (drawer && !horizontalDrawer()) {
                        val delta = when (direction) {
                            HomeDirection.UP -> 1
                            HomeDirection.DOWN -> -1
                            else -> 0
                        }
                        val target = LauncherGridPolicy.verticalLoopTarget(verticalLoopEdge, delta, adapter.count,
                            grid.canScrollVertically(-1), grid.canScrollVertically(1))
                        verticalLoopEdge = 0
                        if (target != null) {
                            trace(TraceEvent.SWIPE)
                            val cancel = MotionEvent.obtain(event)
                            cancel.action = MotionEvent.ACTION_CANCEL
                            super.dispatchTouchEvent(cancel); cancel.recycle()
                            grid.setSelection(target)
                            if (event.actionMasked != MotionEvent.ACTION_UP) gestureConsumed = true
                            return true
                        }
                        return super.dispatchTouchEvent(event)
                    }
                    val action = if (horizontalDrawer()) when (direction) {
                        HomeDirection.LEFT -> HomeAction.NEXT
                        HomeDirection.RIGHT -> HomeAction.PREVIOUS
                        else -> HomeAction.NONE
                    } else LauncherGestureSettings.action(this, direction)
                    val scroll = when (direction) {
                        HomeDirection.UP -> grid.canScrollVertically(1)
                        HomeDirection.DOWN -> grid.canScrollVertically(-1)
                        else -> false
                    }
                    if (!scroll && action != HomeAction.NONE) {
                        trace(TraceEvent.SWIPE)
                        val cancel = MotionEvent.obtain(event)
                        cancel.action = MotionEvent.ACTION_CANCEL
                        super.dispatchTouchEvent(cancel)
                        cancel.recycle()
                        if (event.actionMasked != MotionEvent.ACTION_UP) gestureConsumed = true
                        AppDiagnostics.launcherStage("gesture")
                        when (action) {
                            HomeAction.DRAWER -> showDrawer(true)
                            HomeAction.NEXT -> stepPage(1)
                            HomeAction.PREVIOUS -> stepPage(-1)
                            HomeAction.SETTINGS -> showLauncherSettings()
                            HomeAction.MODULES -> showModules()
                            HomeAction.ENERGY -> showEnergy()
                            HomeAction.NONE -> Unit
                        }
                        return true
                    }
                }
            }
        }
        if (event.actionMasked == MotionEvent.ACTION_UP && iconGesture.ownsStream &&
            (traceTouchSurface == TraceSurface.DOCK || gridScrollState == android.widget.AbsListView.OnScrollListener.SCROLL_STATE_IDLE)) {
            clearAppPress()
            trace(TraceEvent.TAP_REJECTED)
            return true
        }
        return super.dispatchTouchEvent(event)
    }

    private fun installDrawerGesture(view: View) {
        var startX = 0f
        var startY = 0f
        var startedAt = 0L
        var tracking = false
        var moved = false
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        view.setOnTouchListener { target, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX; startY = event.rawY; startedAt = event.eventTime
                    tracking = true; moved = false
                    target.isPressed = true
                    target.parent?.requestDisallowInterceptTouchEvent(true)
                    true
                }
                MotionEvent.ACTION_POINTER_DOWN -> { tracking = false; target.isPressed = false; true }
                MotionEvent.ACTION_MOVE -> {
                    moved = moved || LauncherGesturePolicy.movedBeyondSlop(event.rawX-startX, event.rawY-startY, slop.toFloat())
                    if (moved) target.isPressed = false
                    true
                }
                MotionEvent.ACTION_UP -> {
                    target.isPressed = false
                    val dx = event.rawX - startX
                    val dy = event.rawY - startY
                    val elapsed = event.eventTime - startedAt
                    val threshold = LauncherGesturePolicy.swipeThreshold(dp(48), dp(32), slop, elapsed)
                    if (tracking) {
                        when (LauncherGesturePolicy.direction(dx, dy, threshold)) {
                            HomeDirection.UP -> if (!drawer) showDrawer(true)
                            HomeDirection.DOWN -> if (drawer) showDrawer(false)
                            else -> if (!moved && !LauncherGesturePolicy.movedBeyondSlop(dx, dy, slop.toFloat())) target.performClick()
                        }
                    }
                    tracking = false
                    target.parent?.requestDisallowInterceptTouchEvent(false)
                    true
                }
                MotionEvent.ACTION_CANCEL -> { tracking = false; target.isPressed = false; target.parent?.requestDisallowInterceptTouchEvent(false); true }
                else -> true
            }
        }
    }

    private fun renderDock() {
        if (!::dockRow.isInitialized || drawer || !appearance.showDock) return
        dockRow.removeAllViews()
        val stored = dock.components()
        // Keep five equally weighted slots, even when shortcuts are missing or removed.
        val slots = LauncherDockLayout.slots(stored)
        val iconHeight = dp(LauncherGridPolicy.dockSize(appearance.dockIconSize, appearance.iconSize))
        val dockPadding = dp(LauncherGridPolicy.spacing(appearance.dockGap, 4)) / 2
        val canAdd = (!appearance.desktop || organizing) && stored.size < LauncherDock.MAX_DOCK
        var addShown = false
        slots.forEachIndexed { index, key ->
            val app = key?.let { appsByComponent[key] }
            val tile = vertical().apply {
                gravity = Gravity.CENTER
                minimumHeight = dp(56)
                setPadding(dockPadding, dp(3), dockPadding, dp(3))
                if (index == LauncherDockLayout.CENTER) {
                    tag = DOCK_DRAWER_TAG
                    background = design.interactive(this@LauncherActivity, Color.TRANSPARENT, radius = 14, outlined = false)
                    contentDescription = "Abrir aplicativos; deslize para cima"
                    isFocusable = true
                    addView(label("▦", (LauncherGridPolicy.dockSize(appearance.dockIconSize, appearance.iconSize) * 0.7f), design.text).apply {
                        gravity = Gravity.CENTER
                        wallpaperLabel(this, design.text)
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }, LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption("Aplicativos"), LinearLayout.LayoutParams(-1, -2))
                    setOnClickListener { showDrawer(true) }
                    installDrawerGesture(this)
                } else if (app != null) {
                    background = design.interactive(this@LauncherActivity, Color.TRANSPARENT, radius = 14, outlined = false)
                    isFocusable = true
                    contentDescription = app.label
                    addView(ImageView(this@LauncherActivity).apply {
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        // Width is determined by the weighted dock slot. Rasterize only after layout.
                        addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
                            val side = minOf(view.width - view.paddingLeft - view.paddingRight,
                                view.height - view.paddingTop - view.paddingBottom)
                            if (side > 0) icons.bind(view as ImageView, app.component, side)
                        }
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }, LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption(app.label), LinearLayout.LayoutParams(-1, -2))
                    tag = app.component
                    setOnClickListener {
                        if (!iconGesture.ownsStream) {
                            trace(TraceEvent.DOCK_CLICK, TraceSurface.DOCK)
                            if (organizing) showAppActions(app, this) else launchApp(app)
                        }
                    }
                    setOnLongClickListener {
                        if (!iconGesture.ownsStream) {
                            if (organizing) beginOrganizationDrag(this, app, Area.DOCK) else showAppActions(app, this)
                        }
                        true
                    }
                } else if (key == null && canAdd && !addShown) {
                    addShown = true
                    isFocusable = true
                    background = design.interactive(this@LauncherActivity, Color.TRANSPARENT, radius = 14, outlined = false)
                    contentDescription = "Adicionar aplicativo ao dock"
                    addView(label("+", 26f, design.text).apply {
                        gravity = Gravity.CENTER; wallpaperLabel(this, design.text)
                    }, LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption("Adicionar"), LinearLayout.LayoutParams(-1, -2))
                    setOnClickListener { chooseDockApp() }
                } else {
                    // Empty visual slot; do not delete unavailable stored shortcuts.
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    addView(View(this@LauncherActivity), LinearLayout.LayoutParams(-1, iconHeight))
                    if (appearance.dockLabels) addView(dockCaption(""), LinearLayout.LayoutParams(-1, -2))
                }
            }
            dockRow.addView(tile, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }

    private fun dockCaption(text: String) = label(text, appearance.dockLabelSize.toFloat()).apply {
        wallpaperLabel(this, design.text)
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    private fun chooseDockApp() {
        if (drawer || localDrag != null || !loaded) return
        val existing = dock.components()
        val candidates = appsByComponent.values.filter { it.component !in existing }
        if (existing.size >= LauncherDock.MAX_DOCK || candidates.isEmpty()) {
            Toast.makeText(this, if (existing.size >= LauncherDock.MAX_DOCK) "Dock cheio: até quatro atalhos" else "Nenhum aplicativo disponível", Toast.LENGTH_SHORT).show()
            return
        }
        LauncherAppNamesDialog.show(this, design, candidates.map { it.copy(label = names.label(it)) }, "Adicionar ao dock") { app ->
            if (!drawer && app.component in appsByComponent && app.component !in dock.components()) {
                if (dock.place(app.component, null)) filterApps()
                else Toast.makeText(this, "Dock cheio ou indisponível", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setOrganizing(enabled: Boolean) {
        clearAppPress()
        finishClockEdit(false)
        if (drawer && enabled) return
        if (!enabled) cancelOrganizationDrag()
        organizing = enabled
        renderMode()
        if (enabled) Toast.makeText(this, "Arraste um ícone para uma posição, pasta ou dock. Toque para opções.", Toast.LENGTH_LONG).show()
    }

    private fun cancelOrganizationDrag() {
        val drag = localDrag ?: return
        localDrag = null
        trace(TraceEvent.DRAG_CANCELLED, TraceSurface.NONE)
        runCatching { drag.source.cancelDragAndDrop() }.onFailure { AppDiagnostics.launcherFailure("cancelDrag", it) }
        grid.alpha = 1f
        dockRow.alpha = 1f
        for (i in 0 until folderRow.childCount) folderRow.getChildAt(i).alpha = 1f
        clearGridPressedState()
        drag.source.isPressed = false
        if (drag.changed) handler.post { if (active && !isDestroyed && !drawer && workspaceRefreshPending && localDrag == null) filterApps() }
    }

    private fun beginOrganizationDrag(tile: View, app: LauncherApp, area: Area) {
        if (!organizing || drawer || localDrag != null) return
        val drag = LocalDrag(app.component, area, tile)
        localDrag = drag
        // Local-only drag: no global flag or exported component information.
        val started = runCatching {
            tile.startDragAndDrop(ClipData.newPlainText("Uai Sentinela", ""), View.DragShadowBuilder(tile), drag, 0)
        }.onFailure { AppDiagnostics.launcherFailure("organizationDrag", it) }.getOrDefault(false)
        if (!started) { localDrag = null; showAppActions(app, tile) }
    }

    private fun beginDirectWorkspaceDrag(tile: View, app: LauncherApp, area: Area = Area.FAVORITES) {
        if (!active || drawer || organizing || !loaded || localDrag != null || clockDrag != null || !tile.isAttachedToWindow) return
        startDirectDrag(tile, app, area)
    }

    private fun startDirectDrag(tile: View, app: LauncherApp, area: Area) {
        val drag = LocalDrag(app.component, area, root, directPage = favorites.page())
        localDrag = drag
        gestureStart = null
        val started = runCatching {
            root.startDragAndDrop(ClipData.newPlainText("Uai Sentinela", ""), View.DragShadowBuilder(tile), drag, 0)
        }.onFailure { AppDiagnostics.launcherFailure(if (area == Area.DRAWER) "drawerDrag" else "workspaceDrag", it) }.getOrDefault(false)
        trace(if (started) TraceEvent.DRAG_STARTED else TraceEvent.DRAG_START_FAILED)
        if (!started) { localDrag = null; showAppActions(app, tile) }
        else if (area == Area.DRAWER) showDrawer(false)
    }

    /** Hit visible logical cells, accepting narrow gaps without guessing off-screen slots. */
    private fun workspaceDropPosition(x: Float, y: Float): Int {
        if (x < grid.paddingLeft || x >= grid.width - grid.paddingRight ||
            y < grid.paddingTop || y >= grid.height - grid.paddingBottom) return -1
        val exact = grid.pointToPosition(x.toInt(), y.toInt())
        if (exact != android.widget.AdapterView.INVALID_POSITION) return adapter.logicalPosition(exact)
        val bounds = (0 until grid.childCount).map { index ->
            val child = grid.getChildAt(index)
            LauncherCellPolicy.HitCell(grid.firstVisiblePosition + index,
                child.left, child.top, child.right, child.bottom)
        }
        return adapter.logicalPosition(LauncherCellPolicy.nearestCell(bounds, x, y, grid.horizontalSpacing, grid.verticalSpacing))
    }

    private fun finishDirectWorkspaceDrag(drag: LocalDrag, accepted: Boolean) {
        trace(if (accepted) TraceEvent.DRAG_ACCEPTED else TraceEvent.DRAG_REJECTED, TraceSurface.NONE)
        handler.post {
            if (!active || isDestroyed || drawer || organizing || localDrag != null || drag.directPage != favorites.page()) return@post
            if (drag.changed) filterApps()
        }
    }

    private fun beginDrawerDrag(tile: View, app: LauncherApp) {
        if (!drawer || localDrag != null || !loaded || !tile.isAttachedToWindow) return
        startDirectDrag(tile, app, Area.DRAWER)
    }

    /** Stable root receives direct drops even when the drawer hides the dock at drag start. */
    private fun handleDirectDrop(event: DragEvent): Boolean {
        val drag = event.localState as? LocalDrag ?: return false
        if (drag.directPage == null || drag !== localDrag) return false
        when (event.action) {
            DragEvent.ACTION_DRAG_STARTED -> return true
            DragEvent.ACTION_DRAG_ENDED -> {
                localDrag = null
                clearGridPressedState()
                drag.source.isPressed = false
                grid.alpha = 1f; dockRow.alpha = 1f
                finishDirectWorkspaceDrag(drag, event.result)
            }
            DragEvent.ACTION_DROP -> {
                if (!active || drawer || organizing || drag.directPage != favorites.page() || drag.component !in appsByComponent) return false
                val origin = when (drag.area) {
                    Area.FAVORITES -> favorites.components()
                    Area.DOCK -> dock.components()
                    Area.DRAWER -> appsByComponent.keys
                }
                if (drag.component !in origin) return false
                val point = LauncherDropGeometry.fromRoot(root, event.x, event.y)
                fun hit(view: View) = point.hits(view)
                val accepted = when {
                    appearance.showDock && hit(dockRow) -> {
                        val index = (0 until dockRow.childCount).firstOrNull { hit(dockRow.getChildAt(it)) } ?: return false
                        val slot = LauncherDropPolicy.dockIndex(index) ?: return false
                        val anchor = dock.components().getOrNull(slot)
                        dock.place(drag.component, anchor)
                    }
                    hit(grid) && !hit(desktopClock) && ((clockSurface.widgets as? android.view.ViewGroup)?.let { widgets ->
                        (0 until widgets.childCount).none { hit(widgets.getChildAt(it)) }
                    } != false) -> {
                        val (gx, gy) = point.relativeTo(grid)
                        if (appearance.desktop) {
                            val position = workspaceDropPosition(gx, gy)
                            if (!LauncherDropPolicy.validCell(favorites.slots(), drag.component, position)) return false
                            favorites.placeAt(drag.component, position)
                        } else {
                            val anchor = adapter.getItem(grid.pointToPosition(gx.toInt(), gy.toInt()))?.component
                            favorites.place(drag.component, anchor)
                        }
                    }
                    else -> false
                }
                drag.changed = accepted
                if (accepted) workspaceRefreshPending = true
                else Toast.makeText(this, "Destino cheio ou indisponível", Toast.LENGTH_SHORT).show()
                return accepted
            }
        }
        return true
    }

    private fun finishDrawerDrag(drag: LocalDrag) {
        if (drag.area == Area.DRAWER) handler.post {
            if (active && !isDestroyed && localDrag == null && organizing) setOrganizing(false)
        }
    }

    private fun handleOrganizationDrop(event: DragEvent, area: Area): Boolean {
        val drag = event.localState as? LocalDrag ?: return false
        if (drag.directPage != null) return false
        val target = if (area == Area.FAVORITES) grid else dockRow
        if (event.action == DragEvent.ACTION_DRAG_ENDED) {
            clearGridPressedState()
            drag.source.isPressed = false
            target.alpha = 1f
            if (localDrag === drag) {
                localDrag = null
                finishDrawerDrag(drag)
            }
            return true
        }
        if (drag !== localDrag || drawer || (area == Area.DOCK && !appearance.showDock)) return false
        if (!organizing) return false
        when (event.action) {
            DragEvent.ACTION_DRAG_STARTED -> return true
            DragEvent.ACTION_DRAG_ENTERED -> target.alpha = 0.78f
            DragEvent.ACTION_DRAG_EXITED -> target.alpha = 1f
            DragEvent.ACTION_DROP -> {
                target.alpha = 1f
                if (drag.component !in appsByComponent) return false
                val origin = when (drag.area) {
                    Area.FAVORITES -> favorites.components()
                    Area.DOCK -> dock.components()
                    Area.DRAWER -> appsByComponent.keys
                }
                if (drag.component !in origin) return false
                val anchor = if (area == Area.FAVORITES) {
                    adapter.getItem(grid.pointToPosition(event.x.toInt(), event.y.toInt()))?.component
                } else {
                    val slot = (0 until dockRow.childCount).map { dockRow.getChildAt(it) }
                        .firstOrNull { event.x >= it.left && event.x < it.right && event.y >= it.top && event.y < it.bottom }
                    if (slot?.tag == DOCK_DRAWER_TAG) return false
                    slot?.tag as? ComponentName
                }
                val accepted = if (area == Area.FAVORITES && appearance.desktop) {
                    favorites.placeAt(drag.component, workspaceDropPosition(event.x, event.y))
                } else if (area == Area.FAVORITES) favorites.place(drag.component, anchor) else dock.place(drag.component, anchor)
                if (!accepted) Toast.makeText(this, "Destino cheio ou indisponível", Toast.LENGTH_SHORT).show()
                // Rebind only after drop dispatch; do not replace views during the drag.
                if (accepted) handler.post { if (active && !isDestroyed) filterApps() }
                return accepted
            }
        }
        return true
    }

    private fun renderFolders() {
        val values = if (drawer) emptyList() else folders.all()
        folderStrip.visibility = if (drawer || (values.isEmpty() && !organizing)) View.GONE else View.VISIBLE
        folderRow.removeAllViews()
        values.forEach { folder ->
            val tile = vertical().apply {
                gravity = Gravity.CENTER; minimumHeight = dp(64); isFocusable = true
                setPadding(dp(3), dp(3), dp(3), dp(3))
                background = design.interactive(this@LauncherActivity,
                    if (appearance.desktop) Color.TRANSPARENT else design.raised, 12, false)
                contentDescription = "Pasta ${folder.name}, ${folder.members.size} atalhos"
                val preview = vertical().apply {
                    gravity = Gravity.CENTER
                    background = design.shape(this@LauncherActivity, design.raised, 12, false)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    val keys = LauncherFolderPolicy.preview(folder.members)
                    if (keys.isEmpty()) addView(label("▦", 22f, design.muted).apply { gravity = Gravity.CENTER })
                    else for (row in 0..1) {
                        val line = LinearLayout(this@LauncherActivity).apply { gravity = Gravity.CENTER }
                        for (column in 0..1) {
                            val key = keys.getOrNull(row * 2 + column)
                            val image = ImageView(this@LauncherActivity).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
                            val component = key?.let { ComponentName.unflattenFromString(it) }
                            if (component != null && component in appsByComponent) icons.bind(image, component, dp(19))
                            else if (key != null) image.setImageResource(android.R.drawable.sym_def_app_icon)
                            line.addView(image, LinearLayout.LayoutParams(dp(19), dp(19)).apply { setMargins(dp(1), dp(1), dp(1), dp(1)) })
                        }
                        addView(line)
                    }
                }
                addView(preview, LinearLayout.LayoutParams(dp(48), dp(48)))
                addView(label(folder.name, 12f, design.text).apply {
                    gravity = Gravity.CENTER; maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
                    wallpaperLabel(this, design.text); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }, LinearLayout.LayoutParams(-1, -2))
                addView(label("${folder.members.size} apps", 10f, design.muted).apply {
                    gravity = Gravity.CENTER; wallpaperLabel(this, design.muted)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }, LinearLayout.LayoutParams(-1, -2))
                setOnClickListener { if (organizing) manageFolder(folder.id) else openFolder(folder.id) }
                setOnLongClickListener { manageFolder(folder.id); true }
                setOnDragListener { view, event -> handleFolderDrop(view, event, folder.id) }
            }
            folderRow.addView(tile, LinearLayout.LayoutParams(dp(80), -2).apply { marginEnd = dp(6); bottomMargin = dp(6) })
        }
        if (!drawer && organizing && values.size < LauncherFolderPolicy.MAX_FOLDERS) {
            val create = desktopButton("+ Pasta", "Criar pasta ou soltar aplicativo para criar") { folderNameDialog() }
            create.setOnDragListener { view, event -> handleFolderDrop(view, event, null) }
            folderRow.addView(create, LinearLayout.LayoutParams(-2, dp(56)))
        }
    }

    /** Cross-area drops copy shortcuts; the source and its position remain untouched. */
    private fun handleFolderDrop(target: View, event: DragEvent, folderId: String?): Boolean {
        val drag = event.localState as? LocalDrag ?: return false
        if (drag.directPage != null) return false
        if (event.action == DragEvent.ACTION_DRAG_ENDED) {
            target.alpha = 1f
            if (localDrag === drag) { localDrag = null; finishDrawerDrag(drag) }
            return true
        }
        if (drag !== localDrag || !organizing || drawer) return false
        when (event.action) {
            DragEvent.ACTION_DRAG_STARTED -> return true
            DragEvent.ACTION_DRAG_ENTERED -> target.alpha = 0.65f
            DragEvent.ACTION_DRAG_EXITED -> target.alpha = 1f
            DragEvent.ACTION_DROP -> {
                target.alpha = 1f
                val app = appsByComponent[drag.component] ?: return false
                val origin = when (drag.area) {
                    Area.FAVORITES -> favorites.components()
                    Area.DOCK -> dock.components()
                    Area.DRAWER -> appsByComponent.keys
                }
                if (drag.component !in origin) return false
                if (folderId == null) {
                    if (folders.all().size >= LauncherFolderPolicy.MAX_FOLDERS) return false
                    handler.post {
                        if (active && !isDestroyed && organizing && !drawer && app.component in appsByComponent) {
                            folderNameDialog(app = app)
                        }
                    }
                    return true
                }
                val accepted = folders.add(folderId, drag.component)
                if (accepted) handler.post { if (active && !isDestroyed) filterApps() }
                else Toast.makeText(this, "Pasta cheia ou indisponível", Toast.LENGTH_SHORT).show()
                return accepted
            }
        }
        return true
    }

    private fun folderNameDialog(existing: LauncherFolder? = null, app: LauncherApp? = null) {
        val ui = LauncherSettingsUi(this, design)
        val input = ui.textField("Nome da pasta").apply {
            contentDescription = "Nome da pasta"
            filters = arrayOf(android.text.InputFilter.LengthFilter(LauncherFolderPolicy.MAX_NAME))
            setText(existing?.name.orEmpty())
            setSelection(text.length)
        }
        val dialog = AlertDialog.Builder(ui.context)
            .setTitle(if (existing == null) "Nova pasta" else "Renomear pasta")
            .setView(ui.column().apply {
                setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(8)); addView(input)
            }).setNegativeButton("Cancelar", null).setPositiveButton("Salvar", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = input.text.toString()
                if (app != null && app.component !in appsByComponent) {
                    input.error = "Aplicativo indisponível"
                    return@setOnClickListener
                }
                val ok = if (existing == null) folders.create(name, app?.component) else folders.rename(existing.id, name)
                if (ok) { dialog.dismiss(); filterApps() }
                else input.error = "Nome inválido, repetido ou limite de 12 pastas atingido"
            }
        }
        dialog.show(); ui.style(dialog)
    }

    private fun addToFolder(app: LauncherApp) {
        val ui = LauncherSettingsUi(this, design)
        val values = folders.all()
        val options = values.map { "${it.name} (${it.members.size})" } + "Criar nova pasta"
        ui.choices("Adicionar ${app.label} à pasta", options, symbol = { if (it == values.size) "+" else "▱" }) { which ->
                if (which == values.size) folderNameDialog(app = app)
                else if (folders.add(values[which].id, app.component)) {
                    filterApps()
                    Toast.makeText(this, "Atalho na pasta ${values[which].name}", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(this, "Pasta cheia ou indisponível", Toast.LENGTH_SHORT).show()
            }
    }

    private fun folderItems(folder: LauncherFolder): List<LauncherAppNamesDialog.Item> = folder.members.map { key ->
        val component = ComponentName.unflattenFromString(key)
        val app = component?.let { appsByComponent[it] }
        LauncherAppNamesDialog.Item(key, app?.label ?: "Aplicativo indisponível", app?.component)
    }

    private fun openFolder(id: String, asGrid: Boolean = true) {
        val ui = LauncherSettingsUi(this, design)
        val folder = folders.all().firstOrNull { it.id == id } ?: return
        if (folder.members.isEmpty()) {
            ui.show(AlertDialog.Builder(ui.context).setTitle(folder.name)
                .setMessage("Pasta vazia. Pressione um aplicativo na gaveta e escolha Adicionar à pasta.")
                .setNeutralButton("Organizar") { _, _ -> manageFolder(id) }.setNegativeButton("Fechar", null), appearance.folderOpacity)
            return
        }
        LauncherAppNamesDialog.showItems(this, design, folderItems(folder), folder.name, "Organizar", { manageFolder(id) },
            onLongPress = { row -> row.component?.let { appsByComponent[it] }?.let { showAppActions(it) } }, backgroundOpacity = appearance.folderOpacity, folderGrid = asGrid) { row ->
            val app = row.component?.let { appsByComponent[it] }
            trace(if (app != null) TraceEvent.FOLDER_CLICK else TraceEvent.FOLDER_MISSING, TraceSurface.FOLDER)
            if (app != null) launchApp(app)
            else Toast.makeText(this, "Aplicativo indisponível", Toast.LENGTH_SHORT).show()
        }
    }

    private fun chooseFolderApp(id: String) {
        if (drawer || localDrag != null || !loaded) return
        val folder = folders.all().firstOrNull { it.id == id } ?: return
        val candidates = appsByComponent.values.filter { it.component.flattenToString() !in folder.members }
        if (folder.members.size >= LauncherFolderPolicy.MAX_MEMBERS || candidates.isEmpty()) return
        LauncherAppNamesDialog.show(this, design, candidates.map { it.copy(label = names.label(it)) }, "Adicionar a ${folder.name}") { app ->
            if (app.component in appsByComponent) {
                if (folders.add(id, app.component)) filterApps()
                else Toast.makeText(this, "Pasta cheia ou indisponível", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun reorderFolder(id: String) {
        val folder = folders.all().firstOrNull { it.id == id } ?: return
        val rows = folderItems(folder)
        if (rows.size < 2) return
        val ui = LauncherSettingsUi(this, design)
        ui.choices("Ordenar ${folder.name}", rows.mapIndexed { index, row -> "${index + 1}. ${row.label}" }, negative = "Voltar", onNegative = { manageFolder(id) }) { index ->
            val row = rows[index]
            val positions = rows.indices.filter { it != index }
            ui.choices("Mover ${row.label} para", positions.map { "Posição ${it + 1}" }, negative = "Voltar", onNegative = { reorderFolder(id) }) { choice ->
                if (folders.reorder(id, folder.members, row.key, positions[choice])) {
                    filterApps(); reorderFolder(id)
                } else Toast.makeText(this, "Pasta alterada. Abra novamente.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun manageFolder(id: String) {
        val ui = LauncherSettingsUi(this, design)
        val values = folders.all()
        val folder = values.firstOrNull { it.id == id } ?: return
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        actions.add("Abrir pasta" to { openFolder(id) })
        if (folder.members.isNotEmpty()) actions.add("Abrir em lista" to { openFolder(id, asGrid = false) })
        if (folder.members.size > 1) actions.add("Ordenar aplicativos" to { reorderFolder(id) })
        actions.add("Renomear" to { folderNameDialog(existing = folder) })
        if (folder.members.size < LauncherFolderPolicy.MAX_MEMBERS) actions.add("Adicionar aplicativo" to { chooseFolderApp(id) })
        if (folder.members.isNotEmpty()) actions.add("Remover atalho" to {
            LauncherAppNamesDialog.showItems(this, design, folderItems(folder), "Remover atalho de ${folder.name}") { row ->
                folders.remove(id, row.key); filterApps(); manageFolder(id)
            }
        })
        val index = values.indexOf(folder)
        if (index > 0) actions.add("Mover pasta para antes" to { folders.move(id, -1); filterApps() })
        if (index < values.lastIndex) actions.add("Mover pasta para depois" to { folders.move(id, 1); filterApps() })
        actions.add("Excluir pasta" to {
            AlertDialog.Builder(ui.context).setTitle("Excluir ${folder.name}?")
                .setMessage("Somente a pasta e seus atalhos serão removidos. Aplicativos, favoritos e dock serão preservados.")
                .setPositiveButton("Excluir") { _, _ -> folders.delete(id); filterApps() }
                .setNegativeButton("Cancelar", null).show().also(ui::style)
        })
        ui.choices(folder.name, actions.map { it.first }, negative = "Fechar") { which ->
            actions[which].second()
        }
    }

    private fun refreshAppNames() {
        // Anchor the old, unfiltered catalog before replacing its entries (install/rename).
        if (loaded && drawer && !searchExpanded && rememberDrawer()) {
            saveDrawerPosition()
            drawerRestorePending = true
            drawerGeometryDirty = true
            grid.requestLayout()
        }
        val collator = java.text.Collator.getInstance()
        val displayed = (apps + LauncherModuleTiles.entries(this)).map { it.copy(label = names.label(it)) }
            .sortedWith { a, b -> collator.compare(a.label, b.label) }
        appsByComponent = displayed.associateBy { it.component }
        recentInstalled = displayed.filter { it.firstInstalledAt > 0L }
            .sortedByDescending { it.firstInstalledAt }.distinctBy { it.component.packageName }.take(8)
        // Both surfaces resolve the same stable keys; the installed-app catalog stays separate.
        drawerResultCache.clear()
        drawerEntries = LauncherDrawerPolicy.index(displayed, { app -> app.label }, LauncherModuleTiles::searchTerms)
    }

    private fun showAppNamesSettings() {
        if (!loaded) {
            Toast.makeText(this, "Aguarde o carregamento dos aplicativos.", Toast.LENGTH_SHORT).show()
            return
        }
        LauncherAppNamesDialog.show(this, design, appsByComponent.values.toList()) { app ->
            renameApp(app)
        }
    }

    private fun renameApp(app: LauncherApp) = showShortcutEditor(app, null)

    private fun showShortcutEditor(app: LauncherApp, organization: List<Pair<String, () -> Unit>>?) {
        if (app.component !in appsByComponent) return
        val ui = LauncherSettingsUi(this, design)
        val input = ui.textField("Nome do atalho").apply {
            setText(app.label); selectAll()
            filters = arrayOf(android.text.InputFilter.LengthFilter(LauncherNamePolicy.MAX_LENGTH))
        }
        fun save(value: String?) {
            if (app.component !in appsByComponent) return
            names.set(app.component, value)
            refreshAppNames(); filterApps()
        }
        val form = ui.column().apply {
            setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(8)); addView(input)
        }
        val dialog = AlertDialog.Builder(ui.context)
            .setTitle(if (organization == null) "Nome do atalho" else "Editar atalho").setView(form)
            .setMessage(if (organization == null) "Altera apenas o nome exibido no launcher." else "O ícone é aplicado pelo seletor; salve o nome separadamente.")
            .setPositiveButton("Salvar") { _, _ -> save(input.text.toString()) }
            .setNeutralButton("Restaurar") { _, _ -> save(null) }
            .setNegativeButton("Cancelar", null).create()
        if (organization != null) {
            form.addView(ui.button("Personalizar ícone") { customizeIcon(app) })
            if (organization.isNotEmpty()) form.addView(ui.button("Organização do atalho") {
                ui.choices("Organização do atalho", organization.map { it.first }) { index ->
                    dialog.dismiss()
                    if (app.component in appsByComponent) { organization[index].second(); filterApps() }
                }
            })
        }
        dialog.show(); ui.style(dialog)
    }

    private fun iconTargetAvailable(target: ComponentName): Boolean =
        LauncherBackupPolicy.component(target.flattenToString()) &&
            (LauncherModuleTiles.resolve(packageName, target) != null ||
                runCatching { packageManager.getActivityInfo(target, 0); true }.getOrDefault(false))

    private fun iconChanged() {
        icons.clear()
        filterApps()
        Toast.makeText(this, "Ícone atualizado no launcher", Toast.LENGTH_SHORT).show()
    }

    private fun saveIconChoice(target: ComponentName, value: String?) {
        iconEditGeneration++
        if (iconTargetAvailable(target) && iconOverrides.set(target, value)) iconChanged()
        else Toast.makeText(this, "Ícone ou aplicativo indisponível", Toast.LENGTH_SHORT).show()
    }

    private fun choosePackIcon(target: ComponentName) {
        val ui = LauncherSettingsUi(this, design)
        val packs = LauncherIconPack.installed(this)
        if (packs.isEmpty()) { ui.help("Pacotes de ícones", "Nenhum pacote compatível instalado."); return }
        ui.choices("Escolher pacote de ícones", packs.map { it.second }) { index ->
            val pack = packs[index].first
            ui.choices("Ícone do pacote", listOf("Ícone correspondente a este atalho", "Ícone de outro aplicativo")) { option ->
                fun select(source: ComponentName) {
                    val ticket = ++iconEditGeneration
                    val previewPixels = dp(appearance.drawerIconSize)
                    worker.execute {
                        val exists = runCatching { LauncherIconPack(applicationContext, pack).drawable(source, previewPixels) != null }.getOrDefault(false)
                        handler.post {
                            if (!isDestroyed && !isFinishing && ticket == iconEditGeneration && backupRevision == LauncherBackupStore.revision) {
                                if (exists) saveIconChoice(target, "pack:$pack:${source.flattenToString()}")
                                else Toast.makeText(this, "O pacote não contém um ícone para esse aplicativo", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                if (option == 0) select(target)
                else LauncherAppNamesDialog.show(this, design, apps, "Escolher aplicativo de referência", originalIcons = true) { select(it.component) }
            }
        }
    }

    private fun customizeIcon(app: LauncherApp) {
        val target = app.component
        if (!iconTargetAvailable(target)) return
        iconEditGeneration++
        val ui = LauncherSettingsUi(this, design)
        val current = iconOverrides.get(target)
        val description = when (current?.substringBefore(':')) {
            "original" -> if (app.module != null) "Original do módulo" else "Original do Android"
            "app" -> "Ícone de outro aplicativo"
            "pack" -> "Pacote individual"
            "image" -> "Imagem pessoal"
            else -> "Padrão do launcher"
        }
        ui.choices("Ícone de ${names.label(app)} · $description", listOf("Usar imagem do aparelho", "Escolher ícone de outro aplicativo", "Escolher pacote instalado", (if (app.module != null) "Usar ícone original do módulo" else "Usar ícone original do Android"), "Restaurar padrão do launcher")) { option ->
            when (option) {
                0 -> {
                    pendingIconImage = target
                    try {
                        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), LauncherIconOverridePolicy.REQUEST_IMAGE)
                    } catch (error: Exception) {
                        pendingIconImage = null
                        Toast.makeText(this, "Seletor de imagens indisponível", Toast.LENGTH_SHORT).show()
                    }
                }
                1 -> LauncherAppNamesDialog.show(this, design, apps + LauncherModuleTiles.entries(this), "Escolher ícone original", originalIcons = true) { source ->
                    saveIconChoice(target, "app:${source.component.flattenToString()}")
                }
                2 -> choosePackIcon(target)
                3 -> saveIconChoice(target, "original")
                4 -> saveIconChoice(target, null)
            }
        }
    }

    private fun chooseAppPosition(app: LauncherApp) {
        if (!appearance.desktop || !loaded || localDrag != null || clockEdit != null) return
        val page = favorites.page()
        val slots = favorites.slots()
        val columns = if (drawer) {
            // Calculate HOME columns, not the drawer's independently configured columns.
            val bars = ViewCompat.getRootWindowInsets(root)?.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val width = root.width - (bars?.left ?: 0) - (bars?.right ?: 0) -
                2 * dp(LauncherLayoutPolicy.horizontalMargin(true, false, compact, appearance.homeHorizontalMargin)) - grid.paddingLeft - grid.paddingRight
            LauncherGridPolicy.columns(appearance.homeColumns, width, dp(maxOf(if (appearance.homeColumns == 0) 76 else 48, appearance.iconSize + 12)),
                dp(LauncherGridPolicy.homeSpacing(appearance.homeHorizontalGap, 4)))
        } else gridColumns
        val targets = LauncherWorkspaceInteraction.targets(slots, app.component, columns)
        val ui = LauncherSettingsUi(this, design)
        if (targets.isEmpty()) { ui.help("Posicionar na grade", "Não há outra posição disponível nesta página."); return }
        val options = targets.map { target ->
            val occupant = slots[target.slot]
            val label = occupant?.let { appsByComponent[it]?.let(names::label) ?: "Atalho indisponível" }
            "Linha ${target.rowFromBottom} (de baixo), coluna ${target.column} — ${label?.let { "Trocar com $it" } ?: "Vazia"}"
        }
        ui.choices("Posicionar na página ${page + 1}", options, symbol = { index -> if (slots[targets[index].slot] == null) "+" else "↔" }) { index ->
            val target = targets[index].slot
            if (favorites.page() == page && appearance.desktop && app.component in appsByComponent &&
                favorites.slots() == slots && favorites.placeAt(app.component, target)) {
                if (drawer) showDrawer(false) else filterApps()
            } else Toast.makeText(this, "A grade mudou ou o destino não está disponível. Tente novamente.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun canRequestUninstall(app: LauncherApp): Boolean {
        val target = app.component.packageName
        if (target == packageName) return false
        return runCatching {
            val flags = packageManager.getApplicationInfo(target, 0).flags
            LauncherWorkspaceInteraction.canUninstall(target, packageName,
                flags and (android.content.pm.ApplicationInfo.FLAG_SYSTEM or android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0)
        }.getOrDefault(false)
    }

    private fun requestUninstall(app: LauncherApp) {
        if (!canRequestUninstall(app)) {
            Toast.makeText(this, "Desinstalação indisponível para este aplicativo", Toast.LENGTH_SHORT).show()
            return
        }
        // Android owns confirmation and removal; do not remove shortcuts or report success here.
        launchSafely(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", app.component.packageName, null)),
            "Não foi possível abrir a desinstalação do Android")
    }

    private fun showModuleActions(entry: ModuleEntry) {
        val ui = LauncherSettingsUi(this, design)
        AlertDialog.Builder(ui.context).setTitle(entry.label)
            .setMessage("Módulo do Sentinela · ${entry.group.label}\n\n${entry.description}")
            .setPositiveButton("Abrir") { _, _ -> showDrawer(false); openCatalogEntry(entry) }
            .setNegativeButton("Fechar", null).show().also(ui::style)
    }

    private fun showAppActions(app: LauncherApp, anchor: View? = null, preview: Boolean = false) {
        clearGridPressedState()
        anchor?.let { it.isPressed = false; it.jumpDrawablesToCurrentState() }
        val pinned = favorites.contains(app.component)
        val docked = app.component in dock.components()
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        app.module?.let { entry ->
            actions.add("Abrir módulo" to { if (drawer) showDrawer(false); openCatalogEntry(entry) })
        }
        val actionPage = favorites.page()
        actions.add((if (pinned) "Remover da tela inicial" else "Fixar no início") to {
            if (favorites.page() == actionPage) {
                val ok = if (pinned) favorites.remove(app.component) else favorites.contains(app.component) || favorites.toggle(app.component)
                if (!ok) Toast.makeText(this, "Não foi possível alterar o atalho", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this, "A página mudou; abra novamente as opções do atalho", Toast.LENGTH_SHORT).show()
        })
        if (app.component != ComponentName(this, LauncherActivity::class.java)) {
            val hidden = app.component.flattenToString() in hiddenApps()
            actions.add((if (hidden) "Mostrar na gaveta" else "Ocultar da gaveta") to {
                setHidden(app.component, !hidden)
            })
        }
        actions.add((if (docked) "Remover do dock" else "Adicionar ao dock") to {
            val ok = if (docked) dock.remove(app.component) else app.component in dock.components() || dock.toggle(app.component)
            if (!ok) Toast.makeText(this, "Limite de 4 aplicativos no dock", Toast.LENGTH_SHORT).show()
        })
        actions.add("Adicionar à pasta" to { addToFolder(app) })
        if (!drawer && !organizing) actions.add("Organizar e arrastar" to { setOrganizing(true) })
        if (appearance.desktop) actions.add("Posicionar na grade" to { chooseAppPosition(app) })
        if (favorites.pageCount() > 1) {
            actions.add("Fixar em outra página" to { transferToPage(app, false) })
            if (pinned) actions.add("Mover para outra página" to { transferToPage(app, true) })
        }
        val fi = favorites.components().indexOf(app.component)
        if (fi > 0) actions.add("Favoritos: mover para antes" to { favorites.move(app.component, -1) })
        if (fi >= 0 && fi < favorites.components().lastIndex) actions.add("Favoritos: mover para depois" to { favorites.move(app.component, 1) })
        val di = dock.components().indexOf(app.component)
        if (di > 0) actions.add("Dock: mover para antes" to { dock.move(app.component, -1) })
        if (di >= 0 && di < dock.components().lastIndex) actions.add("Dock: mover para depois" to { dock.move(app.component, 1) })
        actions.add("Renomear atalho" to { renameApp(app) })
        actions.add("Personalizar ícone" to { customizeIcon(app) })
        val module = app.module
        if (module != null) {
            actions.add("Informações do módulo" to { showModuleActions(module) })
        } else {
            actions.add("Informações do aplicativo" to {
                launchSafely(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.component.packageName, null)), "Informações indisponíveis")
            })
            if (canRequestUninstall(app)) actions.add("Desinstalar aplicativo" to { requestUninstall(app) })
        }
        if (isFinishing || isDestroyed) return
        val inDock = anchor?.parent === dockRow
        val inHome = !drawer && anchor != null && grid.indexOfChild(anchor) >= 0
        val compactActions = mutableListOf<LauncherContextMenu.Action>()
        fun include(prefix: String, title: String, icon: LauncherContextMenu.Icon, refresh: Boolean = false) {
            actions.firstOrNull { it.first.startsWith(prefix) }?.let { item ->
                compactActions.add(LauncherContextMenu.Action(title, icon) {
                    item.second(); if (refresh) filterApps()
                })
            }
        }
        include("Desinstalar", "Desinstalar", LauncherContextMenu.Icon.DELETE)
        include("Informações", if (module == null) "Informações do app" else "Informações do módulo", LauncherContextMenu.Icon.INFO)
        if (app.component != ComponentName(this, LauncherActivity::class.java)) {
            val hidden = app.component.flattenToString() in hiddenApps()
            include(if (hidden) "Mostrar na gaveta" else "Ocultar da gaveta", if (hidden) "Mostrar" else "Ocultar", LauncherContextMenu.Icon.VISIBILITY, true)
        }
        val organization = actions.filterNot { (title, _) ->
            title.startsWith("Desinstalar") || title.startsWith("Informações") ||
                title.startsWith("Ocultar") || title.startsWith("Mostrar na gaveta") ||
                title == "Renomear atalho" || title == "Personalizar ícone"
        }
        compactActions.add(LauncherContextMenu.Action("Editar", LauncherContextMenu.Icon.EDIT) {
            editApp(app, organization)
        })
        if (inHome && pinned) include("Remover da tela inicial", "Remover atalho", LauncherContextMenu.Icon.REMOVE, true)
        if (inDock && docked) include("Remover do dock", "Remover atalho", LauncherContextMenu.Icon.REMOVE, true)
        appActionsPopup?.dismiss()
        fun releasePopup() {
            val publish = catalogAfterPopup
            catalogAfterPopup = null
            if (publish != null) handler.post { publish() }
        }
        val menu = LauncherContextMenu(this, design)
        val popup = android.widget.PopupWindow(this)
        appActionsPopup = popup
        if (preview) heldAppMenu = popup
        popup.setOnDismissListener {
            if (heldAppMenu === popup) heldAppMenu = null
            if (appActionsPopup === popup) { appActionsPopup = null; releasePopup() }
        }
        if (runCatching { menu.show(popup, root, anchor, compactActions, preview) }
                .onFailure { AppDiagnostics.launcherFailure("appActionsPopup", it) }.isSuccess) return
        if (heldAppMenu === popup) heldAppMenu = null
        appActionsPopup = null
        releasePopup()
        if (!preview) menu.showDialog(compactActions)
    }

    private fun editApp(app: LauncherApp, organization: List<Pair<String, () -> Unit>>) =
        showShortcutEditor(app, organization)

    private fun hiddenApps(): Set<String> = runCatching {
        homeExtras.getStringSet("hidden_apps", emptySet())?.toSet().orEmpty()
    }.getOrDefault(emptySet())

    private fun setHidden(component: ComponentName, hidden: Boolean) {
        if (component == ComponentName(this, LauncherActivity::class.java)) return
        val next = hiddenApps().toMutableSet()
        if (hidden) next.add(component.flattenToString()) else next.remove(component.flattenToString())
        homeExtras.edit().putStringSet("hidden_apps", next).apply()
    }

    private fun showHiddenApps() {
        val ui = LauncherSettingsUi(this, design)
        val candidates = appsByComponent.values.filter { it.component != ComponentName(this, LauncherActivity::class.java) }
        if (!loaded) { Toast.makeText(this, "Aguarde o carregamento dos aplicativos", Toast.LENGTH_SHORT).show(); return }
        val keys = candidates.map { it.component.flattenToString() }
        val draft = hiddenApps().toMutableSet()
        val checked = BooleanArray(keys.size) { keys[it] in draft }
        val dialog = AlertDialog.Builder(ui.context).setTitle("Aplicativos ocultos")
            .setMultiChoiceItems(candidates.map { it.label }.toTypedArray(), checked) { _, index, selected ->
                if (selected) draft.add(keys[index]) else draft.remove(keys[index])
            }
            .setPositiveButton("Salvar") { _, _ -> homeExtras.edit().putStringSet("hidden_apps", draft).apply(); filterApps() }
            .setNeutralButton("Mostrar todos") { _, _ -> homeExtras.edit().remove("hidden_apps").apply(); filterApps() }
            .setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

    private fun showDrawerSettings() {
        val effective = if (drawer && !listDrawer() && grid.height > 0) drawerRowLayout?.let {
            "Grade atual: $gridColumns × ${it.rows}. Ícones: ${(it.icon / resources.displayMetrics.density).toInt()} dp; ${it.lines} linha(s) por nome."
        } else null
        LauncherAppearanceDialog.show(this, appearance, LauncherAppearanceScope.Scope.DRAWER, drawerInfo = effective) { next ->
            if (next != appearance) { next.save(this); recreate() }
        }
    }

    private fun openPlayStore() {
        val play = apps.firstOrNull { it.component.packageName == "com.android.vending" }
        if (play != null) launchApp(play)
        else launchSafely(Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=apps")).setPackage("com.android.vending"), "Google Play Store indisponível")
    }

    private fun showHomeExtras() {
        val selected = booleanArrayOf(homeExtras.getBoolean("weather", true), homeExtras.getBoolean("search", true), homeExtras.getBoolean("charging", true))
        val ui = LauncherSettingsUi(this, design)
        val dialog = AlertDialog.Builder(ui.context).setTitle("Informações e pesquisa na HOME")
            .setMultiChoiceItems(arrayOf("Previsão do tempo (última localização consultada)", "Pesquisa e Play Store", "Indicador de carregamento no relógio"), selected) { _, index, checked -> selected[index] = checked }
            .setPositiveButton("Salvar") { _, _ ->
                homeExtras.edit().putBoolean("weather", selected[0]).putBoolean("search", selected[1]).putBoolean("charging", selected[2]).apply()
                recreate()
            }.setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

    private fun showDrawerMemory() {
        val ui = LauncherSettingsUi(this, design)
        val dialog = AlertDialog.Builder(ui.context).setTitle("Lembrar última posição da gaveta")
            .setSingleChoiceItems(arrayOf("Lembrar posição", "Sempre abrir no início"), if (rememberDrawer()) 0 else 1) { d, which ->
                if ((which == 0) != rememberDrawer()) {
                    drawerPosition.edit().putBoolean("remember", which == 0).remove("anchor").remove("index").apply()
                    if (drawer && !searchExpanded) { drawerRestorePending = true; drawerGeometryDirty = true; grid.requestLayout() }
                }
                d.dismiss()
            }.setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

    private fun restoreLauncherDefaults() {
        val ui = LauncherSettingsUi(this, design)
        val dialog = AlertDialog.Builder(ui.context).setTitle("Restaurar configurações do launcher?")
            .setMessage("Remove a organização das páginas, pastas, dock, widgets, gestos, nomes e ícones personalizados do launcher. Não altera aplicativos instalados, papel de parede do Android, viagens, câmeras, APIs, tema geral ou vínculo AL Sistemas. Faça um backup antes se quiser recuperar a organização.")
            .setPositiveButton("Restaurar") { _, _ ->
                iconEditGeneration++
                pendingIconImage = null
                finishClockEdit(false); cancelClockDrag(); cancelOrganizationDrag()
                if (organizing) setOrganizing(false)
                if (!externalWidget.restoreDefaults()) {
                    Toast.makeText(this, "Não foi possível restaurar widgets; demais ajustes preservados", Toast.LENGTH_LONG).show()
                } else {
                    drawer = false; searchExpanded = false; drawerRestorePending = false
                    val sections = LauncherBackupPolicy.sections + setOf("launcher_drawer_position", "launcher_home_extras")
                    val ok = sections.map { getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }.all { it }
                    Toast.makeText(this, if (ok) "Configurações do launcher restauradas" else "Restauração parcial; confira os ajustes", Toast.LENGTH_LONG).show()
                    recreate()
                }
            }.setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

    private fun showLauncherSettings() {
        AppDiagnostics.launcherStage("settings")
        val actions = arrayOf("Grade, margens, espaçamento e visual da HOME", "Escolher tela inicial padrão", "Abrir configurações do Android", "Abrir Sentinela", "Limpar dock", "Energia do celular", "Atualizações", "Criar pasta", "Widgets e atalhos", "Módulos do Sentinela", "AL Sistemas", "Widgets externos", "Páginas da tela inicial", "Organizar área de trabalho", "Diagnóstico do launcher padrão", "Escolher imagem de papel de parede")
        val groups = listOf(
            "Ícones e aparência" to listOf(24, 27, 25, 20), "Tela inicial" to listOf(0, 30, 12, 13, 7, 15),
            "Gaveta de aplicativos" to listOf(23, 28, 31), "Dock" to listOf(22, 17, 4), "Gestos e comportamento" to listOf(18), "Widgets" to listOf(8, 11, 16),
            "Sistema e diagnóstico" to listOf(1, 2, 14, 21), "Sentinela e integrações" to listOf(26, 3, 9, 5, 10), "Atualizações e backup" to listOf(6, 19, 29))
        fun dispatch(which: Int) {
            when (which) {
                0 -> LauncherAppearanceDialog.show(this, appearance, LauncherAppearanceScope.Scope.HOME) { next ->
                    if (next != appearance) { next.save(this); recreate() }
                }
                1 -> requestHome()
                2 -> launchSafely(Intent(Settings.ACTION_SETTINGS), "Configurações indisponíveis")
                3 -> openSentinela()
                5 -> showEnergy()
                6 -> openModule(LauncherModule.UPDATES)
                7 -> folderNameDialog()
                8 -> LauncherWidgetSettings.show(this, widgetConfig) { next ->
                    LauncherWidgetSettings.save(this, next)
                    widgetConfig = next
                    widgetStrip.render(widgetConfig, drawer)
                    lastBatteryRefresh = null
                    restartTelemetry()
                }
                9 -> showModules()
                10 -> syncCenter.show()
                11 -> { showDrawer(false); externalWidget.manage() }
                12 -> managePages()
                13 -> { showDrawer(false); setOrganizing(true) }
                14 -> showHomeDiagnostics()
                15 -> openWallpaperPicker()
                16 -> { showDrawer(false); showClockActions() }
                17 -> { showDrawer(false); chooseDockApp() }
                18 -> LauncherGestureSettings.show(this, appearance.desktop)
                19 -> openModule(LauncherModule.BACKUP)
                20 -> openModule(LauncherModule.APPEARANCE)
                21 -> openModule(LauncherModule.DIAGNOSTICS)
                22 -> LauncherAppearanceDialog.show(this, appearance, LauncherAppearanceScope.Scope.DOCK) { next ->
                    if (next != appearance) { next.save(this); recreate() }
                }
                23 -> showDrawerSettings()
                24 -> LauncherAppearanceDialog.show(this, appearance, LauncherAppearanceScope.Scope.ICONS, apps) { next ->
                    if (next != appearance) { next.save(this); recreate() }
                }
                25 -> showAppNamesSettings()
                26 -> openModule(LauncherModule.SETTINGS)
                27 -> { icons.invalidatePack(); filterApps(); Toast.makeText(this, "Pacote de ícones reaplicado", Toast.LENGTH_SHORT).show() }
                28 -> showDrawerMemory()
                29 -> restoreLauncherDefaults()
                30 -> showHomeExtras()
                31 -> showHiddenApps()
                4 -> {
                    val ui = LauncherSettingsUi(this, design)
                    val dialog = AlertDialog.Builder(ui.context).setTitle("Limpar dock?")
                        .setMessage("Remove apenas os atalhos da barra inferior. Seus aplicativos e favoritos permanecem.")
                        .setPositiveButton("Limpar") { _, _ -> dock.clear(); filterApps() }
                        .setNegativeButton("Cancelar", null).create()
                    dialog.show(); ui.style(dialog)
                }
            }
        }
        val allActions = actions.toList() + listOf("Relógio", "Adicionar ao dock", "Gestos da área de trabalho e ações ao deslizar", "Backup e restauração geral", "Tema e cores gerais", "Diagnóstico geral", "Ajustes do dock", "Layout, grade, lista, rolagem, ícones, pesquisa e transições da gaveta", "Pacote de ícones e prévia", "Personalizar nomes dos aplicativos", "Configurações gerais do Sentinela", "Reaplicar pacote de ícones", "Lembrar última posição da gaveta", "Restaurar configurações do launcher", "Pesquisa, Play Store e previsão na HOME", "Aplicativos ocultos na gaveta")
        LauncherSettingsMenu.show(this, design, groups, allActions, ::dispatch)
    }

    private data class HomeStatus(val roleHeld: Boolean?, val resolved: ComponentName?, val expected: ComponentName) {
        val isDefault: Boolean get() = resolved == expected
    }

    private fun homeStatus(): HomeStatus {
        val held = runCatching { getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_HOME) }.getOrNull()
        val resolved = runCatching {
            packageManager.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.let {
                ComponentName(it.packageName, it.name)
            }
        }.getOrNull()
        return HomeStatus(held, resolved, ComponentName(this, LauncherActivity::class.java))
    }

    private fun refreshRole() {
        val status = homeStatus()
        AppDiagnostics.homeState(status.roleHeld, status.isDefault, status.resolved != null, isTaskRoot)
        if (status.isDefault || status.roleHeld == true) homeIntentSeen = true
        role.text = if (status.isDefault) "Início padrão" else "Definir início"
        role.visibility = if (status.isDefault) View.GONE else View.VISIBLE
    }

    private fun showHomeDiagnostics() {
        val status = homeStatus()
        diagnostics.show(status.roleHeld, status.isDefault, status.resolved != null, ::openHomeSettings)
    }

    private fun requestHome() {
        AppDiagnostics.launcherStage("requestHome")
        val manager = getSystemService(RoleManager::class.java)
        if (manager == null || runCatching { !manager.isRoleAvailable(RoleManager.ROLE_HOME) || manager.isRoleHeld(RoleManager.ROLE_HOME) }.getOrDefault(true)) {
            openHomeSettings()
            return
        }
        runCatching { startActivityForResult(manager.createRequestRoleIntent(RoleManager.ROLE_HOME), 405) }
            .onFailure { openHomeSettings() }
    }

    private fun openHomeSettings() = launchSafely(Intent(Settings.ACTION_HOME_SETTINGS), "Abra os aplicativos padrão nos Ajustes do Android")
    private fun openSentinela() {
        AppDiagnostics.launcherStage("openSentinela")
        LauncherModuleRequest.clear()
        launchSafely(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), "Não foi possível abrir o Sentinela")
    }

    private fun showModules() {
        val ui = LauncherSettingsUi(this, design)
        val content = ui.column().apply { setPadding(ui.dp(12), ui.dp(6), ui.dp(12), ui.dp(6)) }
        val dialog = AlertDialog.Builder(ui.context).setTitle("Módulos do Sentinela")
            .setView(ScrollView(ui.context).apply { addView(content) })
            .setNegativeButton("Fechar", null).create()
        ModuleGroup.values().forEach { group ->
            content.addView(ui.heading(group.label))
            LauncherModuleCatalog.inGroup(group).forEach { entry ->
                ui.append(content, ui.navigationRow(entry.symbol, entry.label, entry.description) {
                    dialog.dismiss()
                    openCatalogEntry(entry)
                })
            }
        }
        dialog.show()
        ui.style(dialog)
    }

    private fun openCatalogEntry(entry: ModuleEntry) {
        when (entry) {
            is ModuleEntry.Flutter -> openModule(entry.module)
            is ModuleEntry.Native -> when (entry.module) {
                NativeModule.ENERGY -> showEnergy()
                NativeModule.AL_SYSTEMS -> syncCenter.show()
            }
        }
    }

    private fun openModule(module: LauncherModule) {
        if (module == LauncherModule.CLOCK) { showClockDashboard(); return }
        AppDiagnostics.launcherStage("openModule")
        LauncherModuleRequest.offer(module, SystemClock.elapsedRealtime())
        runCatching {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            LauncherModuleRequest.clear()
            Toast.makeText(this, "Não foi possível abrir ${module.label}", Toast.LENGTH_SHORT).show()
        }
    }
    private fun launchApp(app: LauncherApp) {
        AppDiagnostics.launcherStage("launchApp")
        trace(TraceEvent.OPEN_REQUEST)
        if (app.module != null || app.component.packageName == packageName) trace(TraceEvent.OPEN_INTERNAL)
        app.module?.let { openCatalogEntry(it); return }
        if (app.component == ComponentName(this, LauncherActivity::class.java)) showLauncherSettings()
        else if (app.component == ComponentName(this, MainActivity::class.java)) openSentinela()
        else launchExternalApp(app)
    }

    private fun launchExternalApp(app: LauncherApp) {
        if (!active || isFinishing || isDestroyed) { trace(TraceEvent.OPEN_INACTIVE); return }
        val now = SystemClock.elapsedRealtime()
        if (!externalLaunchGate.begin(app.component, now)) { trace(TraceEvent.OPEN_DUPLICATE); return }
        var dispatched = false
        try {
            LauncherApps.start(this, app)
            dispatched = true
            // A successful dispatch is not proof that the target stayed alive.
            AppDiagnostics.launcherStage("externalLaunchDispatched")
            trace(TraceEvent.OPEN_DISPATCHED)
        } catch (error: Exception) {
            trace(TraceEvent.OPEN_FAILED)
            AppDiagnostics.launcherFailure("externalLaunch", error)
            // Refresh potentially stale launcher entries, without retrying a denied launch or changing its component.
            appsDirty = true
            handler.post { if (active && !isDestroyed && !isFinishing) loadApps(force = true) }
            Toast.makeText(this, "Não foi possível abrir o aplicativo. Tente novamente.", Toast.LENGTH_SHORT).show()
        } finally {
            externalLaunchGate.complete(app.component, SystemClock.elapsedRealtime(), dispatched)
        }
    }

    private fun launchSafely(intent: Intent, message: String) {
        runCatching { startActivity(intent) }.onFailure { AppDiagnostics.launcherFailure("startActivity", it); Toast.makeText(this, message, Toast.LENGTH_SHORT).show() }
    }

    private fun refreshTelemetry(forceBattery: Boolean = false) {
        if (dashboardClockVisible()) {
            val now = Date()
            val timeText = android.text.format.DateFormat.getTimeFormat(this).format(now)
            if (clock.text.toString() != timeText) {
                clock.text = timeText
                clock.contentDescription = "$timeText; abrir central de horário, clima e bateria"
            }
            val dateText = DateFormat.getDateInstance(DateFormat.FULL, Locale("pt", "BR")).format(now)
            if (date.text.toString() != dateText) date.text = dateText
        }
        if (energyDialog == null && clockDialog == null && !batteryVisible() && !widgetStrip.energyVisible() && !desktopChargingVisible()) { lastBatteryRefresh = null; return }
        val now = SystemClock.elapsedRealtime()
        if (!forceBattery && !LauncherRefreshPolicy.due(lastBatteryRefresh, now, LauncherRefreshPolicy.BATTERY_MS)) return
        lastBatteryRefresh = now
        val snapshot = runCatching {
            if (forceBattery) BatteryReader.snapshot(this) else BatteryReader.sharedSnapshot(this)
        }.getOrNull()
        val reading = LauncherEnergyReading(snapshot)
        clockDialog?.renderBattery(reading)
        energyDialog?.render(reading, (snapshot?.get("updatedMs") as? Number)?.toLong())
        widgetStrip.renderEnergy(reading)
        val chargingText = if (desktopChargingVisible()) reading.homeChargingSummary else null
        desktopCharging.visibility = if (chargingText == null) View.GONE else View.VISIBLE
        if (chargingText != null && desktopCharging.text.toString() != chargingText) desktopCharging.text = chargingText
        if (!batteryVisible()) return
        val text = reading.homeChargingSummary?.let { "$it · Detalhes ›" } ?: "Bateria · ${reading.summary}\n${reading.estimate} · Detalhes ›"
        if (battery.text.toString() != text) battery.text = text
        val color = if ((reading.current ?: 0.0) > 0) design.green else design.text
        if (battery.currentTextColor != color) battery.setTextColor(color)
    }

    private fun showClockDashboard() {
        if (!active || clockDialog != null || isFinishing || isDestroyed) return
        val panel = LauncherClockDialog(this, design, {
            if (weatherTask != null) Toast.makeText(this, "Previsão em atualização", Toast.LENGTH_SHORT).show()
            else { refreshHomeWeather(force = true); Toast.makeText(this, "Consultando previsão; respeita o intervalo de tentativas", Toast.LENGTH_SHORT).show() }
        },
            { openModule(LauncherModule.MAPS) }, { showEnergy() }, { syncCenter.show() })
        clockDialog = panel
        lastClockWeather?.takeIf { LauncherWeatherPolicy.usable(it.updated, System.currentTimeMillis()) }?.let { panel.renderWeather(it) }
        lastClockSync?.let { panel.renderSync(it) }
        panel.dialog.setOnDismissListener {
            if (clockDialog === panel) { clockDialog = null; restartTelemetry(); scheduleHomeWeather() }
        }
        panel.show()
        lastBatteryRefresh = null
        restartTelemetry()
        scheduleHomeWeather()
    }

    private fun showEnergy() {
        if (energyDialog != null || isFinishing || isDestroyed) return
        val panel = LauncherEnergyDialog(this, design, { refreshTelemetry(forceBattery = true) }, {
            launchSafely(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS), "Configurações de energia indisponíveis")
        }, { openModule(LauncherModule.DEVICE) })
        energyDialog = panel
        panel.dialog.setOnDismissListener {
            if (energyDialog === panel) { energyDialog = null; restartTelemetry() }
        }
        panel.show()
        lastBatteryRefresh = null
        restartTelemetry()
    }

    private inner class AppsAdapter : BaseAdapter() {
        var items = emptyList<LauncherApp>()
        var drawerResults = emptyList<LauncherApp>()
        var cells = emptyList<LauncherApp?>()
        var cellComponents = emptyList<ComponentName?>()
        private val sparse: Boolean get() = appearance.desktop && !drawer
        fun logicalPosition(position: Int) = if (sparse) LauncherGridPolicy.logical(position, cells.size, gridColumns) else position
        override fun getCount() = if (sparse) LauncherGridPolicy.paddedCount(cells.size, gridColumns) else items.size
        override fun getItem(position: Int) = if (sparse) cells.getOrNull(logicalPosition(position)) else items.getOrNull(position)
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val tile = (convertView as? LinearLayout) ?: vertical().apply {
                gravity = Gravity.CENTER
                background = design.interactive(this@LauncherActivity, android.graphics.Color.TRANSPARENT, radius = 14, outlined = false)
                tag = Color.TRANSPARENT
                minimumHeight = dp(48)
                setPadding(dp(4), dp(if (compact || sparse) 3 else 6), dp(4), dp(if (compact || sparse) 3 else 6))
                addView(ImageView(this@LauncherActivity), LinearLayout.LayoutParams(dp(tileIconSize()), dp(tileIconSize())))
                addView(label("", 12f).apply { gravity = Gravity.CENTER; maxLines = 2; minLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END }, LinearLayout.LayoutParams(-1, -2))
            }
            // GridView can recycle a pressed view into a different logical cell.
            tile.isPressed = false
            tile.isSelected = false
            tile.isActivated = false
            tile.jumpDrawablesToCurrentState()
            val isList = listDrawer()
            tile.orientation = if (isList) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            tile.gravity = if (isList) Gravity.CENTER_VERTICAL else Gravity.CENTER
            tile.layoutParams = android.widget.AbsListView.LayoutParams(-1, gridRowHeight.coerceAtLeast(dp(48)))
            val plan = if (drawer && !isList) drawerRowLayout else null
            val verticalPad = plan?.padding ?: dp(if (compact || sparse) 3 else 6)
            tile.setPadding(dp(4), verticalPad, dp(4), verticalPad)
            val app = getItem(position)
            val tileColor = LauncherOpacityPolicy.homeColor(appearance.homeTileOpacity, wallpaperVisible, design.raised, app != null, drawer)
            if (tile.tag != tileColor) {
                tile.background = design.interactive(this@LauncherActivity, tileColor, radius = 14, outlined = false)
                tile.tag = tileColor
            }
            val image = tile.getChildAt(0) as ImageView
            val caption = tile.getChildAt(1) as TextView
            val renderedIcon = plan?.icon ?: dp(tileIconSize())
            image.layoutParams = LinearLayout.LayoutParams(renderedIcon, renderedIcon).apply { if (isList) marginEnd = dp(12) }
            caption.layoutParams = if (isList) LinearLayout.LayoutParams(0, -2, 1f) else LinearLayout.LayoutParams(-1, -2)
            caption.gravity = if (isList) Gravity.CENTER_VERTICAL else Gravity.CENTER
            caption.textSize = tileLabelSize().toFloat()
            caption.includeFontPadding = plan == null
            caption.minLines = if (isList) 1 else plan?.lines ?: 2
            caption.maxLines = plan?.lines ?: 2
            if (app == null) {
                tile.isPressed = false
                if (!organizing) { tile.background = null; tile.tag = null }
                // Invalidate asynchronous icon binding before recycling a tile into a vacant cell.
                icons.unbind(image)
                val logical = logicalPosition(position)
                val vacant = logical >= 0 && cellComponents.getOrNull(logical) == null
                image.setImageDrawable(null)
                image.visibility = if (organizing && logical >= 0) View.VISIBLE else View.INVISIBLE
                if (organizing) image.setImageResource(if (vacant) android.R.drawable.ic_input_add else android.R.drawable.sym_def_app_icon)
                caption.text = if (organizing && logical >= 0 && !vacant) "Indisponível" else ""
                wallpaperLabel(caption, design.muted)
                caption.visibility = if (drawer || appearance.showLabels) View.VISIBLE else View.GONE
                tile.contentDescription = if (organizing && logical >= 0) "Posição ${logical + 1}: ${if (vacant) "vazia" else "indisponível"}" else null
                tile.importantForAccessibility = if (organizing && logical >= 0) View.IMPORTANT_FOR_ACCESSIBILITY_YES else View.IMPORTANT_FOR_ACCESSIBILITY_NO
                return tile
            }
            image.visibility = View.VISIBLE
            tile.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
            val module = app.module
            icons.bind(image, app.component, renderedIcon)
            (tile.getChildAt(1) as TextView).apply {
                text = app.label
                wallpaperLabel(this, design.text)
                visibility = if (drawer || appearance.showLabels) View.VISIBLE else View.GONE
            }
            tile.contentDescription = app.label
            if (module != null) tile.contentDescription = "${app.label}, módulo do Sentinela"
            return tile
        }
    }
}
