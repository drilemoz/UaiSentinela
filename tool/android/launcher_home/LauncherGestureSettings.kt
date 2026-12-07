package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView

internal object LauncherGestureSettings {
    const val FILE = "launcher_gestures"
    fun action(context: Context, direction: HomeDirection): HomeAction = LauncherGesturePolicy.decode(direction,
        runCatching { context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(direction.name, null) }.getOrNull())
    fun show(activity: Activity) {
        val body = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 8, 24, 8) }
        val options = HomeAction.values()
        val controls = HomeDirection.values().map { direction ->
            body.addView(TextView(activity).apply { text = direction.label; textSize = 15f })
            val spinner = Spinner(activity).apply {
                adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_dropdown_item, options.map { it.label })
                setSelection(options.indexOf(action(activity, direction)))
            }
            body.addView(spinner)
            direction to spinner
        }
        val prefs = activity.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        AlertDialog.Builder(activity).setTitle("Gestos da área de trabalho")
            .setView(android.widget.ScrollView(activity).apply { addView(body) })
            .setPositiveButton("Salvar") { _, _ ->
                val edit = prefs.edit()
                controls.forEach { (direction, spinner) -> edit.putString(direction.name, options[spinner.selectedItemPosition.coerceIn(options.indices)].name) }
                edit.apply()
            }.setNeutralButton("Restaurar padrões") { _, _ -> prefs.edit().clear().apply() }
            .setNegativeButton("Cancelar", null).show()
    }
}
