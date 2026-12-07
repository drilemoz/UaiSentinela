package alsistemas.uaisentinela.launcher

fun main() {
    val p = SharedAppearancePolicy
    var count = 0
    fun verify(value: Boolean) { check(value); count++ }
    for (systemDark in listOf(false, true)) {
        for (mode in listOf(null, "", "inherit", "unknown", "system")) {
            verify(p.dark(mode, systemDark) == systemDark)
        }
        verify(p.dark("dark", systemDark))
        verify(!p.dark("light", systemDark))
    }
    val colors = mapOf(
        "turquoise" to (0xFF006B60.toInt() to 0xFF53DCC8.toInt()),
        "blue" to (0xFF006FA8.toInt() to 0xFF16B8FF.toInt()),
        "purple" to (0xFF6545B0.toInt() to 0xFFD0BCFF.toInt()),
        "orange" to (0xFF965000.toInt() to 0xFFFFB84D.toInt())
    )
    for ((name, pair) in colors) {
        verify(p.accent(name) == name)
        verify(p.primary(name, false) == pair.first)
        verify(p.primary(name, true) == pair.second)
    }
    for (bad in listOf(null, "", "yellow", "BLUE", "inherit")) {
        verify(p.accent(bad) == "turquoise")
        verify(p.primary(bad, false) == colors.getValue("turquoise").first)
        verify(p.primary(bad, true) == colors.getValue("turquoise").second)
    }
    println("$count verificações de aparência aprovadas")
}
