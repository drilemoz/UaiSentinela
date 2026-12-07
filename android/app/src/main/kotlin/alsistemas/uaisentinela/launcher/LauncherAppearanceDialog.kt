package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView

/** Staged changes: cancel does not persist; reset only restores visual preferences. */
internal object LauncherAppearanceDialog {
    fun show(activity: Activity, current: LauncherAppearance, onSave: (LauncherAppearance) -> Unit) {
        fun dp(value: Int) = LauncherDesign.dp(activity, value)
        val form = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), dp(12))
        }
        fun choice(title: String, options: List<String>, selected: Int): Spinner {
            form.addView(TextView(activity).apply {
                text = title
                setPadding(0, dp(12), 0, dp(4))
            })
            return Spinner(activity).apply {
                adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, options).also {
                    it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                setSelection(selected.coerceIn(options.indices))
                minimumHeight = dp(48)
                contentDescription = title
                form.addView(this, LinearLayout.LayoutParams(-1, -2))
            }
        }
        fun toggle(title: String, selected: Boolean) = CheckBox(activity).apply {
            text = title
            isChecked = selected
            minimumHeight = dp(48)
            form.addView(this, LinearLayout.LayoutParams(-1, -2))
        }
        val sizes = LauncherAppearance.sizes
        val columns = LauncherAppearance.columns
        form.addView(TextView(activity).apply {
            text = "Tema e cores são definidos nos ajustes gerais do Sentinela."
            setPadding(0, dp(8), 0, dp(8))
        })
        val styles = LauncherLayoutPolicy.styles
        val style = choice("Estilo da tela inicial", listOf("Painel", "Compacto"), styles.indexOf(current.layoutStyle))
        val icons = choice("Tamanho dos ícones da HOME", sizes.map { "$it dp" }, sizes.indexOf(current.iconSize))
        val columnLabels = columns.map { if (it == 0) "Automático" else "$it colunas (até)" }
        val home = choice("Colunas dos favoritos", columnLabels, columns.indexOf(current.homeColumns))
        val drawer = choice("Colunas da gaveta", columnLabels, columns.indexOf(current.drawerColumns))
        val drawerIcons = choice("Tamanho dos ícones da gaveta", sizes.map { "$it dp" }, sizes.indexOf(current.drawerIconSize))
        val mode = choice("Organização da gaveta", listOf("Grade vertical", "Grade horizontal por páginas", "Lista vertical"), LauncherGridPolicy.modes.indexOf(current.drawerMode))
        val rowLabels = LauncherGridPolicy.rows.map { if (it == 0) "Automático" else "$it linhas (até)" }
        val homeRows = choice("Linhas da HOME", rowLabels, LauncherGridPolicy.rows.indexOf(current.homeRows))
        val drawerRows = choice("Linhas da gaveta", rowLabels, LauncherGridPolicy.rows.indexOf(current.drawerRows))
        val packs = LauncherIconPack.installed(activity).toMutableList()
        if (current.iconPack.isNotEmpty() && packs.none { it.first == current.iconPack }) packs.add(current.iconPack to "Pacote indisponível (${current.iconPack})")
        val pack = choice("Pacote de ícones", listOf("Ícones do Android") + packs.map { it.second }, packs.indexOfFirst { it.first == current.iconPack } + 1)
        val gaps = LauncherGridPolicy.gaps
        val gapLabels = gaps.map { if (it == 0) "Automático" else "$it dp" }
        val labelSizes = LauncherGridPolicy.labelSizes
        val labelOptions = labelSizes.map { "$it sp" }
        val homeGap = choice("Espaçamento da HOME", gapLabels, gaps.indexOf(current.homeGap))
        val drawerGap = choice("Espaçamento da gaveta", gapLabels, gaps.indexOf(current.drawerGap))
        val homeLabel = choice("Tamanho dos nomes da HOME", labelOptions, labelSizes.indexOf(current.homeLabelSize))
        val drawerLabel = choice("Tamanho dos nomes da gaveta", labelOptions, labelSizes.indexOf(current.drawerLabelSize))
        val transition = choice("Transição da gaveta", listOf("Sem animação", "Desvanecer"), LauncherGridPolicy.transitions.indexOf(current.drawerTransition))
        val labels = toggle("Mostrar nomes dos favoritos", current.showLabels)
        val dock = toggle("Mostrar dock", current.showDock)
        val dockLabels = toggle("Mostrar nomes no dock", current.dockLabels)
        val dockSizes = LauncherGridPolicy.dockSizes
        val dockIcons = choice("Tamanho dos ícones do dock", dockSizes.map { if (it == 0) "Automático (HOME até 48 dp)" else "$it dp" }, dockSizes.indexOf(current.dockIconSize))
        val dockGap = choice("Espaçamento do dock", gapLabels, gaps.indexOf(current.dockGap))
        val dockLabel = choice("Tamanho dos nomes do dock", labelOptions, labelSizes.indexOf(current.dockLabelSize))
        val dockBackground = toggle("Fundo do dock", current.dockBackground)
        val desktop = toggle("Área de trabalho limpa (sem painel fixo)", current.desktop)
        val wallpaper = toggle("Usar papel de parede do Android (área de trabalho)", current.systemWallpaper)
        val shades = LauncherWallpaperPolicy.shades
        val shade = choice("Escurecimento do papel de parede", shades.map { "$it%" }, shades.indexOf(current.wallpaperShade))
        val battery = toggle("Mostrar cartão de bateria", current.showBattery)
        val scroll = ScrollView(activity).apply { addView(form) }
        AlertDialog.Builder(activity).setTitle("Aparência da tela inicial")
            .setView(scroll)
            .setPositiveButton("Salvar") { _, _ ->
                onSave(LauncherAppearance(current.theme, sizes[icons.selectedItemPosition],
                    columns[home.selectedItemPosition], columns[drawer.selectedItemPosition], labels.isChecked,
                    dock.isChecked, dockLabels.isChecked, dockBackground.isChecked, battery.isChecked, styles[style.selectedItemPosition], desktop.isChecked,
                    wallpaper.isChecked, shades[shade.selectedItemPosition],
                    LauncherGridPolicy.modes[mode.selectedItemPosition], sizes[drawerIcons.selectedItemPosition],
                    LauncherGridPolicy.rows[homeRows.selectedItemPosition], LauncherGridPolicy.rows[drawerRows.selectedItemPosition],
                    packs.getOrNull(pack.selectedItemPosition - 1)?.first.orEmpty(),
                    dockIconSize = dockSizes[dockIcons.selectedItemPosition],
                    homeGap = gaps[homeGap.selectedItemPosition], drawerGap = gaps[drawerGap.selectedItemPosition],
                    dockGap = gaps[dockGap.selectedItemPosition],
                    homeLabelSize = labelSizes[homeLabel.selectedItemPosition], drawerLabelSize = labelSizes[drawerLabel.selectedItemPosition],
                    dockLabelSize = labelSizes[dockLabel.selectedItemPosition],
                    drawerTransition = LauncherGridPolicy.transitions[transition.selectedItemPosition]))
            }
            .setNeutralButton("Restaurar") { _, _ ->
                AlertDialog.Builder(activity).setTitle("Restaurar aparência?")
                    .setMessage("Os favoritos e atalhos do dock serão preservados.")
                    .setPositiveButton("Restaurar") { _, _ -> onSave(LauncherAppearance()) }
                    .setNegativeButton("Cancelar", null).show()
            }
            .setNegativeButton("Cancelar", null).show()
    }
}
