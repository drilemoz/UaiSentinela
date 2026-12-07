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
        val themes = LauncherAppearance.themes
        val sizes = LauncherAppearance.sizes
        val columns = LauncherAppearance.columns
        val theme = choice("Tema do launcher", listOf("Mesmo do Sentinela", "Sistema", "Claro", "Escuro"), themes.indexOf(current.theme))
        val styles = LauncherLayoutPolicy.styles
        val style = choice("Estilo da tela inicial", listOf("Painel", "Compacto"), styles.indexOf(current.layoutStyle))
        val icons = choice("Tamanho dos ícones", sizes.map { "$it dp" }, sizes.indexOf(current.iconSize))
        val columnLabels = columns.map { if (it == 0) "Automático" else "$it colunas (até)" }
        val home = choice("Colunas dos favoritos", columnLabels, columns.indexOf(current.homeColumns))
        val drawer = choice("Colunas da gaveta", columnLabels, columns.indexOf(current.drawerColumns))
        val labels = toggle("Mostrar nomes dos favoritos", current.showLabels)
        val dock = toggle("Mostrar dock", current.showDock)
        val dockLabels = toggle("Mostrar nomes no dock", current.dockLabels)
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
                onSave(LauncherAppearance(themes[theme.selectedItemPosition], sizes[icons.selectedItemPosition],
                    columns[home.selectedItemPosition], columns[drawer.selectedItemPosition], labels.isChecked,
                    dock.isChecked, dockLabels.isChecked, dockBackground.isChecked, battery.isChecked, styles[style.selectedItemPosition], desktop.isChecked,
                    wallpaper.isChecked, shades[shade.selectedItemPosition]))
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
