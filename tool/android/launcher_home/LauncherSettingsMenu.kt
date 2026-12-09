package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.view.inputmethod.InputMethodManager
import android.content.Context

/** Search and category navigation; all existing operations remain owned by HOME. */
internal object LauncherSettingsMenu {
    private val glyphs = listOf("◈", "▦", "▤", "▱", "↔", "◷", "⚙", "◎", "↻")

    private val summaries = listOf(
        "Tema, nomes e pacotes de ícones", "Grade, páginas, pastas e papel de parede",
        "Layout, pesquisa e rolagem", "Atalhos da barra inferior",
        "Toques e movimentos", "Relógio e widgets internos ou externos",
        "Launcher padrão e diagnóstico", "Módulos, energia e AL Sistemas",
        "Baixar atualizações e restaurar configurações")

    fun show(activity: Activity, design: LauncherDesign, groups: List<Pair<String, List<Int>>>, actions: List<String>, dispatch: (Int) -> Unit) {
        if (activity.isFinishing || activity.isDestroyed) return
        val ui = LauncherSettingsUi(activity, design)
        val root = ui.column().apply {
            setPadding(ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8), ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8))
            isFocusableInTouchMode = true
        }
        val header = LinearLayout(ui.context).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = ui.label("Configurações do launcher", 20f).apply { setTypeface(null, android.graphics.Typeface.BOLD); maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END }
        val back = LauncherHeaderIcons.button(ui.context, design, LauncherHeaderIcons.Kind.BACK, "Voltar às categorias") { }
        val searchToggle = LauncherHeaderIcons.button(ui.context, design, LauncherHeaderIcons.Kind.SEARCH, "Pesquisar configurações") { }
        val help = LauncherHeaderIcons.button(ui.context, design, LauncherHeaderIcons.Kind.HELP, "Ajuda sobre configurações") {
            ui.help("Configurações do launcher", "Escolha uma categoria ou pesquise pelo nome da opção. Cada ajuste mantém sua forma de salvar. As autorizações de sincronização ficam na central AL Sistemas.")
        }
        val close = LauncherHeaderIcons.button(ui.context, design, LauncherHeaderIcons.Kind.CLOSE, "Fechar configurações") { }
        val narrow = activity.resources.configuration.screenWidthDp < 500 || activity.resources.configuration.fontScale > 1.15f
        if (!narrow) header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        else header.addView(View(ui.context), LinearLayout.LayoutParams(0, 1, 1f))
        header.addView(back, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        header.addView(searchToggle, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        header.addView(help, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        header.addView(close, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        root.addView(header)
        if (narrow) root.addView(title)
        val installedVersion = runCatching {
            val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
            "Versão instalada: ${info.versionName} · build ${info.longVersionCode}"
        }.getOrDefault("Versão instalada indisponível")
        val versionLabel = ui.label(installedVersion, 12f, true).apply { setPadding(0, ui.dp(4), 0, ui.dp(8)) }
        root.addView(versionLabel)
        val search = ui.searchField()
        val searchRow = LinearLayout(ui.context).apply { gravity = Gravity.CENTER_VERTICAL; visibility = View.GONE }
        searchRow.addView(search, LinearLayout.LayoutParams(0, -2, 1f))
        val clear = LauncherHeaderIcons.button(ui.context, design, LauncherHeaderIcons.Kind.CLOSE, "Limpar pesquisa") { search.text.clear() }
        searchRow.addView(clear, LinearLayout.LayoutParams(ui.dp(48), -2).apply { marginStart = ui.dp(4) })
        root.addView(searchRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(6); bottomMargin = ui.dp(4) })
        val content = ui.column()
        val scroll = ScrollView(ui.context).apply { addView(content); isFillViewport = false; clipToPadding = false }
        root.addView(scroll, LinearLayout.LayoutParams(-1, -2, 1f))
        val dialog = AlertDialog.Builder(ui.context).setView(root).create()
        close.setOnClickListener { dialog.dismiss() }
        val keyboard = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        fun closeSearch() {
            keyboard?.hideSoftInputFromWindow(search.windowToken, 0)
            search.text.clear(); search.clearFocus()
            searchRow.visibility = View.GONE
            root.requestFocus()
        }
        searchToggle.setOnClickListener {
            if (searchRow.visibility == View.VISIBLE) closeSearch()
            else {
                searchRow.visibility = View.VISIBLE
                search.requestFocus()
                search.post { if (search.isShown && search.hasFocus()) keyboard?.showSoftInput(search, InputMethodManager.SHOW_IMPLICIT) }
            }
        }
        var selectedGroup: Int? = null
        fun render() {
            val query = search.text.toString().trim()
            val selected = selectedGroup
            title.text = selected?.let { groups[it].first } ?: "Configurações do launcher"
            back.visibility = if (selected == null) View.GONE else View.VISIBLE
            versionLabel.visibility = if (selected == null && query.isEmpty()) View.VISIBLE else View.GONE
            clear.visibility = if (query.isEmpty()) View.INVISIBLE else View.VISIBLE
            content.removeAllViews()
            if (selected == null && query.isEmpty()) {
                ui.append(content, ui.heading("Categorias"))
                groups.forEachIndexed { index, group ->
                    ui.append(content, ui.navigationRow(glyphs.getOrElse(index) { "•" }, group.first,
                        summaries.getOrElse(index) { "${group.second.size} opções" }) {
                        selectedGroup = index; render(); scroll.scrollTo(0, 0)
                    }, LauncherDesign.CARD_GAP_DP)
                }
            } else {
                var count = 0
                groups.forEachIndexed { index, group ->
                    if (selected != null && selected != index) return@forEachIndexed
                    val matches = group.second.filter { LauncherSettingsSearch.matches(query, group.first, actions[it]) }
                    if (matches.isNotEmpty()) {
                        if (selected == null) content.addView(ui.heading(group.first))
                        matches.forEach { id ->
                            ui.append(content, ui.navigationRow(glyphs.getOrElse(index) { "•" }, actions[id]) {
                                dialog.dismiss(); dispatch(id)
                            }, LauncherDesign.CARD_GAP_DP)
                            count++
                        }
                    }
                }
                if (count == 0) ui.append(content, ui.label("Nenhuma opção encontrada. Tente outro termo.", 14f, true))
            }
        }
        back.setOnClickListener {
            selectedGroup = null; closeSearch(); render(); scroll.scrollTo(0, 0)
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(); scroll.scrollTo(0, 0) }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        render()
        root.requestFocus()
        dialog.show(); ui.style(dialog)
    }
}
