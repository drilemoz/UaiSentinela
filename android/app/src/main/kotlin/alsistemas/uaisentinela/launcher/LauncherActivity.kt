package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.net.Uri
import android.os.Build
import android.view.inputmethod.InputMethodManager
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import alsistemas.uaisentinela.MainActivity
import alsistemas.uaisentinela.meucelular.BatteryReader
import alsistemas.uaisentinela.meucelular.BatteryTimeEstimate
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/** HOME nativo independente da Activity Flutter. A escolha de launcher é sempre do usuário. */
class LauncherActivity : Activity() {
    private lateinit var design: LauncherDesign
    private lateinit var root: LinearLayout
    private lateinit var controls: LinearLayout
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var battery: TextView
    private lateinit var role: Button
    private lateinit var search: EditText
    private lateinit var adapter: AppsAdapter
    private lateinit var empty: TextView
    private lateinit var favorites: LauncherFavorites
    private lateinit var homePanel: LinearLayout
    private lateinit var modeButton: Button
    private lateinit var sectionTitle: TextView
    private var drawer = false
    private var loaded = false
    private var apps = emptyList<LauncherApp>()
    private var backCallback: OnBackInvokedCallback? = null
    private val handler = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private var active = false
    private var generation = 0
    private val tick = object : Runnable {
        override fun run() {
            if (!active) return
            refreshTelemetry()
            handler.postDelayed(this, 15_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        design = LauncherDesign.read(this)
        setTheme(if (design.dark) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar)
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        favorites = LauncherFavorites(this)
        drawer = savedInstanceState?.getBoolean("drawer") ?: false
        buildContent(savedInstanceState?.getString("search").orEmpty())
    }

    override fun onResume() {
        super.onResume()
        active = true
        val next = LauncherDesign.read(this)
        if (next != design) {
            val query = search.text.toString()
            design = next
            buildContent(query)
        }
        refreshRole()
        handler.removeCallbacks(tick)
        handler.post(tick)
        loadApps()
    }

    override fun onPause() {
        active = false
        generation++
        handler.removeCallbacks(tick)
        super.onPause()
    }

    override fun onDestroy() {
        generation++
        handler.removeCallbacksAndMessages(null)
        updateBackCallback(false)
        worker.shutdownNow()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("drawer", drawer)
        outState.putString("search", search.text.toString())
        super.onSaveInstanceState(outState)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            showDrawer(false)
        }
    }

    private fun dp(value: Int) = LauncherDesign.dp(this, value)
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
        background = design.shape(this@LauncherActivity, design.raised)
        minHeight = dp(48)
        setPadding(dp(8), dp(8), dp(8), dp(8))
        setOnClickListener { onClick() }
    }

