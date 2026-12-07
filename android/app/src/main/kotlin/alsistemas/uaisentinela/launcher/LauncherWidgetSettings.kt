package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

/** Separate preferences; restoring appearance never changes widget choices. */
internal object LauncherWidgetSettings {
    private const val FILE = "launcher_widgets"

    fun read(context: Context): LauncherWidgetConfig {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return LauncherWidgetPolicy.decode(
            runCatching { prefs.getString("widget", "none") }.getOrNull(),
            runCatching { prefs.getString("shortcuts", "") }.getOrNull()
        )
    }

    fun save(context: Context, config: LauncherWidgetConfig) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString("widget", config.widget.id)
            .putString("shortcuts", LauncherWidgetPolicy.encode(config)).apply()
    }

    fun show(activity: Activity, current: LauncherWidgetConfig, onSave: (LauncherWidgetConfig) -> Unit) {
        fun dp(value: Int) = LauncherDesign.dp(activity, value)
        val form = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), dp(12))
        }
        val choices = HomeWidget.values().toList()
        form.addView(TextView(activity).apply { text = "Widget interno da tela inicial" })
        val widget = Spinner(activity).apply {
            adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, choices.map { it.label }).also {
                it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            setSelection(choices.indexOf(current.widget))
            contentDescription = "Escolher widget"
            minimumHeight = dp(48)
        }
        form.addView(widget, LinearLayout.LayoutParams(-1, -2))
        form.addView(TextView(activity).apply {
            text = "Atalhos rápidos (até ${LauncherWidgetPolicy.MAX_SHORTCUTS})"
            setPadding(0, dp(12), 0, dp(4))
        })
        val checks = HomeShortcut.values().map { shortcut ->
            shortcut to CheckBox(activity).apply {
                text = shortcut.label
                isChecked = shortcut in current.shortcuts
                minimumHeight = dp(48)
                form.addView(this, LinearLayout.LayoutParams(-1, -2))
            }
        }
        val dialog = AlertDialog.Builder(activity).setTitle("Widgets e atalhos")
            .setView(ScrollView(activity).apply { addView(form) })
            .setPositiveButton("Salvar", null)
            .setNeutralButton("Limpar", null)
            .setNegativeButton("Cancelar", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                widget.setSelection(0)
                checks.forEach { (_, box) -> box.isChecked = false }
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                // Keep existing order for retained shortcuts, append new ones in display order.
                val selected = checks.filter { it.second.isChecked }.map { it.first }
                if (!LauncherWidgetPolicy.canSave(selected)) {
                    Toast.makeText(activity, "Selecione até quatro atalhos", Toast.LENGTH_SHORT).show()
                } else {
                    val order = (current.shortcuts.filter { it in selected } + selected).distinct()
                    onSave(LauncherWidgetConfig(choices[widget.selectedItemPosition], order))
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }
}
