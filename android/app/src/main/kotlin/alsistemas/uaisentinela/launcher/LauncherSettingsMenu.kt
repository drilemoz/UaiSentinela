package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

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
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val back = ui.button("‹", "Voltar às categorias", LauncherSettingsUi.ActionStyle.TERTIARY) { /* listener assigned below */ }
        header.addView(back, LinearLayout.LayoutParams(ui.dp(48), -2))
        header.addView(ui.helpButton("Ajuda sobre configurações") {
            ui.help("Configurações do launcher", "Escolha uma categoria ou pesquise pelo nome da opção. Cada ajuste mantém sua forma de salvar. As autorizações de sincronização ficam na central AL Sistemas.")
        }, LinearLayout.LayoutParams(ui.dp(48), -2))
        root.addView(header)
        val installedVersion = runCatching {
            val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
            "Versão instalada: ${info.versionName} · build ${info.longVersionCode}"
        }.getOrDefault("Versão instalada indisponível")
        root.addView(ui.label(installedVersion, 12f, true))
        val search = ui.searchField()
        val searchRow = LinearLayout(ui.context).apply { gravity = Gravity.CENTER_VERTICAL }
        searchRow.addView(search, LinearLayout.LayoutParams(0, -2, 1f))
        val clear = ui.button("×", "Limpar pesquisa", LauncherSettingsUi.ActionStyle.TERTIARY) { search.text.clear() }
        searchRow.addView(clear, LinearLayout.LayoutParams(ui.dp(48), -2).apply { marginStart = ui.dp(4) })
        root.addView(searchRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(6); bottomMargin = ui.dp(4) })
        val content = ui.column()
        root.addView(content, LinearLayout.LayoutParams(-1, -2))
        val scroll = ScrollView(ui.context).apply { addView(root); isFillViewport = false }
        val dialog = AlertDialog.Builder(ui.context).setView(scroll).setNegativeButton("Fechar", null).create()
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
            selectedGroup = null; search.text.clear(); render(); scroll.scrollTo(0, 0)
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
