package alsistemas.uaisentinela.launcher

fun main() {
    val cases = listOf(
        Triple("aparencia", "Aparência", "Tema e cores gerais") to true,
        Triple("  TEMA  cores ", "Aparência", "Tema e cores gerais") to true,
        Triple("dock adicionar", "Dock e gaveta", "Adicionar ao dock") to true,
        Triple("AL SISTEMAS", "Sentinela", "AL Sistemas") to true,
        Triple("diagnostico sistema", "Sistema e diagnóstico", "Diagnóstico geral") to true,
        Triple("", "Widgets", "Widgets externos") to true,
        Triple(" \t ", "Widgets", "Widgets externos") to true,
        Triple("gestos", "Widgets", "Widgets externos") to false,
        Triple("dock limpeza", "Dock e gaveta", "Adicionar ao dock") to false,
        Triple("[", "Sentinela", "AL Sistemas") to false,
        Triple("ícones", "Aparência", "Tema e cores gerais") to false,
        Triple("restauracao", "Backup e restauração geral", "Backup e restauração geral") to true,
    )
    for ((input, expected) in cases) check(LauncherSettingsSearch.matches(input.first, input.second, input.third) == expected) { input.toString() }
    println("${cases.size} settings search cases passed")
}
