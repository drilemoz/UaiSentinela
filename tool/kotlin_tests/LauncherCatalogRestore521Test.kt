package alsistemas.uaisentinela.launcher

fun main() {
    val policy = LauncherCatalogRestorePolicy
    val mapping = mapOf("a/a.Old" to "a_icon", "a/a.Other" to "a_icon", "b/b.One" to "one", "b/b.Two" to "two", "c/c.Old" to "c_icon")
    check(policy.packageFallback(mapping) == mapOf("a" to "a_icon", "c" to "c_icon"))
    check(policy.packageFallback(emptyMap()).isEmpty())
    var checks = 2
    for (size in 0..100) {
        val keys = List(size) { "pkg/Activity$it" }
        for (index in -2..102) {
            check(policy.index(keys, "missing", index) == if (size == 0) 0 else index.coerceIn(0,size-1))
            checks++
        }
        for (index in keys.indices) {
            check(policy.index(keys, keys[index], 0) == index)
            checks++
        }
    }
    println("LauncherCatalogRestore521: $checks verificações aprovadas")
}
