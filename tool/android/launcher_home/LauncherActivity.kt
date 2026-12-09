package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.launcher.LauncherDragController.Area
import alsistemas.uaisentinela.launcher.LauncherDragController.LocalDrag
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
    private lateinit var drawerTools: LinearLayout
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
        clockDialog?.renderWeatherBusy(true)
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
                        clockDialog?.renderWeatherBusy(false)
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
    private lateinit var drawerSettingsButton: android.widget.ImageButton
    private lateinit var clearSearch: android.widget.ImageButton
    private lateinit var drawerBack: android.widget.ImageButton
    private lateinit var drawerSearchButton: android.widget.ImageButton
    private var searchExpanded = false
    private lateinit var drawerIndex: Button
    private val drawerController = LauncherDrawerController<LauncherApp>(
        { it.label }, LauncherModuleTiles::searchTerms, { it.component.flattenToString() },
        { it.component.packageName }, { it.firstInstalledAt })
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
    private lateinit var adapter: LauncherAppsAdapter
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
    private val clockRenderer = LauncherClockRenderer()
    private val iconEditor by lazy {
        LauncherIconEditor(this, handler, worker, { design }, { apps }, { names.label(it) },
            { dp(appearance.drawerIconSize) }, { backupRevision }) { icons.clear(); filterApps() }
    }
    private lateinit var names: LauncherNames
    private lateinit var externalWidget: LauncherExternalWidget
    private lateinit var widgetStrip: LauncherWidgetStrip
    private lateinit var widgetConfig: LauncherWidgetConfig
    private lateinit var folders: LauncherFolders
    private val folderPreferences by lazy { LauncherFolderPreferences(this) }
    private val folderDialogs by lazy {
        LauncherFolderDialogs(this, folders, { design }, { appsByComponent }, { appearance.folderOpacity },
            { localDrag == null && loaded }, { names.label(it) }, { filterApps() },
            { launchApp(it, "home_folder") }, { app, id -> showAppActions(app, folderId = id) })
    }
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
    private val dragController = LauncherDragController()
    private var localDrag: LocalDrag?
        get() = dragController.current
        set(value) { dragController.current = value }
    private val workspaceFolderHover get() = dragController.folderHover
    private data class PendingAppPress(val app: LauncherApp, val tile: View, val drawer: Boolean, val page: Int, val x: Float, val y: Float, val area: Area = if (drawer) Area.DRAWER else Area.FAVORITES, val position: Int = (tile as? LauncherGridTile)?.boundPosition ?: -1)
    private var gridPressPoint: Pair<Float, Float>? = null
    private var gridPressMoved = false
    private var gridScrollState = android.widget.AbsListView.OnScrollListener.SCROLL_STATE_IDLE
    private val touchController = LauncherTouchController()
    private val traceTouchSurface get() = touchController.surface
    private var pendingAppPress: PendingAppPress? = null
    private val surfaceGestures by lazy { LauncherSurfaceGestures(this, ::dp) }
    private val contextPopup by lazy { LauncherContextPopup(this, handler) }
    private val appActionsPopup get() = contextPopup.appActionsPopup
    private val iconGesture = LauncherIconGesture<PendingAppPress>()
    private val fallbackPress: PendingAppPress? get() = iconGesture.holdTarget
    private val fallbackHold = Runnable {
        val original = fallbackPress
        val press = original?.let { refreshAppPress(it, it.x, it.y) }
        if (original != null && press == null) trace(TraceEvent.PRESS_TARGET_LOST)
        if (press != null && pendingAppPress == null && validAppPress(press)) {
            trace(TraceEvent.FALLBACK_HOLD)
            queueAppPress(press.tile, press.app)
        }
    }
    private val appPressMenu = Runnable {
        val original = pendingAppPress
        val press = original?.let { if (validAppPress(it)) it else refreshAppPress(it, it.x, it.y) }
        if (press != null && validAppPress(press)) {
            pendingAppPress = press
            // Keep the original pointer stream alive in the Activity. The preview is
            // non-touchable, so a later move can still become a local drag.
            gestureStart = null
            cancelGridTouch()
            trace(TraceEvent.MENU_PREVIEW)
            showAppActions(press.app, press.tile, preview = true)
        } else {
            if (original != null) trace(TraceEvent.PRESS_TARGET_LOST)
            clearAppPress()
        }
    }
    private val physicalPress by lazy {
        LauncherPhysicalPressRouter(this, iconGesture, { handler.removeCallbacks(fallbackHold) },
            { press, x, y -> refreshAppPress(press, x, y) }, { trace(it) },
            { clearAppPress(); gestureStart = null },
            { resolved ->
                trace(TraceEvent.TAP_ROUTED)
                if (resolved.area == Area.DOCK) {
                    trace(TraceEvent.DOCK_CLICK, TraceSurface.DOCK)
                    if (organizing) showAppActions(resolved.app, resolved.tile) else launchApp(resolved.app, "dock")
                } else {
                    trace(TraceEvent.GRID_CLICK_APP, gridTraceSurface())
                    activateGridApp(resolved.app, resolved.tile)
                }
            }, { queueAppPress(it.tile, it.app) })
    }
    private var workspaceRefreshPending = false
    private var gestureStart: Pair<Float, Float>?
        get() = touchController.swipe.start
        set(value) { touchController.swipe.start = value }
    private val swipeRouter by lazy {
        LauncherSwipeRouter(this, touchController, ::dp, { grid }, { adapter.count }, ::horizontalDrawer,
            ::dispatchNativeTouch, { trace(it) }, ::clearAppPress, ::performHomeAction)
    }
    private var verticalLoopEdge: Int
        get() = swipeRouter.verticalLoopEdge
        set(value) { swipeRouter.verticalLoopEdge = value }
    private var gestureConsumed: Boolean
        get() = swipeRouter.gestureConsumed
        set(value) { swipeRouter.gestureConsumed = value }
    private var gestureStartedAt: Long
        get() = touchController.swipe.startedAt
        set(value) { touchController.swipe.startedAt = value }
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
        LauncherGridMotion.reset(grid)
    }

    /** Animate only the newly rendered grid, never the window, widget host or wallpaper. */
    private fun animateDrawerContent(pageChange: Boolean = false) {
        resetDrawerMotion()
        val plan = LauncherGridPolicy.drawerMotion(appearance.drawerTransition, drawer, pageChange,
            active && grid.isShown && grid.isAttachedToWindow && localDrag == null && !organizing &&
                (drawer || !externalWidget.hasVisibleWidgets()),
            android.animation.ValueAnimator.areAnimatorsEnabled()) ?: return
        LauncherGridMotion.drawer(grid, plan.alpha, plan.offsetDp * resources.displayMetrics.density, plan.scale, plan.durationMs)
    }
    private fun animatePageContent(style: String, direction: Int) {
        resetDrawerMotion()
        val plan = LauncherGridPolicy.pageMotion(style, direction,
            active && grid.isShown && grid.isAttachedToWindow && localDrag == null && !organizing &&
                clockEdit == null && clockDrag == null && (drawer || !externalWidget.hasVisibleWidgets()),
            android.animation.ValueAnimator.areAnimatorsEnabled()) ?: return
        LauncherGridMotion.page(grid, plan.alpha, dp(plan.offsetDp).toFloat(), plan.scale, plan.durationMs)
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
        iconEditor.restoreState(savedInstanceState)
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
        drawerController.clearCache()
        AppDiagnostics.launcherStage("iconCacheSuspended")
        super.onStop()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (iconEditor.onResult(requestCode, resultCode, data)) return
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
        if (loaded && !drawer && !favorites.sentinelaMigrationDone()) grid.post { migrateSentinelaFolder() }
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
        contextPopup.close()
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
        contextPopup.close()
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
        drawerController.clearCache()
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
        iconEditor.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeIntentSeen = true
            AppDiagnostics.launcherStage("homeIntent")
            LauncherModuleRequest.peek(SystemClock.elapsedRealtime())?.let { request ->
                request["token"]?.let { token ->
                    if (LauncherModuleRequest.cancel(token)) AppDiagnostics.event("launcher-module", "abandoned id=$token target=${request["id"]}")
                }
            }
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
            else if (child is android.widget.ImageButton) child.setColorFilter(if (visible) Color.WHITE else design.text)
        }
        drawerBack.setColorFilter(if (visible) Color.WHITE else design.text)
        drawerSearchButton.setColorFilter(if (visible) Color.WHITE else design.text)
        wallpaperLabel(drawerIndex, design.text)
        drawerSettingsButton.setColorFilter(if (visible) Color.WHITE else design.text)
        dockPanel.background = if (!appearance.dockBackground) null else if (appearance.dockOpacity == 0) null else if (visible && appearance.dockOpacity == LauncherOpacityPolicy.AUTO)
            design.shape(this, LauncherWallpaperPolicy.dockColor(), radius = 24, outlined = false)
        else design.shape(this, LauncherOpacityPolicy.dockColor(appearance.dockOpacity, visible, design.surface), radius = 24,
            outlined = !appearance.desktop && appearance.dockOpacity == LauncherOpacityPolicy.AUTO)
    }

    private fun openWallpaperPicker() {
        launchSafely(Intent(Intent.ACTION_SET_WALLPAPER), "Seletor de papel de parede indisponível. Use as configurações do Android.")
    }

    private fun buildContent(query: String) {
        val shell = LauncherWindowLayout.build(this, { design }, { appearance }, { drawer }, { compact }, ::handleDirectDrop)
        root = shell.root
        controls = shell.controls
        val landscape = shell.landscape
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
        homeSearchBar = LauncherHomeSearchBar.build(this, design, wallpaperVisible,
            homeExtras.getBoolean("search", true), ::button, {
                homeRecentSearch = true
                showDrawer(true); setDrawerSearch(true)
            }, ::openPlayStore)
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
        clearSearch = LauncherHeaderIcons.button(this, design, LauncherHeaderIcons.Kind.CLOSE, "Fechar pesquisa e limpar filtro") { setDrawerSearch(false) }
        searchRow.addView(clearSearch, LinearLayout.LayoutParams(dp(48), dp(48)))
        sectionTitle = label("Favoritos", 15f, design.muted, true)
        sectionRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        sectionRow.addView(sectionTitle, LinearLayout.LayoutParams(0, -2, 1f))
        drawerBack = LauncherHeaderIcons.button(this, design, LauncherHeaderIcons.Kind.BACK, "Voltar à tela inicial") { showDrawer(false) }
        organizeButton = button("Organizar") { setOrganizing(!organizing) }
        sectionRow.addView(organizeButton, LinearLayout.LayoutParams(-2, -2))
        drawerTools = LinearLayout(this).apply { gravity = Gravity.END or Gravity.CENTER_VERTICAL }
        sectionRow.addView(drawerTools, LinearLayout.LayoutParams(-2, -2))
        drawerTools.addView(drawerBack, LinearLayout.LayoutParams(dp(48), dp(48)))
        drawerSearchButton = android.widget.ImageButton(this).apply {
            setImageDrawable(LauncherHeaderIcons.drawable(this@LauncherActivity, LauncherHeaderIcons.Kind.SEARCH, design.text))
            setColorFilter(design.text)
            background = design.interactive(this@LauncherActivity, Color.TRANSPARENT, outlined = false)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(12), dp(12), dp(12), dp(12))
            contentDescription = "Buscar aplicativos"
            setOnClickListener { setDrawerSearch(!searchExpanded) }
        }
        drawerTools.addView(drawerSearchButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        drawerIndex = desktopButton("A–Z", "Índice alfabético de aplicativos") { showDrawerIndex() }.apply { textSize = 13f }
        drawerTools.addView(drawerIndex, LinearLayout.LayoutParams(dp(56), dp(48)))
        drawerSettingsButton = LauncherHeaderIcons.button(this, design, LauncherHeaderIcons.Kind.SETTINGS, "Configurações da gaveta") { showDrawerSettings() }.apply {
            setOnLongClickListener { folderPreferences.showDrawer(this@LauncherActivity, design) { filterApps() }; true }
        }
        drawerTools.addView(drawerSettingsButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        add(sectionRow, 2)
        add(searchRow)
        empty = label("Carregando aplicativos…", 14f, design.muted)
        add(empty, 6)
        adapter = LauncherAppsAdapter(this, icons, workspaceFolderHover,
            { appearance.desktop && !drawer }, { gridColumns },
            { LauncherAppsAdapter.RenderState(design, appearance, drawer, compact, wallpaperVisible,
                organizing, gridRowHeight, drawerRowLayout, appsByComponent,
                tileIconSize(), tileLabelSize(), listDrawer()) }, ::wallpaperLabel)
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
                override fun onScroll(view: android.widget.AbsListView?, first: Int, visible: Int, total: Int) { externalWidget.onGridScrolled() }
            })
            setOnItemClickListener { _, tile, position, _ ->
                val folder = this@LauncherActivity.adapter.boundFolder(grid, tile, position)
                if (folder != null && !iconGesture.ownsStream) {
                    if (drawer) openDrawerFolder(folder.id)
                    else if (organizing) manageFolder(folder.id) else openFolder(folder.id)
                    return@setOnItemClickListener
                }
                val app = LauncherGridHit.boundAppAt(grid, tile, position, this@LauncherActivity.adapter::getItem)
                trace(if (app != null) TraceEvent.GRID_CLICK_APP else TraceEvent.GRID_CLICK_EMPTY, gridTraceSurface())
                if (app != null) {
                    // Physical icon taps are owned by routeTouchEvent; native callbacks remain for accessibility/keyboard.
                    if (!iconGesture.ownsStream) activateGridApp(app, grid.getChildAt(position - grid.firstVisiblePosition))
                } else if (organizing && appearance.desktop && !drawer && !iconGesture.ownsStream) chooseCellApp(this@LauncherActivity.adapter.logicalPosition(position))
            }
            setOnItemLongClickListener { _, tile, position, _ ->
                if (iconGesture.ownsStream) return@setOnItemLongClickListener true
                trace(TraceEvent.GRID_LONG_CLICK, gridTraceSurface())
                this@LauncherActivity.adapter.boundFolder(grid, tile, position)?.let {
                    trace(TraceEvent.GRID_LONG_FOLDER, gridTraceSurface())
                    if (drawer) {
                        if (it.id == LauncherDrawerFolderPolicy.SENTINELA_ID) openDrawerFolder(it.id) else manageFolder(it.id)
                    } else manageFolder(it.id)
                    return@setOnItemLongClickListener true
                }
                LauncherGridHit.boundAppAt(grid, tile, position, this@LauncherActivity.adapter::getItem)?.let {
                    trace(TraceEvent.GRID_LONG_APP, gridTraceSurface())
                    if (drawer && appearance.desktop && getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled != true) queueAppPress(tile, it)
                    else if (appearance.desktop && !drawer && loaded &&
                        getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled != true) {
                        queueAppPress(tile, it)
                    } else if (organizing && !drawer && !appearance.desktop) beginOrganizationDrag(tile, it, Area.FAVORITES)
                    else showAppActions(it, tile)
                } ?: run {
                    val bound = tile as? LauncherGridTile
                    val emptyCell = bound != null && bound.boundPosition == position &&
                        grid.getChildAt(position - grid.firstVisiblePosition) === tile &&
                        bound.boundComponent == null && bound.boundFolderId == null &&
                        this@LauncherActivity.adapter.getItem(position) == null
                    trace(if (emptyCell) TraceEvent.GRID_LONG_EMPTY else TraceEvent.GRID_LONG_UNBOUND, gridTraceSurface())
                    clearGridPressedState()
                    if (emptyCell && appearance.desktop && !drawer && !organizing) showDesktopActions()
                }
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
        val clockViews = clockRenderer.build(this, design, homeExtras.getBoolean("weather", true),
            { openModule(LauncherModule.CLOCK) }, ::beginClockDrag)
        desktopClock = clockViews.clock
        desktopWeather = clockViews.weather
        desktopCharging = clockViews.charging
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
        grid.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            if (loaded && !drawer && !favorites.sentinelaMigrationDone()) grid.post { migrateSentinelaFolder() }
        }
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
            val result = LauncherAppCatalogLoader.query(applicationContext, seedDock)
            fun publish() {
                if (!active || ticket != generation || isDestroyed) return
                // Keep the anchor attached while the edit menu is visible.
                if (contextPopup.deferCatalog { publish() }) return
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
            trimLauncherCaches(level, LauncherMemoryPolicy.clearQueryCache(active, level))
            // Displayed bitmaps stay valid; in-flight loads respect the reduced budget.
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        AppDiagnostics.launcherStage("launcherLowMemory")
        trimLauncherCaches(LauncherMemoryPolicy.RUNNING_CRITICAL, clearQuery = true)
    }

    private fun trimLauncherCaches(level: Int, clearQuery: Boolean) {
        warmPressured = true
        if (::icons.isInitialized) {
            scheduleDrawerWarm()
            icons.trim(level)
        }
        if (::externalWidget.isInitialized) externalWidget.trimPreviews(level)
        if (clearQuery) drawerController.clearCache()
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
        val stackedDrawer = drawer && (resources.configuration.screenWidthDp < 440 || resources.configuration.fontScale > 1.15f)
        drawerTools.visibility = if (drawer) View.VISIBLE else View.GONE
        sectionRow.orientation = if (stackedDrawer) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        sectionTitle.layoutParams = if (stackedDrawer) LinearLayout.LayoutParams(-1, -2) else LinearLayout.LayoutParams(0, -2, 1f)
        drawerTools.layoutParams = LinearLayout.LayoutParams(if (stackedDrawer) -1 else -2, -2)
        sectionTitle.maxLines = if (drawer) (if (stackedDrawer) 2 else 1) else Int.MAX_VALUE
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
        val results = drawerController.results(query, hiddenApps(), homeRecentSearch && searchExpanded && query.isBlank(),
            horizontalDrawer(), drawerPage, drawerPageSize) { visible ->
            LauncherDrawerFolders.project(visible, packageName, folders.all(), folderPreferences.foldersFirst())
        }
        drawerPage = results.pageIndex
        val filtered = results.filtered
        adapter.submitDrawer(filtered, results.page)
        clearSearch.isEnabled = true // Closing an empty search must also be possible.
        drawerIndex.isEnabled = adapter.items.isNotEmpty()
        sectionTitle.text = if (!loaded) "Aplicativos" else if (results.showingRecent) "Últimos instalados" else "${filtered.size} ${if (filtered.size == 1) "item" else "itens"}"
        empty.visibility = if (adapter.items.isEmpty()) View.VISIBLE else View.GONE
        empty.text = when {
            !loaded -> "Carregando aplicativos…"
            query.isBlank() -> "Nenhum aplicativo disponível"
            else -> "Nenhum resultado"
        }
    }

    private fun openDrawerFolder(id: String) {
        val hidden = hiddenApps()
        val visible = appsByComponent.values.filterNot { it.component.flattenToString() in hidden }
        val folder = if (id == LauncherDrawerFolderPolicy.SENTINELA_ID) sentinelaHomeFolder()
            else LauncherDrawerFolders.project(visible, packageName, folders.all()).firstOrNull { it.folder?.id == id }?.folder ?: return
        LauncherDrawerFolders.open(this, design, folder, appsByComponent, appearance.folderOpacity, folderPreferences,
            if (id == LauncherDrawerFolderPolicy.SENTINELA_ID) null else ({ manageFolder(id) }), { openDrawerFolder(id) },
            { app ->
                val origin = if (drawer) "drawer_folder" else "home_folder"
                if (drawer) showDrawer(false)
                launchApp(app, origin)
            },
            { app -> showAppActions(app, folderId = id.takeUnless { it == LauncherDrawerFolderPolicy.SENTINELA_ID }) })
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
            val builtIn = sentinelaHomeFolder()
            val marker = folders.marker(builtIn.id)
            val homeItems = favorites.components().mapNotNull { key ->
                if (key == marker) LauncherApp(marker, builtIn.name, folder = builtIn) else appsByComponent[key]
            }
            adapter.submitWorkspace(homeItems,
                if (appearance.desktop) favorites.slots() else emptyList(), appsByComponent,
                folders.all().associateBy { folders.marker(it.id) } + (marker to builtIn))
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
        if (!drawer && loaded && !favorites.sentinelaMigrationDone()) grid.post { migrateSentinelaFolder() }
    }

    private fun sentinelaHomeFolder() = LauncherSentinelaHome.folder(appsByComponent, packageName, hiddenApps(), folders.all())

    private fun migrateSentinelaFolder() {
        if (!active || drawer || organizing || localDrag != null || clockEdit != null || clockDrag != null ||
            gridPressPoint != null || pendingAppPress != null || appActionsPopup != null || !loaded ||
            grid.width <= 0 || grid.height <= 0 || favorites.sentinelaMigrationDone()) return
        if (LauncherSentinelaHome.migrate(favorites, folders, externalWidget, appsByComponent,
            appearance.desktop, names, grid, adapter, clockSurface, gridColumns)) filterApps()
    }

    private fun renderDesktopClock() {
        val config = clockEdit ?: names.clockConfig()
        val style = names.clockStyle()
        clockSurface.configure(config, style.date != "hidden")
        clockRenderer.render(desktopClock, config, style, design, clockEdit != null, ::wallpaperLabel)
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

    private fun clockPlacementAvailable(config: LauncherClockConfig): Boolean {
        if (!::grid.isInitialized || drawer || favorites.page() != 0 || !appearance.desktop) return true
        val candidate = clockSurface.clockBounds(config, names.clockStyle().date != "hidden")
        if (candidate.width <= 0 || candidate.height <= 0) return true
        val occupied = (0 until grid.childCount).mapNotNull { i ->
            val slot = adapter.logicalPosition(grid.firstVisiblePosition + i)
            grid.getChildAt(i).takeIf { adapter.cellComponents.getOrNull(slot) != null }
        }
        val widgets = clockSurface.widgets as? android.view.ViewGroup
        val visibleWidgets = if (widgets == null) emptyList() else (0 until widgets.childCount).map { widgets.getChildAt(it) }
        return LauncherClockPlacement.available(clockSurface, candidate, occupied + visibleWidgets)
    }

    private fun saveClockPlacement(config: LauncherClockConfig): Boolean {
        if (!clockPlacementAvailable(config)) {
            Toast.makeText(this, "Escolha uma área livre para o relógio.", Toast.LENGTH_SHORT).show()
            return false
        }
        names.setClockConfig(config)
        return true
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
        desktopClock.background = clockEditBackground; clockEditBackground = null; clockRenderer.invalidateFrame()
        if (save) saveClockPlacement(LauncherClockPolicy.normalize(draft.x, draft.y, draft.size))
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
                if (!saveClockPlacement(clockSurface.drop(event.x, event.y))) return false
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
            ui.help("Relógio", "Ajuste a posição na prévia, arraste com um dedo ou use dois dedos para redimensionar. Na HOME, escolha Editar diretamente na HOME para mover ou redimensionar e confirme em Salvar. O toque prolongado continua permitindo mover. A grade permanece fixa; escolha um espaço livre para o relógio.")
        })
        dialog.show(); ui.style(dialog)
    }

    private fun clockEditors() = LauncherClockEditors(this, design, names, clockSurface.width, clockSurface.height,
        ::saveClockPlacement, ::renderDesktopClock) {
        if (!drawer) selectPage(0)
        renderDesktopClock()
    }

    private fun showClockStyleEditor() = clockEditors().showClockStyleEditor()
    private fun showClockEditor() = clockEditors().showClockEditor()

    private fun renderDesktopEmpty() {
        val show = appearance.desktop && !drawer && !organizing && adapter.items.isEmpty() && adapter.cellFolders.none { it != null } && !externalWidget.hasVisibleWidgets()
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
        LauncherHomePages.render(pageBar, pageIndicator, previousPage, nextPage, clockSurface,
            appearance, drawer, organizing, favorites.pageCount(), favorites.page(), favorites.loopPages(), localDrag != null)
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
    private fun installPageGesture(view: View) = surfaceGestures.installPageGesture(view, ::stepPage)

    private val pageDialogs by lazy {
        LauncherPageDialogs(this, favorites, { design }, { appsByComponent },
            { localDrag != null || clockDrag != null }, { drawer }, ::showDrawer,
            ::filterApps, ::selectGridStart, ::renderPages, ::selectPage)
    }
    private fun managePages() = pageDialogs.managePages()
    private fun transferToPage(app: LauncherApp, move: Boolean) = pageDialogs.transferToPage(app, move)

    /** Deliberate vertical gestures on dedicated surfaces; taps remain accessible. */
    /** Observe only the desktop grid. Cancel its touch stream before executing a swipe. */
    private fun clearAppPress() {
        val owned = iconGesture.ownsStream
        finishAppPressStream()
        if (owned && ::grid.isInitialized) cancelGridTouch()
    }

    private fun finishAppPressStream() {
        handler.removeCallbacks(fallbackHold)
        iconGesture.clear()
        handler.removeCallbacks(appPressMenu)
        gridPressPoint = null
        gridPressMoved = false
        pendingAppPress = null
        contextPopup.dismissPreview()
    }

    private fun queueAppPress(tile: View, app: LauncherApp) {
        handler.removeCallbacks(fallbackHold)
        if (pendingAppPress?.app?.component == app.component) return
        val point = gridPressPoint
        if (gridPressMoved) trace(TraceEvent.PRESS_REJECTED)
        if (gridPressMoved) return
        iconGesture.markHeld()
        gestureStart = null
        if (point == null || !loaded) {
            trace(TraceEvent.PRESS_DIRECT_MENU)
            showAppActions(app, tile); return
        }
        pendingAppPress = PendingAppPress(app, tile, drawer, favorites.page(), point.first, point.second,
            if (tile.parent === dockRow) Area.DOCK else if (drawer) Area.DRAWER else Area.FAVORITES)
        handler.removeCallbacks(appPressMenu)
        handler.postDelayed(appPressMenu, LauncherWorkspaceInteraction.MENU_GRACE_MS)
    }

    private fun activateGridApp(app: LauncherApp, tile: View?) {
        if (organizing) showAppActions(app, tile) else {
            val origin = if (drawer) "drawer" else "home"
            if (drawer) showDrawer(false)
            launchApp(app, origin)
        }
    }

    private fun gridIconAt(x: Int, y: Int): Pair<LauncherApp, View>? {
        if (!::grid.isInitialized || !grid.isShown || !loaded) return null
        val point = LauncherDropGeometry.fromScreen(x.toFloat(), y.toFloat())
        fun hit(view: View) = point.hits(view)
        if (!hit(grid)) return null
        if (!drawer && workspaceOverlayAt(point, includeEmpty = true)) return null
        return LauncherGridHit.find(grid, point, adapter::getItem)
    }

    private fun workspaceOverlayAt(point: LauncherDropGeometry, includeEmpty: Boolean = false): Boolean {
        return LauncherTouchTargets.overlay(point, desktopClock, desktopEmpty.takeIf { includeEmpty },
            clockSurface.widgets as? android.view.ViewGroup)
    }

    private fun dockIconAt(x: Int, y: Int): Pair<LauncherApp, View>? {
        if (!::dockRow.isInitialized || !dockRow.isShown || drawer || !loaded) return null
        val point = LauncherDropGeometry.fromScreen(x.toFloat(), y.toFloat())
        return LauncherTouchTargets.dock(point, dockRow, appsByComponent)
    }

    private fun iconAt(x: Int, y: Int) = dockIconAt(x, y) ?: gridIconAt(x, y)

    private fun pressContextValid(press: PendingAppPress): Boolean =
        active && loaded && !isDestroyed && press.drawer == drawer && press.page == favorites.page() &&
            press.app.component in appsByComponent && localDrag == null

    private fun validAppPress(press: PendingAppPress): Boolean =
        pressContextValid(press) && press.tile.isAttachedToWindow && press.tile.isShown &&
            (if (press.area == Area.DOCK) {
                !drawer && press.tile.parent === dockRow && press.tile.tag == press.app.component && press.app.component in dock.components()
            } else grid.isShown && LauncherGridHit.matchesPress(grid, press.tile, press.position, press.app.component, adapter::getItem))

    /** Physical DOWN owns its component/slot; coordinates classify motion, not a second app selection. */
    private fun refreshAppPress(press: PendingAppPress, x: Float, y: Float): PendingAppPress? {
        if (!pressContextValid(press)) { trace(TraceEvent.PRESS_CONTEXT_INVALID); return null }
        if (validAppPress(press)) {
            // The old coordinate lookup is now diagnostic only, never a veto of a valid anchor.
            val hit = iconAt(x.toInt(), y.toInt())
            if (hit == null || hit.first.component != press.app.component || hit.second !== press.tile) trace(TraceEvent.PRESS_ANCHOR_REUSED)
            return press
        }
        val hit = if (press.area == Area.DOCK) dockIconAt(x.toInt(), y.toInt()) else
            LauncherGridHit.resolvePress(grid, press.position, press.app.component, adapter::getItem)
        if (hit == null || hit.first.component != press.app.component) {
            trace(if (press.area == Area.DOCK) TraceEvent.PRESS_DOCK_INVALID else TraceEvent.PRESS_SLOT_INVALID)
            return null
        }
        val resolved = press.copy(app = hit.first, tile = hit.second).takeIf(::validAppPress)
        trace(if (resolved != null) TraceEvent.PRESS_ANCHOR_REBOUND else TraceEvent.PRESS_BINDING_INVALID)
        return resolved
    }

    private fun cancelGridTouch() {
        val now = SystemClock.uptimeMillis()
        val cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
        try { super.dispatchTouchEvent(cancel) } finally { cancel.recycle() }
        clearGridPressedState()
    }

    private fun clearGridPressedState() {
        if (::grid.isInitialized) LauncherPressedState.clear(grid)
        if (::dockRow.isInitialized) LauncherPressedState.clear(dockRow)
    }

    private fun gridTraceSurface() = if (drawer) TraceSurface.DRAWER else TraceSurface.HOME

    private fun trace(event: TraceEvent, surface: TraceSurface = traceTouchSurface ?: TraceSurface.NONE) =
        LauncherInteractionTrace.record(event, surface)

    private fun finishTraceTouch(event: TraceEvent) = touchController.finishTraceTouch(event)

    private fun observeInteraction(event: MotionEvent) = touchController.observeInteraction(event,
        surfaceAt = { point ->
            if (::dockRow.isInitialized && point.hits(dockRow)) TraceSurface.DOCK
            else if (::grid.isInitialized && point.hits(grid)) gridTraceSurface()
            else null
        },
        hasApp = { surface, x, y ->
            if (surface == TraceSurface.DOCK) dockIconAt(x, y) != null else gridIconAt(x, y) != null
        })

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN && localDrag == null) resetDrawerMotion()
        observeInteraction(event)
        return touchController.dispatch(event, ::routeTouchEvent, ::finishPhysicalTouch)
    }

    private fun finishPhysicalTouch() {
        finishAppPressStream()
        gestureStart = null
        gestureConsumed = false
        verticalLoopEdge = 0
        clockEditTouch = false
        if (loaded && !drawer && !favorites.sentinelaMigrationDone()) grid.post { migrateSentinelaFolder() }
    }

    private fun routeTouchEvent(event: MotionEvent): Boolean {
        if (clockEdit != null) {
            if (event.actionMasked == MotionEvent.ACTION_DOWN && traceTouchSurface != null) trace(TraceEvent.CLOCK_EDIT)
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                clockEditTouch = LauncherDropGeometry.fromScreen(event.rawX, event.rawY).hits(clockSurface)
            }
            if (clockEditTouch) super.dispatchTouchEvent(event)
            return true // Do not launch apps or route workspace swipes during direct editing.
        }
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            clearAppPress()
            if (::grid.isInitialized && localDrag == null) {
                val x = event.rawX.toInt(); val y = event.rawY.toInt()
                val point = LauncherDropGeometry.fromScreen(event.rawX, event.rawY)
                if ((point.hits(grid) && (drawer || !workspaceOverlayAt(point, includeEmpty = true))) ||
                    (::dockRow.isInitialized && point.hits(dockRow))) {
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
                !organizing && localDrag == null &&
                getSystemService(android.view.accessibility.AccessibilityManager::class.java)?.isTouchExplorationEnabled != true) {
                if (LauncherDropGeometry.fromScreen(event.rawX, event.rawY).hits(grid) &&
                    (drawer || !workspaceOverlayAt(LauncherDropGeometry.fromScreen(event.rawX, event.rawY)))) {
                    gestureStart = event.rawX to event.rawY
                    gestureStartedAt = event.eventTime
                }
            }
        }
        if (pendingAppPress == null && physicalPress.route(event, !drawer)) return true
        pendingAppPress?.let { original ->
            val press = if (validAppPress(original)) original else refreshAppPress(original, original.x, original.y) ?: original
            val valid = validAppPress(press)
            if (valid) pendingAppPress = press
            if (!valid) trace(TraceEvent.PRESS_TARGET_LOST)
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
            if (LauncherGesturePolicy.movedBeyondSlop(event.rawX - point.first, event.rawY - point.second,
                    LauncherGesturePolicy.iconSlop(ViewConfiguration.get(this).scaledTouchSlop.toFloat(), !drawer && iconGesture.ownsStream))) {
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
        swipeRouter.route(event, drawer, organizing, localDrag != null)?.let { return it }
        if (event.actionMasked == MotionEvent.ACTION_UP && iconGesture.ownsStream &&
            (traceTouchSurface == TraceSurface.DOCK || gridScrollState == android.widget.AbsListView.OnScrollListener.SCROLL_STATE_IDLE)) {
            val moved = iconGesture.wasMoved
            clearAppPress()
            trace(if (moved) TraceEvent.TAP_REJECTED_MOVEMENT else TraceEvent.TAP_REJECTED_OTHER)
            trace(TraceEvent.TAP_REJECTED)
            return true
        }
        return super.dispatchTouchEvent(event)
    }

    private fun dispatchNativeTouch(event: MotionEvent): Boolean = super.dispatchTouchEvent(event)

    private fun performHomeAction(action: HomeAction) {
        when (action) {
            HomeAction.DRAWER -> showDrawer(true)
            HomeAction.NEXT -> stepPage(1)
            HomeAction.PREVIOUS -> stepPage(-1)
            HomeAction.SETTINGS -> showLauncherSettings()
            HomeAction.MODULES -> showModules()
            HomeAction.ENERGY -> showEnergy()
            HomeAction.NONE -> Unit
        }
    }

    private fun installDrawerGesture(view: View) = surfaceGestures.installDrawerGesture(view, { drawer }, ::showDrawer)

    private fun renderDock() {
        if (!::dockRow.isInitialized || drawer || !appearance.showDock) return
        LauncherDockRenderer.render(this, dockRow, dock.components(), appsByComponent, appearance,
            design, organizing, icons, DOCK_DRAWER_TAG, ::wallpaperLabel, { iconGesture.ownsStream },
            { showDrawer(true) }, ::installDrawerGesture,
            { app, tile ->
                trace(TraceEvent.DOCK_CLICK, TraceSurface.DOCK)
                if (organizing) showAppActions(app, tile) else launchApp(app, "dock")
            }, { app, tile ->
                if (organizing) beginOrganizationDrag(tile, app, Area.DOCK) else showAppActions(app, tile)
            }, ::chooseDockApp)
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
        workspaceFolderHover.clear()
        trace(TraceEvent.DRAG_CANCELLED, TraceSurface.NONE)
        dragController.cancelTransport(drag) { AppDiagnostics.launcherFailure("cancelDrag", it) }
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
        val started = dragController.startTransport(drag, tile) { AppDiagnostics.launcherFailure("organizationDrag", it) }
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
        val started = dragController.startTransport(drag, tile) { AppDiagnostics.launcherFailure(if (area == Area.DRAWER) "drawerDrag" else "workspaceDrag", it) }
        trace(if (started) TraceEvent.DRAG_STARTED else TraceEvent.DRAG_START_FAILED)
        if (!started) { localDrag = null; showAppActions(app, tile) }
        else if (area == Area.DRAWER) showDrawer(false)
    }

    private fun workspaceDropPosition(x: Float, y: Float): Int =
        dragController.workspaceDropPosition(grid, adapter, x, y)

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

    private fun workspaceFolderTarget(drag: LocalDrag, point: LauncherDropGeometry): LauncherWorkspaceFolderHover.Target? {
        if (drag.area != Area.FAVORITES || !appearance.desktop || drawer || organizing ||
            drag.directPage != favorites.page() || workspaceOverlayAt(point) || !point.hits(grid)) return null
        return dragController.folderTarget(drag, point, grid, adapter, folders)
    }

    /** Stable root receives direct drops even when the drawer hides the dock at drag start. */
    private fun handleDirectDrop(event: DragEvent): Boolean {
        val drag = event.localState as? LocalDrag ?: return false
        if (drag.directPage == null || drag !== localDrag) return false
        when (event.action) {
            DragEvent.ACTION_DRAG_STARTED -> return true
            DragEvent.ACTION_DRAG_LOCATION -> {
                val point = LauncherDropGeometry.fromRoot(root, event.x, event.y)
                workspaceFolderHover.update(workspaceFolderTarget(drag, point), SystemClock.uptimeMillis())
            }
            DragEvent.ACTION_DRAG_EXITED -> workspaceFolderHover.clear()
            DragEvent.ACTION_DRAG_ENDED -> {
                workspaceFolderHover.clear()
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
                            val grouping = workspaceFolderHover.confirmed(workspaceFolderTarget(drag, point), SystemClock.uptimeMillis())
                            if (grouping != null && grouping.position == position) {
                                val grouped = if (grouping.folderId == null)
                                    folders.createOnWorkspace(drag.directPage, drag.component, grouping.component, position)
                                else folders.addFromWorkspace(drag.directPage, drag.component, grouping.folderId, position)
                                trace(if (grouped) TraceEvent.FOLDER_GROUPED else TraceEvent.FOLDER_GROUP_REJECTED, TraceSurface.HOME)
                                grouped
                            } else {
                                if (!LauncherDropPolicy.validCell(favorites.slots(), drag.component, position)) return false
                                favorites.placeAt(drag.component, position)
                            }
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
        val placed = if (appearance.desktop) folders.placedIds() else emptySet()
        val values = if (drawer) emptyList() else folders.all().filterNot { it.id in placed }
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
        if (!drawer && organizing && folders.all().size < LauncherFolderPolicy.MAX_FOLDERS) {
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

    private fun folderNameDialog(existing: LauncherFolder? = null, app: LauncherApp? = null) =
        folderDialogs.folderNameDialog(existing, app)

    private fun addToFolder(app: LauncherApp) = folderDialogs.addToFolder(app)
    private fun openFolder(id: String, asGrid: Boolean = true) {
        if (id == LauncherDrawerFolderPolicy.SENTINELA_ID) openDrawerFolder(id) else folderDialogs.openFolder(id, asGrid)
    }
    private fun manageFolder(id: String) {
        if (id != LauncherDrawerFolderPolicy.SENTINELA_ID) { folderDialogs.manageFolder(id); return }
        if (drawer) { openDrawerFolder(id); return }
        val page = favorites.page()
        val ui = LauncherSettingsUi(this, design)
        ui.choices("Sentinela", listOf("Abrir pasta", "Remover da tela inicial"), negative = "Fechar") { choice ->
            if (choice == 0) openDrawerFolder(id)
            else if (favorites.page() == page && favorites.remove(folders.marker(id))) filterApps()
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
        val displayed = LauncherAppCatalogLoader.display(apps, LauncherModuleTiles.entries(this), names::label)
        appsByComponent = displayed.associateBy { it.component }
        // Both surfaces resolve the same stable keys; the installed-app catalog stays separate.
        drawerController.replaceCatalog(displayed)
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

    private fun showShortcutEditor(app: LauncherApp, organization: List<Pair<String, () -> Unit>>?) =
        LauncherShortcutEditor.show(this, design, app, organization, { it in appsByComponent },
            { component, value -> names.set(component, value); refreshAppNames(); filterApps() },
            ::customizeIcon, ::filterApps)

    private fun customizeIcon(app: LauncherApp) = iconEditor.customizeIcon(app)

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

    private fun showAppActions(app: LauncherApp, anchor: View? = null, preview: Boolean = false, folderId: String? = null) {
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
        val compactActions = LauncherContextActions.build(actions, module != null,
            app.component != ComponentName(this, LauncherActivity::class.java),
            app.component.flattenToString() in hiddenApps(), inHome && pinned, inDock && docked,
            ::filterApps) { organization -> editApp(app, organization) }
        if (folderId != null && folders.all().any { it.id == folderId && app.component.flattenToString() in it.members }) {
            compactActions.add(LauncherContextMenu.Action("Remover da pasta", LauncherContextMenu.Icon.REMOVE) {
                if (folders.remove(folderId, app.component.flattenToString())) filterApps()
                else Toast.makeText(this, "Atalho indisponível", Toast.LENGTH_SHORT).show()
                if (drawer) openDrawerFolder(folderId) else openFolder(folderId)
            })
        }
        contextPopup.show(design, root, anchor, compactActions, preview)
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
                iconEditor.invalidate()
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
            "Gaveta de aplicativos" to listOf(23, 28, 31, 32), "Dock" to listOf(22, 17, 4), "Gestos e comportamento" to listOf(18), "Widgets" to listOf(8, 11, 16),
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
                32 -> folderPreferences.showDrawer(this, design) { filterApps() }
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
        val allActions = actions.toList() + listOf("Relógio", "Adicionar ao dock", "Gestos da área de trabalho e ações ao deslizar", "Backup e restauração geral", "Tema e cores gerais", "Diagnóstico geral", "Ajustes do dock", "Layout, grade, lista, rolagem, ícones, pesquisa e transições da gaveta", "Pacote de ícones e prévia", "Personalizar nomes dos aplicativos", "Configurações gerais do Sentinela", "Reaplicar pacote de ícones", "Lembrar última posição da gaveta", "Restaurar configurações do launcher", "Pesquisa, Play Store e previsão na HOME", "Aplicativos ocultos na gaveta", "Posição das pastas na gaveta")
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
        launchSafely(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP), "Não foi possível abrir o Sentinela")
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
                    openCatalogEntry(entry, "module_menu")
                })
            }
        }
        dialog.show()
        ui.style(dialog)
    }

    private fun openCatalogEntry(entry: ModuleEntry, origin: String = moduleOrigin()) {
        when (entry) {
            is ModuleEntry.Flutter -> openModule(entry.module, origin)
            is ModuleEntry.Native -> {
                val id = LauncherModuleRequest.nextTraceId()
                when (entry.module) {
                    NativeModule.ENERGY -> showEnergy()
                    NativeModule.AL_SYSTEMS -> syncCenter.show()
                }
                val shown = when (entry.module) {
                    NativeModule.ENERGY -> energyDialog?.dialog?.isShowing == true
                    NativeModule.AL_SYSTEMS -> syncCenter.isShowing()
                }
                AppDiagnostics.event("launcher-module", "native id=$id origin=$origin target=${entry.id} shown=$shown")
            }
        }
    }

    private fun moduleOrigin() = traceTouchSurface?.name?.lowercase(java.util.Locale.ROOT) ?: if (drawer) "drawer" else "home"

    private fun openModule(module: LauncherModule) = openModule(module, moduleOrigin())

    private fun openModule(module: LauncherModule, origin: String) {
        if (module == LauncherModule.CLOCK) {
            val id = LauncherModuleRequest.nextTraceId()
            showClockDashboard()
            AppDiagnostics.event("launcher-module", "native id=$id origin=$origin target=clock shown=${clockDialog?.dialog?.isShowing == true}")
            return
        }
        if (!active || isFinishing || isDestroyed) { trace(TraceEvent.OPEN_INACTIVE); return }
        AppDiagnostics.launcherStage("openModule")
        val token = LauncherModuleRequest.offer(module, SystemClock.elapsedRealtime(), origin)
        AppDiagnostics.event("launcher-module", "request id=$token origin=$origin target=${module.id}")
        runCatching {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
            AppDiagnostics.event("launcher-module", "dispatched id=$token origin=$origin target=${module.id}")
        }.onFailure {
            LauncherModuleRequest.cancel(token)
            AppDiagnostics.launcherFailure("moduleDispatch:$token:${module.id}", it)
            Toast.makeText(this, "Não foi possível abrir ${module.label}", Toast.LENGTH_SHORT).show()
        }
    }
    private fun launchApp(app: LauncherApp, origin: String = moduleOrigin()) {
        if (app.folder != null) return
        if (active && !isFinishing && !isDestroyed) folderPreferences.record(app.component.flattenToString())
        AppDiagnostics.launcherStage("launchApp")
        trace(TraceEvent.OPEN_REQUEST)
        if (app.module != null || app.component.packageName == packageName) trace(TraceEvent.OPEN_INTERNAL)
        app.module?.let { openCatalogEntry(it, origin); return }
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
            { showEnergy() }, { syncCenter.show() })
        clockDialog = panel
        panel.renderWeatherBusy(weatherTask != null)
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
}
