package alsistemas.uaisentinela.launcher

fun main() {
    var cases = 0
    for (home in listOf(false, true)) for (role in listOf(null, false, true))
        for (self in listOf(false, true)) for (other in listOf(false, true)) {
            val expected = !home && role == false && !self && other
            check(LauncherHomePolicy.mayFinishPreview(home, role, self, other) == expected)
            cases++
        }
    println("$cases casos de HOME aprovados")
}
