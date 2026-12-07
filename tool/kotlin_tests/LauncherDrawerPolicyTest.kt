package alsistemas.uaisentinela.launcher

fun main() {
    data class App(val label: String, val pkg: String)
    val values = listOf(App("123", "a.numbers"), App("Álbum", "com.photos"), App("Banco Azul", "com.banco"), App("Câmera", "com.camera"), App("Câmera Pro", "com.pro"), App("Sentinela", "alsistemas.uaisentinela"), App("東京", "jp.app"))
    val entries = LauncherDrawerPolicy.index(values, { it.label }, { it.pkg })
    var checks = 0
    fun verify(value: Boolean) { check(value); checks++ }
    verify(LauncherDrawerPolicy.normalize("  ÁÉÍÓÚ Ç  ") == "aeiou c")
    verify(LauncherDrawerPolicy.filter(entries, "") == values)
    verify(LauncherDrawerPolicy.filter(entries, "  ") == values)
    verify(LauncherDrawerPolicy.filter(entries, "CAMERA") == values.subList(3, 5))
    verify(LauncherDrawerPolicy.filter(entries, "câmera pro") == listOf(values[4]))
    verify(LauncherDrawerPolicy.filter(entries, "pro   camera") == listOf(values[4]))
    verify(LauncherDrawerPolicy.filter(entries, "com.photos") == listOf(values[1]))
    verify(LauncherDrawerPolicy.filter(entries, "AL SISTEMAS") == listOf(values[5]))
    verify(LauncherDrawerPolicy.filter(entries, "sentinela alsistemas") == listOf(values[5]))
    verify(LauncherDrawerPolicy.filter(entries, "東京") == listOf(values[6]))
    verify(LauncherDrawerPolicy.filter(entries, "inexistente").isEmpty())
    verify(LauncherDrawerPolicy.sections(values.map { it.label }) == linkedMapOf("#" to 0,"A" to 1,"B" to 2,"C" to 3,"S" to 5))
    verify(LauncherDrawerPolicy.sections(listOf("Câmera Pro", "Sentinela")) == mapOf("C" to 0,"S" to 1))
    verify(LauncherDrawerPolicy.section("") == "#")
    verify(LauncherDrawerPolicy.sections(emptyList()).isEmpty())
    println("$checks verificações Kotlin aprovadas")
}
