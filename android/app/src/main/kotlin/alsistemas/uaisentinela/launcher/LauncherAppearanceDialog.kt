package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.view.View
import android.widget.AdapterView
import android.widget.LinearLayout
import alsistemas.uaisentinela.launcher.LauncherAppearanceScope.Scope
import android.widget.ScrollView

/** The editors stage changes until Save; each scope owns only its existing preferences. */
internal object LauncherAppearanceDialog {

    fun show(activity: Activity, current: LauncherAppearance, scope: Scope, previewApps: List<LauncherApp> = emptyList(), drawerInfo: String? = null, onSave: (LauncherAppearance) -> Unit) {
        val ui = LauncherSettingsUi(activity, LauncherDesign.read(activity))
        val root = ui.column().apply { setPadding(ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8), ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8)) }
        val form = ui.column().apply { setPadding(0, ui.dp(4), 0, ui.dp(4)) }
        val header = LinearLayout(ui.context).apply { gravity = android.view.Gravity.CENTER_VERTICAL }
        header.addView(ui.label(scope.title, 20f).apply { setTypeface(null, android.graphics.Typeface.BOLD) },
            LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(LauncherHeaderIcons.button(ui.context, ui.design, LauncherHeaderIcons.Kind.HELP, "Ajuda: ${scope.title}") {
            ui.help(scope.title, when (scope) {
                Scope.HOME -> "As linhas e colunas são limites ajustados ao espaço disponível. As margens ajustam o espaço externo da área de trabalho limpa, incluindo relógio e dock, sem remover as áreas reservadas pelo Android. Espaçamentos independentes: Automático usa a distância do layout, 0 dp elimina o intervalo entre células. Distribuição compacta mantém ícones e nomes em altura mínima segura; Ajustar à altura distribui as linhas visíveis. Padrão conserva a geometria anterior. Os atalhos continuam nas posições salvas. Use Organizar área de trabalho para movê-los. O cartão de bateria aparece no painel; o papel de parede aparece na área de trabalho limpa."
                Scope.DRAWER -> "Escolha como navegar pelos aplicativos. Na lista, linhas e colunas não se aplicam. Nas grades, Automático calcula as fileiras pela tela. Ao escolher um número, a gaveta tenta encaixá-lo compactando os nomes e, se necessário, os ícones, sem reduzir a fonte. O espaço físico e a acessibilidade podem limitar a quantidade. A busca local aceita nomes, nomes de pacote e termos sem acentos; o índice A–Z usa os nomes exibidos."
                Scope.DOCK -> "Personalize apenas a barra inferior. Os atalhos são preservados ao restaurar esta seção."
                Scope.ICONS -> "O pacote vale para todo o launcher. Aplicativos sem ícone correspondente usam o original. Tema e cores ficam nos ajustes gerais."
            })
        }, LinearLayout.LayoutParams(ui.dp(LauncherDesign.TOUCH_DP), ui.dp(LauncherDesign.TOUCH_DP)))
        val close = LauncherHeaderIcons.button(ui.context, ui.design, LauncherHeaderIcons.Kind.CLOSE, "Cancelar edição") { }
        header.addView(close, LinearLayout.LayoutParams(ui.dp(LauncherDesign.TOUCH_DP), ui.dp(LauncherDesign.TOUCH_DP)))
        root.addView(header)
        var preview: LauncherIcons? = null
        var editorClosed = false
        val read = when (scope) {
            Scope.HOME -> home(ui, form, current)
            Scope.DRAWER -> drawer(ui, form, current, drawerInfo)
            Scope.DOCK -> dock(ui, form, current)
            Scope.ICONS -> icons(activity, ui, form, current, previewApps) { next ->
                if (editorClosed) next.destroy() else { preview?.destroy(); preview = next }
            }
        }
        val scroll = ScrollView(ui.context).apply { addView(form) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, -2, 1f))
        val dialog = AlertDialog.Builder(ui.context).setView(root)
            .setPositiveButton("Salvar") { _, _ -> onSave(read()) }
            .setNeutralButton("Restaurar", null)
            .setNegativeButton("Cancelar", null).create()
        close.setOnClickListener { dialog.dismiss() }
        dialog.setOnDismissListener { editorClosed = true; preview?.destroy(); preview = null }
        dialog.show(); ui.style(dialog)
        // Keep the staged editor open if the user cancels the reset confirmation.
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
            val confirm = AlertDialog.Builder(ui.context).setTitle("Restaurar aparência?")
                .setMessage("Os favoritos e atalhos do dock serão preservados. Os ajustes não salvos serão descartados se confirmar.")
                .setPositiveButton("Esta seção") { _, _ ->
                    dialog.dismiss(); onSave(LauncherAppearanceScope.restore(current, scope))
                }
                .setNeutralButton("Toda aparência") { _, _ ->
                    val all = AlertDialog.Builder(ui.context).setTitle("Restaurar toda a aparência?")
                        .setMessage("Também restaura gaveta, dock, ícones e HOME. Seus atalhos permanecem.")
                        .setPositiveButton("Restaurar") { _, _ -> dialog.dismiss(); onSave(LauncherAppearance()) }
                        .setNegativeButton("Cancelar", null).create()
                    all.show(); ui.style(all)
                }
                .setNegativeButton("Cancelar", null).create()
            confirm.show(); ui.style(confirm)
        }
    }

    private fun home(ui: LauncherSettingsUi, form: LinearLayout, current: LauncherAppearance): () -> LauncherAppearance {
        val sizes = LauncherAppearance.sizes
        val columns = LauncherAppearance.columns
        val rows = LauncherGridPolicy.rows
        val gaps = LauncherGridPolicy.homeGaps
        val labelSizes = LauncherGridPolicy.labelSizes
        val styles = LauncherLayoutPolicy.styles
        val shades = LauncherWallpaperPolicy.shades
        form.addView(ui.heading("Grade e organização"))
        val home = ui.selector(form, "Colunas", limits(columns, "colunas"), columns.indexOf(current.homeColumns))
        val homeRows = ui.selector(form, "Linhas", limits(rows, "linhas"), rows.indexOf(current.homeRows))
        val gapLabels = gaps.map { if (it == LauncherGridPolicy.AUTO_HOME_GAP) "Automático" else "$it dp" }
        val horizontalGap = ui.selector(form, "Espaçamento horizontal", gapLabels, gaps.indexOf(current.homeHorizontalGap))
        val verticalGap = ui.selector(form, "Espaçamento vertical", gapLabels, gaps.indexOf(current.homeVerticalGap))
        val distributions = LauncherGridPolicy.homeDistributions
        val distribution = ui.selector(form, "Distribuição das linhas", listOf("Padrão", "Compacta", "Ajustar à altura"), distributions.indexOf(current.homeDistribution))
        ui.append(form, ui.label("Compacta aproxima as fileiras sem reduzir ícones ou fontes. Ajustar à altura distribui as células na área disponível. A grade continua rolável se não couber. As posições salvas não mudam.", 13f, true))
        form.addView(ui.heading("Margens da área de trabalho"))
        val margins = LauncherLayoutPolicy.margins
        val marginLabels = margins.map { if (it == LauncherLayoutPolicy.AUTO_MARGIN) "Automático" else "$it dp" }
        val horizontalMargin = ui.selector(form, "Margem lateral", marginLabels, margins.indexOf(current.homeHorizontalMargin))
        val verticalMargin = ui.selector(form, "Margem superior e inferior", marginLabels, margins.indexOf(current.homeVerticalMargin))
        ui.append(form, ui.label("0 dp remove apenas a margem extra. As barras do Android continuam reservadas.", 13f, true))
        form.addView(ui.heading("Ícones e nomes"))
        val icons = ui.selector(form, "Tamanho dos ícones", dimensions(sizes), sizes.indexOf(current.iconSize))
        val labels = ui.switch(form, "Mostrar nomes dos favoritos", current.showLabels)
        val homeLabel = ui.selector(form, "Tamanho dos nomes", labelSizes.map { "$it sp" }, labelSizes.indexOf(current.homeLabelSize))
        homeLabel.isEnabled = labels.isChecked
        labels.setOnCheckedChangeListener { _, checked -> homeLabel.isEnabled = checked }
        val indicatorForm = ui.column().apply { visibility = View.GONE }
        ui.append(form, ui.navigationRow("●", "Indicador de páginas", "Visibilidade, estilo, tamanho e posição") {
            indicatorForm.visibility = if (indicatorForm.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        })
        ui.append(form, indicatorForm)
        val homeTransition = ui.selector(form, "Transição entre páginas da HOME", listOf("Sem animação", "Desvanecer", "Deslizar", "Zoom suave"), LauncherGridPolicy.transitions.indexOf(current.homeTransition))
        val indicator = LauncherPageIndicatorPolicy
        val pageVisibility = ui.selector(indicatorForm, "Visibilidade", listOf("Automático", "Sempre", "Oculto"), indicator.visibility.indexOf(current.pageIndicatorVisibility))
        val pageStyle = ui.selector(indicatorForm, "Estilo do indicador", listOf("Padrão", "Pontos", "Numérico", "Número e pontos"), indicator.styles.indexOf(current.pageIndicatorStyle))
        val pageSize = ui.selector(indicatorForm, "Tamanho do indicador", indicator.sizes.map { "$it sp" }, indicator.sizes.indexOf(current.pageIndicatorSize))
        val pagePosition = ui.selector(indicatorForm, "Posição", listOf("Abaixo da grade", "Acima da grade"), indicator.positions.indexOf(current.pageIndicatorPosition))
        val pageAlignment = ui.selector(indicatorForm, "Alinhamento", listOf("Centro", "Início", "Fim"), indicator.alignments.indexOf(current.pageIndicatorAlignment))
        val pagePreview = ui.label("", 14f, true)
        ui.append(indicatorForm, pagePreview)
        fun previewIndicator() {
            val hidden = indicator.visibility[pageVisibility.selectedItemPosition] == "hidden"
            pagePreview.text = if (hidden) "Prévia: oculto" else indicator.text(indicator.styles[pageStyle.selectedItemPosition], current.desktop, 1, 3)
            pagePreview.textSize = indicator.sizes[pageSize.selectedItemPosition].toFloat()
            pagePreview.gravity = when (indicator.alignments[pageAlignment.selectedItemPosition]) {
                "start" -> android.view.Gravity.START
                "end" -> android.view.Gravity.END
                else -> android.view.Gravity.CENTER
            }
            listOf(pageStyle, pageSize, pagePosition, pageAlignment).forEach { it.isEnabled = !hidden }
        }
        val previewListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { previewIndicator() }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        listOf(pageVisibility, pageStyle, pageSize, pagePosition, pageAlignment).forEach { it.onItemSelectedListener = previewListener }
        previewIndicator()
        ui.append(indicatorForm, ui.label("Exemplo com três páginas. Oculto mantém o acesso pelo menu de páginas e pelos gestos configurados na área de trabalho limpa. Durante a organização o indicador reaparece.", 13f, true))
        form.addView(ui.heading("Fundos e transparência"))
        val homeOpacity = opacity(ui, form, "Fundo dos atalhos da HOME", LauncherOpacityPolicy.home, current.homeTileOpacity)
        val folderOpacity = opacity(ui, form, "Fundo da pasta aberta", LauncherOpacityPolicy.folder, current.folderOpacity)
        ui.append(form, ui.label("0% deixa os atalhos sem fundo. A pasta aberta mantém o fundo parcialmente opaco para facilitar a leitura.", 13f, true))
        form.addView(ui.heading("Estilo e papel de parede"))
        val desktop = ui.switch(form, "Área de trabalho limpa", current.desktop)
        val style = ui.selector(form, "Estilo do layout", listOf("Painel", "Compacto"), styles.indexOf(current.layoutStyle))
        val battery = ui.switch(form, "Mostrar cartão de bateria", current.showBattery)
        val wallpaper = ui.switch(form, "Usar papel de parede do Android", current.systemWallpaper)
        val shade = ui.selector(form, "Escurecimento do papel de parede", shades.map { "$it%" }, shades.indexOf(current.wallpaperShade))
        fun refresh() {
            horizontalMargin.isEnabled = desktop.isChecked
            verticalMargin.isEnabled = desktop.isChecked
            distribution.isEnabled = desktop.isChecked
            homeRows.isEnabled = !desktop.isChecked || distribution.selectedItemPosition != 1
            battery.isEnabled = !desktop.isChecked
            wallpaper.isEnabled = desktop.isChecked; shade.isEnabled = desktop.isChecked && wallpaper.isChecked
        }
        distribution.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { refresh() }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        desktop.setOnCheckedChangeListener { _, _ -> refresh() }
        wallpaper.setOnCheckedChangeListener { _, _ -> refresh() }
        refresh()
        return { current.copy(iconSize = sizes[icons.selectedItemPosition], homeColumns = columns[home.selectedItemPosition],
            homeRows = rows[homeRows.selectedItemPosition], homeGap = current.homeGap,
            homeHorizontalGap = gaps[horizontalGap.selectedItemPosition], homeVerticalGap = gaps[verticalGap.selectedItemPosition],
            homeDistribution = distributions[distribution.selectedItemPosition],
            homeTransition = LauncherGridPolicy.transitions[homeTransition.selectedItemPosition],
            homeHorizontalMargin = margins[horizontalMargin.selectedItemPosition], homeVerticalMargin = margins[verticalMargin.selectedItemPosition],
            pageIndicatorVisibility = indicator.visibility[pageVisibility.selectedItemPosition],
            pageIndicatorStyle = indicator.styles[pageStyle.selectedItemPosition], pageIndicatorSize = indicator.sizes[pageSize.selectedItemPosition],
            pageIndicatorPosition = indicator.positions[pagePosition.selectedItemPosition], pageIndicatorAlignment = indicator.alignments[pageAlignment.selectedItemPosition],
            homeTileOpacity = LauncherOpacityPolicy.home[homeOpacity.selectedItemPosition],
            folderOpacity = LauncherOpacityPolicy.folder[folderOpacity.selectedItemPosition],
            showLabels = labels.isChecked, homeLabelSize = labelSizes[homeLabel.selectedItemPosition],
            layoutStyle = styles[style.selectedItemPosition], desktop = desktop.isChecked,
            showBattery = battery.isChecked, systemWallpaper = wallpaper.isChecked, wallpaperShade = shades[shade.selectedItemPosition]) }
    }

    private fun drawer(ui: LauncherSettingsUi, form: LinearLayout, current: LauncherAppearance, drawerInfo: String?): () -> LauncherAppearance {
        val sizes = LauncherAppearance.sizes
        val columns = LauncherAppearance.columns
        val rows = LauncherGridPolicy.rows
        val gaps = LauncherGridPolicy.gaps
        val labelSizes = LauncherGridPolicy.labelSizes
        form.addView(ui.heading("Layout e rolagem"))
        val mode = ui.selector(form, "Modo da gaveta", listOf("Grade vertical", "Grade horizontal por páginas", "Lista vertical"), LauncherGridPolicy.modes.indexOf(current.drawerMode))
        val summary = ui.label("", 13f, true).apply { setPadding(ui.dp(8), ui.dp(4), ui.dp(8), ui.dp(8)) }
        form.addView(summary)
        val loop = ui.switch(form, "Rolagem infinita (circular)", current.drawerLoop)
        ui.append(form, ui.label("Na horizontal, a última página retorna à primeira. Na vertical, faça um novo gesto após chegar ao limite. Se tudo cabe na tela, nada muda.", 13f, true))
        val drawer = ui.selector(form, "Colunas", limits(columns, "colunas"), columns.indexOf(current.drawerColumns))
        val drawerRows = ui.selector(form, "Linhas", rows.map { if (it == 0) "Automático (ajustar à tela)" else "$it linhas" }, rows.indexOf(current.drawerRows))
        if (drawerInfo != null) ui.append(form, ui.status(drawerInfo))
        val drawerGap = ui.selector(form, "Espaçamento", dimensions(gaps), gaps.indexOf(current.drawerGap))
        fun refreshMode() {
            val selected = LauncherGridPolicy.modes[mode.selectedItemPosition.coerceIn(LauncherGridPolicy.modes.indices)]
            val grid = selected != "list"
            drawer.isEnabled = grid; drawerRows.isEnabled = grid
            summary.text = when (selected) {
                "horizontal" -> "Deslize para os lados entre páginas. A grade se ajusta à altura disponível."
                "list" -> "Uma coluna com ícone e nome; role para baixo."
                else -> "Role a grade para cima ou para baixo. Linhas ajustam a densidade da tela."
            }
        }
        mode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = refreshMode()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        refreshMode()
        form.addView(ui.heading("Ícones e nomes"))
        val drawerIcons = ui.selector(form, "Tamanho dos ícones", dimensions(sizes), sizes.indexOf(current.drawerIconSize))
        val drawerLabel = ui.selector(form, "Tamanho dos nomes", labelSizes.map { "$it sp" }, labelSizes.indexOf(current.drawerLabelSize))
        form.addView(ui.heading("Fundo da gaveta"))
        val drawerOpacity = opacity(ui, form, "Opacidade do fundo", LauncherOpacityPolicy.drawer, current.drawerOpacity)
        drawerOpacity.isEnabled = current.desktop && current.systemWallpaper
        ui.append(form, ui.label("A transparência da gaveta usa o papel de parede do Android quando a HOME limpa e o papel de parede estão ativos. 100% mantém o fundo do tema.", 13f, true))
        form.addView(ui.heading("Animação"))
        val transition = ui.selector(form, "Transição ao abrir ou fechar", listOf("Sem animação", "Desvanecer", "Deslizar", "Zoom suave"), LauncherGridPolicy.transitions.indexOf(current.drawerTransition))
        ui.append(form, ui.label("Anima apenas a grade da tela de destino. Respeita a opção de remover animações do Android. Ao tocar ou arrastar, a grade volta imediatamente à posição normal.", 13f, true))
        form.addView(ui.heading("Pesquisa e navegação"))
        ui.append(form, ui.helpRow("Como pesquisar aplicativos", "Busca local e índice A–Z") {
            ui.help("Pesquisa na gaveta", "Digite o nome do aplicativo ou do pacote. A busca ignora acentos e combina palavras. Use × para limpar ou A–Z para ir à letra desejada. A lista principal mostra ícone e nome.")
        })
        return { current.copy(drawerColumns = columns[drawer.selectedItemPosition], drawerRows = rows[drawerRows.selectedItemPosition],
            drawerIconSize = sizes[drawerIcons.selectedItemPosition], drawerMode = LauncherGridPolicy.modes[mode.selectedItemPosition],
            drawerGap = gaps[drawerGap.selectedItemPosition], drawerLabelSize = labelSizes[drawerLabel.selectedItemPosition],
            drawerTransition = LauncherGridPolicy.transitions[transition.selectedItemPosition], drawerLoop = loop.isChecked,
            drawerOpacity = LauncherOpacityPolicy.drawer[drawerOpacity.selectedItemPosition]) }
    }

    private fun dock(ui: LauncherSettingsUi, form: LinearLayout, current: LauncherAppearance): () -> LauncherAppearance {
        val gaps = LauncherGridPolicy.gaps
        val labelSizes = LauncherGridPolicy.labelSizes
        val dockSizes = LauncherGridPolicy.dockSizes
        form.addView(ui.heading("Visibilidade e fundo"))
        val dock = ui.switch(form, "Mostrar dock", current.showDock)
        val dockBackground = ui.switch(form, "Fundo do dock", current.dockBackground)
        val dockOpacity = opacity(ui, form, "Opacidade do fundo do dock", LauncherOpacityPolicy.dock, current.dockOpacity)
        form.addView(ui.heading("Ícones e nomes"))
        val dockLabels = ui.switch(form, "Mostrar nomes no dock", current.dockLabels)
        val dockIcons = ui.selector(form, "Tamanho dos ícones do dock", dockSizes.map { if (it == 0) "Automático (HOME até 48 dp)" else "$it dp" }, dockSizes.indexOf(current.dockIconSize))
        val dockGap = ui.selector(form, "Espaçamento do dock", dimensions(gaps), gaps.indexOf(current.dockGap))
        val dockLabel = ui.selector(form, "Tamanho dos nomes do dock", labelSizes.map { "$it sp" }, labelSizes.indexOf(current.dockLabelSize))
        fun refresh() {
            dockLabels.isEnabled = dock.isChecked
            dockIcons.isEnabled = dock.isChecked; dockGap.isEnabled = dock.isChecked
            dockBackground.isEnabled = dock.isChecked
            dockOpacity.isEnabled = dock.isChecked && dockBackground.isChecked
            dockLabel.isEnabled = dock.isChecked && dockLabels.isChecked
        }
        dock.setOnCheckedChangeListener { _, _ -> refresh() }
        dockLabels.setOnCheckedChangeListener { _, _ -> refresh() }
        dockBackground.setOnCheckedChangeListener { _, _ -> refresh() }
        refresh()
        return { current.copy(showDock = dock.isChecked,
            dockLabels = dockLabels.isChecked, dockIconSize = dockSizes[dockIcons.selectedItemPosition],
            dockGap = gaps[dockGap.selectedItemPosition], dockLabelSize = labelSizes[dockLabel.selectedItemPosition],
            dockBackground = dockBackground.isChecked, dockOpacity = LauncherOpacityPolicy.dock[dockOpacity.selectedItemPosition]) }
    }

    private fun icons(activity: Activity, ui: LauncherSettingsUi, form: LinearLayout, current: LauncherAppearance,
                      previewApps: List<LauncherApp>, onPreview: (LauncherIcons) -> Unit): () -> LauncherAppearance {
        form.addView(ui.heading("Pacote de ícones"))
        val packs = LauncherIconPack.installed(activity).toMutableList()
        if (current.iconPack.isNotEmpty() && packs.none { it.first == current.iconPack }) packs.add(current.iconPack to "Pacote salvo (indisponível)")
        val pack = ui.selector(form, "Pacote de ícones", listOf("Ícones do Android") + packs.map { it.second }, packs.indexOfFirst { it.first == current.iconPack } + 1)
        val samples = previewApps.filter { it.component.packageName != activity.packageName }.take(3)
        form.addView(ui.heading("Prévia dos ícones"))
        val strip = LinearLayout(ui.context).apply { gravity = android.view.Gravity.CENTER }
        val images = samples.map { app ->
            val tile = ui.column().apply { gravity = android.view.Gravity.CENTER }
            val image = android.widget.ImageView(ui.context).apply { contentDescription = app.label }
            tile.addView(image, LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)))
            tile.addView(ui.label(app.label, 12f).apply {
                gravity = android.view.Gravity.CENTER; maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            })
            strip.addView(tile, LinearLayout.LayoutParams(0, -2, 1f))
            image
        }
        ui.append(form, strip)
        if (samples.isEmpty()) ui.append(form, ui.label("Nenhum aplicativo disponível para prévia.", 13f, true))
        fun selectedPack() = packs.getOrNull(pack.selectedItemPosition - 1)?.first.orEmpty()
        val summary = ui.label("", 13f, true)
        ui.append(form, summary)
        var lastPack: String? = null
        val reportWorker = java.util.concurrent.Executors.newSingleThreadExecutor()
        var report: java.util.concurrent.Future<*>? = null
        form.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) { report?.cancel(true); reportWorker.shutdownNow() }
        })
        fun renderPreview() {
            val selected = selectedPack()
            if (lastPack == selected) return
            lastPack = selected
            report?.cancel(true)
            summary.text = if (selected.isEmpty()) "Ícones originais do Android" else "Verificando associações…"
            if (selected.isNotEmpty() && !reportWorker.isShutdown) {
                val targets = previewApps.filter { it.module == null }.map { it.component }.distinct()
                report = reportWorker.submit {
                    val result = runCatching { LauncherIconPack(activity.applicationContext, selected).counts(targets) }.getOrNull()
                    activity.runOnUiThread {
                        if (!activity.isDestroyed && lastPack == selected && !reportWorker.isShutdown) {
                            summary.text = result?.let { "Correspondências exatas: ${it.first} · Por pacote: ${it.second} · Sem associação: ${it.third}. Personalizações individuais têm prioridade." } ?: "Não foi possível conferir o pacote."
                        }
                    }
                }
            }
            if (samples.isEmpty()) return
            val loader = LauncherIcons(activity, ui.dp(48).coerceIn(1, LauncherIconRasterPolicy.MAX_PIXELS), selected)
            onPreview(loader)
            samples.zip(images).forEach { (app, image) -> loader.bind(image, app.component) }
        }
        pack.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = renderPreview()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        renderPreview()
        return { current.copy(iconPack = selectedPack()) }
    }
    private fun opacity(ui: LauncherSettingsUi, form: LinearLayout, title: String, values: List<Int>, selected: Int) =
        ui.selector(form, title, values.map { if (it == LauncherOpacityPolicy.AUTO) "Automático" else "$it% opaco" }, values.indexOf(selected))

    private fun limits(values: List<Int>, unit: String) = values.map { if (it == 0) "Automático" else "$it $unit (até)" }
    private fun dimensions(values: List<Int>) = values.map { if (it == 0) "Automático" else "$it dp" }
}
