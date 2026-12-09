package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.view.View
import android.widget.LinearLayout

/** Clock dialogs own their draft; Activity supplies current state and commits placement. */
internal class LauncherClockEditors(
    private val activity: Activity,
    private val design: LauncherDesign,
    private val names: LauncherNames,
    private val surfaceWidth: Int,
    private val surfaceHeight: Int,
    private val saveClockPlacement: (LauncherClockConfig) -> Boolean,
    private val renderDesktopClock: () -> Unit,
    private val onPlacementSaved: () -> Unit
) {
    fun showClockStyleEditor() {
        val ui = LauncherSettingsUi(activity, design)
        val content = ui.column().apply { setPadding(ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8), ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8)) }
        val original = names.clockStyle()
        val preview = LauncherClockPreview(ui.context, design, surfaceWidth, surfaceHeight, names.clockConfig(), original, editable = false) { }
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
        lateinit var dialog: AlertDialog
        dialog = AlertDialog.Builder(ui.context).setCustomTitle(ui.dialogHeader("Aparência do relógio") { dialog.dismiss() })
            .setView(android.widget.ScrollView(ui.context).apply { addView(content) })
            .setPositiveButton("Salvar") { _, _ -> names.setClockStyle(draft()); renderDesktopClock() }
            .setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

    fun showClockEditor() {
        val config = names.clockConfig()
        val ui = LauncherSettingsUi(activity, design)
        val content = ui.column().apply { setPadding(ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8), ui.dp(LauncherDesign.SCREEN_MARGIN_DP), ui.dp(8)) }
        var draft = config
        var onPreviewChanged: (LauncherClockConfig) -> Unit = {}
        val preview = LauncherClockPreview(ui.context, design, surfaceWidth, surfaceHeight, config, names.clockStyle()) { next ->
            draft = next
            // Sliders are synced below after they have been created.
            onPreviewChanged(next)
        }
        content.addView(preview, LinearLayout.LayoutParams(-1, ui.dp(240)))
        content.addView(ui.status("A grade permanece fixa. Posicione o relógio em uma área livre."))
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
        lateinit var dialog: AlertDialog
        dialog = AlertDialog.Builder(ui.context).setCustomTitle(ui.dialogHeader("Ajustar relógio") { dialog.dismiss() }).setView(android.widget.ScrollView(ui.context).apply { addView(content) })
            .setPositiveButton("Salvar") { _, _ ->
                if (!saveClockPlacement(LauncherClockPolicy.normalize(draft.x, draft.y, draft.size))) return@setPositiveButton
                names.setClockVisible(true)
                onPlacementSaved()
            }.setNegativeButton("Cancelar", null).create()
        dialog.show(); ui.style(dialog)
    }

}
