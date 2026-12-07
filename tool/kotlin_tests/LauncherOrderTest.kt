package alsistemas.uaisentinela.launcher

fun main() {
    val base = listOf("a", "b", "c")
    var count = 0
    fun verify(actual: List<String>?, expected: List<String>?) {
        check(actual == expected) { "$actual != $expected" }; count++
    }
    verify(LauncherOrder.place(base,"a","c",3),listOf("b","c","a"))
    verify(LauncherOrder.place(base,"c","a",3),listOf("c","a","b"))
    verify(LauncherOrder.place(base,"b","b",3),base)
    verify(LauncherOrder.place(base,"a",null,3),listOf("b","c","a"))
    verify(LauncherOrder.place(base,"d","b",4),listOf("a","d","b","c"))
    verify(LauncherOrder.place(base,"d",null,4),listOf("a","b","c","d"))
    verify(LauncherOrder.place(base,"d",null,3),null)
    verify(LauncherOrder.place(base,"a","unknown",3),null)
    verify(LauncherOrder.place(emptyList(),"a",null,4),listOf("a"))
    verify(LauncherOrder.place(base,"c",null,3),base)
    verify(base,listOf("a","b","c"))
    println("$count verificações LauncherOrder aprovadas")
}
