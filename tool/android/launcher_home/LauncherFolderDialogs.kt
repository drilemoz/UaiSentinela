package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.widget.Toast

/** Folder UI owns its dialogs; storage remains in LauncherFolders. Resolve members again at action time. */
internal class LauncherFolderDialogs(
    private val activity: Activity,
    private val folders: LauncherFolders,
    private val currentDesign: () -> LauncherDesign,
    private val currentApps: () -> Map<ComponentName, LauncherApp>,
    private val folderOpacity: () -> Int,
    private val canChoose: () -> Boolean,
    private val displayName: (LauncherApp) -> String,
    private val onRefresh: () -> Unit,
    private val onLaunch: (LauncherApp) -> Unit,
    private val onActions: (LauncherApp, String) -> Unit
) {
    private val design get() = currentDesign()
    private val appsByComponent get() = currentApps()
    private fun currentMember(id: String, row: LauncherAppNamesDialog.Item): LauncherApp? {
        if (folders.all().none { it.id == id && row.key in it.members }) return null
        return row.component?.let { appsByComponent[it] }
    }

    fun folderNameDialog(existing: LauncherFolder? = null, app: LauncherApp? = null) {
        val ui = LauncherSettingsUi(activity, design)
        val input = ui.textField("Nome da pasta").apply {
            contentDescription = "Nome da pasta"
            filters = arrayOf(android.text.InputFilter.LengthFilter(LauncherFolderPolicy.MAX_NAME))
            setText(existing?.name.orEmpty())
            setSelection(text.length)
        }
        val dialog = AlertDialog.Builder(ui.context)
            .setTitle(if (existing == null) "Nova pasta" else "Renomear pasta")
            .setView(ui.column().apply {
                setPadding(ui.dp(16), ui.dp(8), ui.dp(16), ui.dp(8)); addView(input)
            }).setNegativeButton("Cancelar", null).setPositiveButton("Salvar", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = input.text.toString()
                if (app != null && app.component !in appsByComponent) {
                    input.error = "Aplicativo indisponível"
                    return@setOnClickListener
                }
                val ok = if (existing == null) folders.create(name, app?.component) else folders.rename(existing.id, name)
                if (ok) { dialog.dismiss(); onRefresh() }
                else input.error = "Nome inválido, repetido ou limite de 12 pastas atingido"
            }
        }
        dialog.show(); ui.style(dialog)
    }

    fun addToFolder(app: LauncherApp) {
        val ui = LauncherSettingsUi(activity, design)
        val values = folders.all()
        val options = values.map { "${it.name} (${it.members.size})" } + "Criar nova pasta"
        ui.choices("Adicionar ${app.label} à pasta", options, symbol = { if (it == values.size) "+" else "▱" }) { which ->
                if (which == values.size) folderNameDialog(app = app)
                else if (folders.add(values[which].id, app.component)) {
                    onRefresh()
                    Toast.makeText(activity, "Atalho na pasta ${values[which].name}", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(activity, "Pasta cheia ou indisponível", Toast.LENGTH_SHORT).show()
            }
    }

    private fun folderItems(folder: LauncherFolder): List<LauncherAppNamesDialog.Item> = folder.members.map { key ->
        val component = ComponentName.unflattenFromString(key)
        val app = component?.let { appsByComponent[it] }
        LauncherAppNamesDialog.Item(key, app?.label ?: "Aplicativo indisponível", app?.component)
    }

    fun openFolder(id: String, asGrid: Boolean = true) {
        val ui = LauncherSettingsUi(activity, design)
        val folder = folders.all().firstOrNull { it.id == id } ?: return
        if (folder.members.isEmpty()) {
            ui.show(AlertDialog.Builder(ui.context).setTitle(folder.name)
                .setMessage("Pasta vazia. Pressione um aplicativo na gaveta e escolha Adicionar à pasta.")
                .setNeutralButton("Organizar") { _, _ -> manageFolder(id) }.setNegativeButton("Fechar", null), folderOpacity())
            return
        }
        LauncherAppNamesDialog.showItems(activity, design, folderItems(folder), folder.name, "Organizar", { manageFolder(id) },
            onLongPress = { row -> currentMember(id, row)?.let { onActions(it, id) } }, backgroundOpacity = folderOpacity(), folderGrid = asGrid) { row ->
            val app = currentMember(id, row)
            LauncherInteractionTrace.record(if (app != null) LauncherInteractionHistory.Event.FOLDER_CLICK else LauncherInteractionHistory.Event.FOLDER_MISSING, LauncherInteractionHistory.Surface.FOLDER)
            if (app != null) onLaunch(app)
            else Toast.makeText(activity, "Aplicativo indisponível", Toast.LENGTH_SHORT).show()
        }
    }

    private fun chooseFolderApp(id: String) {
        if (!canChoose()) return
        val folder = folders.all().firstOrNull { it.id == id } ?: return
        val candidates = appsByComponent.values.filter { it.component.flattenToString() !in folder.members }
        if (folder.members.size >= LauncherFolderPolicy.MAX_MEMBERS || candidates.isEmpty()) return
        LauncherAppNamesDialog.show(activity, design, candidates.map { it.copy(label = displayName(it)) }, "Adicionar a ${folder.name}") { app ->
            if (app.component in appsByComponent) {
                if (folders.add(id, app.component)) onRefresh()
                else Toast.makeText(activity, "Pasta cheia ou indisponível", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun reorderFolder(id: String) {
        val folder = folders.all().firstOrNull { it.id == id } ?: return
        val rows = folderItems(folder)
        if (rows.size < 2) return
        val ui = LauncherSettingsUi(activity, design)
        ui.choices("Ordenar ${folder.name}", rows.mapIndexed { index, row -> "${index + 1}. ${row.label}" }, negative = "Voltar", onNegative = { manageFolder(id) }) { index ->
            val row = rows[index]
            val positions = rows.indices.filter { it != index }
            ui.choices("Mover ${row.label} para", positions.map { "Posição ${it + 1}" }, negative = "Voltar", onNegative = { reorderFolder(id) }) { choice ->
                if (folders.reorder(id, folder.members, row.key, positions[choice])) {
                    onRefresh(); reorderFolder(id)
                } else Toast.makeText(activity, "Pasta alterada. Abra novamente.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun manageFolder(id: String) {
        val ui = LauncherSettingsUi(activity, design)
        val values = folders.all()
        val folder = values.firstOrNull { it.id == id } ?: return
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        actions.add("Abrir pasta" to { openFolder(id) })
        if (folder.members.isNotEmpty()) actions.add("Abrir em lista" to { openFolder(id, asGrid = false) })
        if (folder.members.size > 1) actions.add("Ordenar aplicativos" to { reorderFolder(id) })
        actions.add("Renomear" to { folderNameDialog(existing = folder) })
        if (folder.members.size < LauncherFolderPolicy.MAX_MEMBERS) actions.add("Adicionar aplicativo" to { chooseFolderApp(id) })
        if (folder.members.isNotEmpty()) actions.add("Remover atalho" to {
            LauncherAppNamesDialog.showItems(activity, design, folderItems(folder), "Remover atalho de ${folder.name}") { row ->
                if (folders.remove(id, row.key)) onRefresh(); manageFolder(id)
            }
        })
        val index = values.indexOf(folder)
        if (index > 0) actions.add("Mover pasta para antes" to { folders.move(id, -1); onRefresh() })
        if (index < values.lastIndex) actions.add("Mover pasta para depois" to { folders.move(id, 1); onRefresh() })
        actions.add("Excluir pasta" to {
            AlertDialog.Builder(ui.context).setTitle("Excluir ${folder.name}?")
                .setMessage("A pasta e os atalhos dentro dela serão removidos da tela inicial. Nenhum aplicativo será desinstalado; os demais atalhos e o dock serão preservados.")
                .setPositiveButton("Excluir") { _, _ -> folders.delete(id); onRefresh() }
                .setNegativeButton("Cancelar", null).show().also(ui::style)
        })
        ui.choices(folder.name, actions.map { it.first }, negative = "Fechar") { which ->
            actions[which].second()
        }
    }

}
