package alsistemas.uaisentinela.launcher

/** Shared mapping of available app actions to the compact menu; does not own storage or navigation. */
internal object LauncherContextActions {
    fun build(actions: List<Pair<String, () -> Unit>>, module: Boolean, canHide: Boolean,
              hidden: Boolean, removeHome: Boolean, removeDock: Boolean,
              refreshApps: () -> Unit, edit: (List<Pair<String, () -> Unit>>) -> Unit): MutableList<LauncherContextMenu.Action> {
        val compactActions = mutableListOf<LauncherContextMenu.Action>()
        fun include(prefix: String, title: String, icon: LauncherContextMenu.Icon, refresh: Boolean = false) {
            actions.firstOrNull { it.first.startsWith(prefix) }?.let { item ->
                compactActions.add(LauncherContextMenu.Action(title, icon) {
                    item.second(); if (refresh) refreshApps()
                })
            }
        }
        include("Desinstalar", "Desinstalar", LauncherContextMenu.Icon.DELETE)
        include("Informações", if (!module) "Informações do app" else "Informações do módulo", LauncherContextMenu.Icon.INFO)
        if (canHide) {
            include(if (hidden) "Mostrar na gaveta" else "Ocultar da gaveta", if (hidden) "Mostrar" else "Ocultar", LauncherContextMenu.Icon.VISIBILITY, true)
        }
        val organization = actions.filterNot { (title, _) ->
            title.startsWith("Desinstalar") || title.startsWith("Informações") ||
                title.startsWith("Ocultar") || title.startsWith("Mostrar na gaveta") ||
                title == "Renomear atalho" || title == "Personalizar ícone"
        }
        compactActions.add(LauncherContextMenu.Action("Editar", LauncherContextMenu.Icon.EDIT) {
            edit(organization)
        })
        if (removeHome) include("Remover da tela inicial", "Remover atalho", LauncherContextMenu.Icon.REMOVE, true)
        if (removeDock) include("Remover do dock", "Remover atalho", LauncherContextMenu.Icon.REMOVE, true)
        return compactActions
    }
}
