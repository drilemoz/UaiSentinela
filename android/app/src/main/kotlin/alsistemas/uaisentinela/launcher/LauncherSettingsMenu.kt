package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.ImageButton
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
            setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(4))
            isFocusableInTouchMode = true
        }
        val header = LinearLayout(ui.context).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = ui.label("Configurações do launcher", 20f).apply { setTypeface(null, android.graphics.Typeface.BOLD) }
        val back = ui.button("← Voltar", "Voltar às categorias", LauncherSettingsUi.ActionStyle.TERTIARY) { }
        header.addView(back, LinearLayout.LayoutParams(-2, ui.dp(48)))
        header.addView(View(ui.context), LinearLayout.LayoutParams(0, 1, 1f))
        val searchToggle = ImageButton(ui.context).apply {
            setImageResource(android.R.drawable.ic_menu_search)
            setColorFilter(design.primary)
            background = design.interactive(ui.context, android.graphics.Color.TRANSPARENT, 12, false)
            contentDescription = "Pesquisar configurações"
            setPadding(ui.dp(12), ui.dp(12), ui.dp(12), ui.dp(12))
        }
        header.addView(searchToggle, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        header.addView(ui.helpButton("Ajuda sobre configurações") {
            ui.help("Configurações do launcher", "Escolha uma categoria ou pesquise pelo nome da opção. Cada ajuste mantém sua forma de salvar. As autorizações de sincronização ficam na central AL Sistemas.")
        }.apply { textSize = 20f; setPadding(0, 0, 0, 0) }, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        val close = ui.button("×", "Fechar configurações", LauncherSettingsUi.ActionStyle.TERTIARY) { }.apply {
            textSize = 26f; setPadding(0, 0, 0, 0)
        }
        header.addView(close, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
        root.addView(header)
        root.addView(title)
        val installedVersion = runCatching {
            val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
            "Versão instalada: ${info.versionName} · build ${info.longVersionCode}"
        }.getOrDefault("Versão instalada indisponível")
        root.addView(ui.label(installedVersion, 12f, true))
        val search = ui.searchField()
        val searchRow = LinearLayout(ui.context).apply { gravity = Gravity.CENTER_VERTICAL; visibility = View.GONE }
        searchRow.addView(search, LinearLayout.LayoutParams(0, -2, 1f))
        val clear = ui.button("×", "Limpar pesquisa", LauncherSettingsUi.ActionStyle.TERTIARY) { search.text.clear() }
        searchRow.addView(clear, LinearLayout.LayoutParams(ui.dp(48), -2).apply { marginStart = ui.dp(4) })
        root.addView(searchRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(6); bottomMargin = ui.dp(4) })
        val content = ui.column()
        root.addView(content, LinearLayout.LayoutParams(-1, -2))
        val scroll = ScrollView(ui.context).apply { addView(root); isFillViewport = false }
        val dialog = AlertDialog.Builder(ui.context).setView(scroll).create()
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
            clear.visibility = if (query.isEmpty()) View.INVISIBLE else View.VISIBLE
            content.removeAllViews()
            if (selected == null && query.isEmpty()) {
                ui.append(content, ui.label("Escolha uma categoria", 13f, true))
                groups.forEachIndexed { index, group ->
                    ui.append(content, ui.navigationRow(glyphs.getOrElse(index) { "•" }, group.first,
                        summaries.getOrElse(index) { "${group.second.size} opções" }) {
                        selectedGroup = index; render(); scroll.scrollTo(0, 0)
                    })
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
                            })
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
