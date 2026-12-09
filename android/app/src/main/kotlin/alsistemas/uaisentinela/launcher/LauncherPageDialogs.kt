package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.widget.ScrollView
import android.widget.Toast

/** Page management dialogs. Activity supplies current state and workspace refresh actions. */
internal class LauncherPageDialogs(
    private val activity: Activity,
    private val favorites: LauncherFavorites,
    private val design: () -> LauncherDesign,
    private val appsByComponent: () -> Map<ComponentName, LauncherApp>,
    private val dragging: () -> Boolean,
    private val drawer: () -> Boolean,
    private val showDrawer: (Boolean) -> Unit,
    private val filterApps: () -> Unit,
    private val selectGridStart: () -> Unit,
    private val renderPages: () -> Unit,
    private val selectPage: (Int) -> Unit,
) {
    fun managePages() {
        if (dragging() || activity.isDestroyed) return
        if (drawer()) showDrawer(false)
        val count = favorites.pageCount()
        val ui = LauncherSettingsUi(activity, design())
        val form = ui.column().apply { setPadding(ui.dp(14), ui.dp(8), ui.dp(14), ui.dp(8)) }
        form.addView(ui.heading("Páginas da tela inicial ($count/${LauncherPagePolicy.MAX_PAGES})"))
        val dialog = AlertDialog.Builder(ui.context).setView(ScrollView(ui.context).apply { addView(form) })
            .setNegativeButton("Fechar", null).create()
        for (index in 0 until count) {
            val apps = favorites.components(index)
            val preview = apps.take(3).joinToString(", ") { appsByComponent()[it]?.label ?: "Aplicativo indisponível" }
            val detail = if (apps.isEmpty()) "Sem atalhos" else "${apps.size} atalhos · $preview${if (apps.size > 3) "…" else ""}"
            val state = (if (index == favorites.page()) " · atual" else "") + (if (index == 0) " · principal" else "")
            ui.append(form, ui.navigationRow("▦", "Página ${index + 1}$state", detail) {
                dialog.dismiss(); managePage(index)
            })
        }
        if (count < LauncherPagePolicy.MAX_PAGES) ui.append(form, ui.button("+ Criar página", style = LauncherSettingsUi.ActionStyle.PRIMARY) {
            dialog.dismiss()
            if (favorites.addPage()) { filterApps(); selectGridStart() }
            managePages()
        })
        ui.switch(form, "Rolagem circular", favorites.loopPages()).setOnCheckedChangeListener { _, checked ->
            favorites.setLoopPages(checked); renderPages()
        }
        dialog.show(); ui.style(dialog)
    }

    private fun managePage(index: Int) {
        val ui = LauncherSettingsUi(activity, design())
        if (dragging() || index !in 0 until favorites.pageCount()) return
        val count = favorites.pageCount()
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        actions.add("Abrir página" to { selectPage(index) })
        if (index > 1) actions.add("Mover para a esquerda" to { changePageOrder { favorites.movePage(index, index - 1) } })
        if (index in 1 until count - 1) actions.add("Mover para a direita" to { changePageOrder { favorites.movePage(index, index + 1) } })
        if (index > 0 && favorites.isPageEmpty(index)) actions.add("Excluir página vazia" to {
            AlertDialog.Builder(ui.context).setTitle("Excluir página ${index + 1}?")
                .setMessage("As outras páginas e seus atalhos serão preservados.")
                .setPositiveButton("Excluir") { _, _ -> changePageOrder { favorites.removePage(index) } }
                .setNegativeButton("Cancelar") { _, _ -> managePages() }.show().also(ui::style)
        })
        if (index == 0) actions.add("Página principal fixa (relógio)" to { managePages() })
        else if (!favorites.isPageEmpty(index)) actions.add("Para excluir, retire os atalhos primeiro" to { managePage(index) })
        ui.choices("Página ${index + 1}", actions.map { it.first }, negative = "Voltar", onNegative = { managePages() }) { which -> actions[which].second() }
    }

    private fun changePageOrder(change: () -> Boolean) {
        if (dragging() || drawer()) return
        if (change()) { filterApps(); selectGridStart() }
        else Toast.makeText(activity, "Não foi possível alterar a página.", Toast.LENGTH_SHORT).show()
        managePages()
    }

    fun transferToPage(app: LauncherApp, move: Boolean) {
        val ui = LauncherSettingsUi(activity, design())
        val pages = (0 until favorites.pageCount()).filter { it != favorites.page() }
        if (pages.isEmpty()) return
        ui.choices(if (move) "Mover ${app.label}" else "Fixar ${app.label} em outra página",
            pages.map { "Página ${it + 1} (${favorites.components(it).size}/24)" }, symbol = { "▤" }) { which ->
                if (favorites.transfer(app.component, pages[which], move)) {
                    filterApps()
                    Toast.makeText(activity, "Atalho na página ${pages[which] + 1}", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(activity, "Destino cheio, duplicado ou indisponível", Toast.LENGTH_SHORT).show()
            }
    }
}
