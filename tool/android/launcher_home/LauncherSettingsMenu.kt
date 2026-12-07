package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Compact category navigation; actions remain owned by the HOME activity. */
internal object LauncherSettingsMenu {
    fun show(activity: Activity, design: LauncherDesign, groups: List<Pair<String, List<Int>>>, actions: List<String>, dispatch: (Int) -> Unit) {
        val glyphs = listOf("◈", "▦", "▤", "↔", "◷", "⚙", "◎")
        fun dp(n: Int) = LauncherDesign.dp(activity, n)
        val body = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(6), dp(12), dp(8)) }
        val dialog = AlertDialog.Builder(activity).setTitle("Configurações do launcher")
            .setView(ScrollView(activity).apply { addView(body) }).setNegativeButton("Fechar", null).create()
        groups.forEachIndexed { index, group ->
            body.addView(TextView(activity).apply {
                text = "${glyphs.getOrElse(index) { "•" }}   ${group.first}   ›"
                textSize = 16f; setTextColor(design.text); minHeight = dp(52)
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(6), dp(14), dp(6))
                background = design.interactive(activity, design.raised, radius = 14, outlined = false)
                isFocusable = true
                setOnClickListener {
                    dialog.dismiss()
                    AlertDialog.Builder(activity).setTitle(group.first)
                        .setItems(group.second.map { actions[it] }.toTypedArray()) { _, which -> dispatch(group.second[which]) }
                        .setNeutralButton("Voltar") { _, _ -> show(activity, design, groups, actions, dispatch) }
                        .setNegativeButton("Fechar", null).show()
                }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
        }
        dialog.show()
    }
}
