package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView

internal object LauncherAppNamesDialog {
    fun show(activity: Activity, design: LauncherDesign, apps: List<LauncherApp>, title: String = "Nomes dos aplicativos", onSelect: (LauncherApp) -> Unit) {
        val ui = LauncherSettingsUi(activity, design)
        val root = ui.column().apply {
            setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)); isFocusableInTouchMode = true
        }
        val search = ui.searchField().apply { hint = "Buscar aplicativo"; contentDescription = "Buscar aplicativo" }
        root.addView(search)
        val count = ui.label("", 13f, true)
        root.addView(count)
        val loader = LauncherIcons(activity, ui.dp(40).coerceIn(1, 256))
        val collator = java.text.Collator.getInstance()
        val sorted = apps.sortedWith { a, b -> collator.compare(a.label, b.label) }
        var items = sorted
        val list = ListView(ui.context).apply { divider = null }
        val adapter = object : BaseAdapter() {
            override fun getCount() = items.size
            override fun getItem(position: Int) = items[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val row = convertView as? LinearLayout ?: LinearLayout(ui.context).apply {
                    gravity = Gravity.CENTER_VERTICAL; minimumHeight = ui.dp(56)
                    setPadding(ui.dp(8), ui.dp(6), ui.dp(8), ui.dp(6))
                    background = design.interactive(ui.context, design.raised, 12, false)
                    addView(ImageView(ui.context), LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)))
                    addView(ui.label("", 15f).apply { maxLines = 2 }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = ui.dp(12) })
                    addView(ui.label("›", 22f, true))
                }
                val app = getItem(position)
                (row.getChildAt(1) as TextView).text = app.label
                loader.bind(row.getChildAt(0) as ImageView, app.component)
                return row
            }
        }
        list.adapter = adapter
        val height = (activity.resources.displayMetrics.heightPixels * 0.42f).toInt().coerceAtLeast(ui.dp(120))
        root.addView(list, LinearLayout.LayoutParams(-1, height))
        fun filter() {
            val query = LauncherDrawerPolicy.normalize(search.text.toString().trim())
            items = sorted.filter { LauncherDrawerPolicy.normalize(it.label).contains(query) }
            count.text = if (items.isEmpty()) "Nenhum aplicativo encontrado" else "${items.size} aplicativos"
            adapter.notifyDataSetChanged()
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = filter()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        val dialog = AlertDialog.Builder(ui.context).setTitle(title).setView(root)
            .setNegativeButton("Fechar", null).create()
        list.setOnItemClickListener { _, _, position, _ ->
            items.getOrNull(position)?.let { dialog.dismiss(); onSelect(it) }
        }
        dialog.setOnDismissListener { loader.destroy() }
        filter(); root.requestFocus(); dialog.show(); ui.style(dialog)
    }
}