    private fun vertical() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun add(view: View, top: Int = 0) {
        controls.addView(view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) })
    }

    private fun buildContent(query: String) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !design.dark
            isAppearanceLightNavigationBars = !design.dark
        }
        root = vertical().apply {
            setBackgroundColor(design.background)
            isFocusableInTouchMode = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(dp(16) + bars.left, dp(10) + bars.top, dp(16) + bars.right, dp(10) + maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        setContentView(root)
        ViewCompat.requestApplyInsets(root)
        root.requestFocus()
        controls = vertical()
        val landscape = resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        if (landscape) {
            root.orientation = LinearLayout.HORIZONTAL
            val scroll = android.widget.ScrollView(this).apply { addView(controls) }
            root.addView(scroll, LinearLayout.LayoutParams(0, -1, 1f).apply { marginEnd = dp(16) })
        } else {
            root.addView(controls, LinearLayout.LayoutParams(-1, -2))
        }
        val heading = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        modeButton = button("Aplicativos") { showDrawer(!drawer) }
        heading.addView(modeButton, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(8) })
        heading.addView(button("⚙") { showLauncherSettings() }.apply {
            contentDescription = "Configurações do launcher"
            textSize = 22f
        }, LinearLayout.LayoutParams(dp(52), dp(48)))
        add(heading)
        homePanel = vertical()
        add(homePanel, 8)
        clock = label("", 44f, bold = true)
        date = label("", 14f, design.muted)
        homePanel.addView(clock)
        homePanel.addView(date)
        battery = label("Lendo bateria…", 15f, bold = true).apply {
            background = design.shape(this@LauncherActivity)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        homePanel.addView(battery, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        val actions = LinearLayout(this)
        actions.addView(button("Abrir Sentinela") { openSentinela() }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(6) })
        role = button("Definir início") { requestHome() }
        actions.addView(role, LinearLayout.LayoutParams(0, -2, 1f))
        homePanel.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        search = EditText(this).apply {
            hint = "Buscar aplicativos"
            setSingleLine(true)
            textSize = 15f
            setTextColor(design.text)
            setHintTextColor(design.muted)
            background = design.shape(this@LauncherActivity)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            minHeight = dp(48)
            setText(query)
        }
        add(search, 10)
        sectionTitle = label("Favoritos", 15f, design.muted, true)
        add(sectionTitle, 12)
        empty = label("Carregando aplicativos…", 14f, design.muted)
        add(empty, 6)
        adapter = AppsAdapter()
        val grid = GridView(this).apply {
            numColumns = GridView.AUTO_FIT
            columnWidth = dp(76)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            verticalSpacing = dp(8)
            horizontalSpacing = dp(4)
            gravity = Gravity.CENTER
            adapter = this@LauncherActivity.adapter
            setOnItemClickListener { _, _, position, _ ->
                this@LauncherActivity.adapter.getItem(position)?.let { app ->
                    showDrawer(false)
                    launchSafely(LauncherApps.intent(app), "Aplicativo indisponível")
                }
            }
            setOnItemLongClickListener { _, _, position, _ ->
                this@LauncherActivity.adapter.getItem(position)?.let { showAppActions(it) }
                true
            }
        }
        root.addView(grid, if (landscape) LinearLayout.LayoutParams(0, -1, 1f)
            else LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(8) })
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { filterApps() }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        renderMode()
        refreshRole()
        refreshTelemetry()
    }

    private fun loadApps() {
        val ticket = ++generation
        worker.execute {
            val result = runCatching { LauncherApps.load(applicationContext) }
            handler.post {
                if (!active || ticket != generation || isDestroyed) return@post
                result.onSuccess { apps = it; loaded = true; filterApps() }.onFailure {
                    empty.visibility = View.VISIBLE
                    empty.text = "Não foi possível atualizar a lista de aplicativos."
                }
            }
        }
    }

    private fun showDrawer(open: Boolean) {
        drawer = open
        if (!open) {
            getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(search.windowToken, 0)
            search.clearFocus()
            search.text.clear()
            root.requestFocus()
        }
        renderMode()
    }

    private fun renderMode() {
        homePanel.visibility = if (drawer) View.GONE else View.VISIBLE
        search.visibility = if (drawer) View.VISIBLE else View.GONE
        modeButton.text = if (drawer) "← Início" else "Aplicativos"
        sectionTitle.text = if (drawer) "Todos os aplicativos" else "Favoritos"
        updateBackCallback(drawer)
        filterApps()
    }

    private fun updateBackCallback(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= 33) {
            if (enabled && backCallback == null) {
                val callback = OnBackInvokedCallback { showDrawer(false) }
                onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback)
                backCallback = callback
            } else if (!enabled) {
                backCallback?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
                backCallback = null
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (drawer) showDrawer(false) else super.onBackPressed()
    }

    private fun filterApps() {
        val query = search.text.toString().trim()
        adapter.items = if (drawer) apps.filter { it.label.contains(query, ignoreCase = true) }
            else favorites.components().mapNotNull { key -> apps.firstOrNull { it.component == key } }
        adapter.notifyDataSetChanged()
        empty.visibility = if (adapter.items.isEmpty()) View.VISIBLE else View.GONE
        empty.text = when {
            !loaded -> "Carregando aplicativos…"
            !drawer -> "Fixe seus apps: abra Aplicativos e mantenha um ícone pressionado."
            query.isBlank() -> "Nenhum aplicativo disponível"
            else -> "Nenhum resultado"
        }
    }

    private fun showAppActions(app: LauncherApp) {
        val pinned = favorites.contains(app.component)
        val actions = arrayOf(if (pinned) "Remover dos favoritos" else "Fixar no início", "Informações do aplicativo")
        AlertDialog.Builder(this).setTitle(app.label).setItems(actions) { _, which ->
            when (which) {
                0 -> {
                    if (!favorites.toggle(app.component)) Toast.makeText(this, "Limite de 24 favoritos", Toast.LENGTH_SHORT).show()
                    filterApps()
                }
                1 -> launchSafely(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.component.packageName, null)), "Informações indisponíveis")
            }
        }.setNegativeButton("Cancelar", null).show()
    }

    private fun showLauncherSettings() {
        val actions = arrayOf("Escolher tela inicial padrão", "Abrir configurações do Android", "Abrir Sentinela")
        AlertDialog.Builder(this).setTitle("Tela inicial").setItems(actions) { _, which ->
            when (which) {
                0 -> requestHome()
                1 -> launchSafely(Intent(Settings.ACTION_SETTINGS), "Configurações indisponíveis")
                2 -> openSentinela()
            }
        }.setNegativeButton("Fechar", null).show()
    }

    private fun refreshRole() {
        val manager = getSystemService(RoleManager::class.java)
        val held = manager?.isRoleHeld(RoleManager.ROLE_HOME) == true
        role.text = if (held) "Início padrão" else "Definir início"
        role.visibility = if (held) View.GONE else View.VISIBLE
    }

    private fun requestHome() {
        val manager = getSystemService(RoleManager::class.java)
        if (manager == null || !manager.isRoleAvailable(RoleManager.ROLE_HOME) || manager.isRoleHeld(RoleManager.ROLE_HOME)) {
            openHomeSettings()
            return
        }
        runCatching { startActivityForResult(manager.createRequestRoleIntent(RoleManager.ROLE_HOME), 405) }
            .onFailure { openHomeSettings() }
    }

    private fun openHomeSettings() = launchSafely(Intent(Settings.ACTION_HOME_SETTINGS), "Abra os aplicativos padrão nos Ajustes do Android")
    private fun openSentinela() = launchSafely(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), "Não foi possível abrir o Sentinela")
    private fun launchSafely(intent: Intent, message: String) {
        runCatching { startActivity(intent) }.onFailure { Toast.makeText(this, message, Toast.LENGTH_SHORT).show() }
    }

    private fun refreshTelemetry() {
        val now = Date()
        clock.text = android.text.format.DateFormat.getTimeFormat(this).format(now)
        date.text = DateFormat.getDateInstance(DateFormat.FULL, Locale("pt", "BR")).format(now)
        val snapshot = runCatching { BatteryReader.snapshot(this) }.getOrNull()
        val percent = (snapshot?.get("levelPercent") as? Number)?.toInt()
        val temp = (snapshot?.get("temperatureC") as? Number)?.toDouble()
        val current = (snapshot?.get("currentMa") as? Number)?.toDouble()
        val minutes = (snapshot?.get("estimateMinutes") as? Number)?.toInt()
        val target = snapshot?.get("estimateTarget") as? String
        val info = listOfNotNull(percent?.let { "$it%" }, temp?.let { String.format(Locale("pt", "BR"), "%.1f °C", it) }, current?.let { String.format(Locale("pt", "BR"), "%+.0f mA", it) })
        val estimate = if (target != null && target in setOf("FULL", "CHARGE", "DISCHARGE") && minutes != null && minutes >= 0) {
            BatteryTimeEstimate.Estimate(target, minutes).label()
        } else "Previsão indisponível"
        battery.text = "Bateria · ${info.joinToString(" · ").ifBlank { "Sem leitura" }}\n$estimate"
        battery.setTextColor(if (current != null && current > 0) design.green else design.text)
    }

    private inner class AppsAdapter : BaseAdapter() {
        var items = emptyList<LauncherApp>()
        override fun getCount() = items.size
        override fun getItem(position: Int) = items.getOrNull(position)
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val tile = (convertView as? LinearLayout) ?: vertical().apply {
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(6), dp(4), dp(6))
                addView(ImageView(this@LauncherActivity), LinearLayout.LayoutParams(dp(44), dp(44)))
                addView(label("", 12f).apply { gravity = Gravity.CENTER; maxLines = 2; minLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END }, LinearLayout.LayoutParams(-1, -2))
            }
            val app = items[position]
            (tile.getChildAt(0) as ImageView).setImageDrawable(app.icon)
            (tile.getChildAt(1) as TextView).text = app.label
            return tile
        }
    }
}
