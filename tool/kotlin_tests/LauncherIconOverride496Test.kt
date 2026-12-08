package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherIconOverridePolicy
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "Case ${checks + 1}" }; checks++ }
    val valid = listOf("original", "app:com.example/com.example.Main", "pack:com.theme:com.example/com.example.Main", "image:" + "a".repeat(64))
    val invalid = listOf("", "unknown", "original:x", "app:../file", "app:com.a/A/B", "pack::com.a/A", "pack:../bad:com.a/A", "pack:com.theme:", "image:../file", "image:"+"A".repeat(64), "image:"+"a".repeat(65), "image:"+"a".repeat(63), "app:com.a/A:extra")
    val key = p.key("com.example/com.example.Main")
    verify(p.validKey(key)); verify(!p.validKey("icon:../file")); verify(!p.validKey("name:com.a/A"))
    for (value in valid+invalid) {
        verify(p.valid(value) == (value in valid))
        verify(LauncherBackupPolicy.validScalar("launcher_names", key, value) == (value in valid))
        verify(!LauncherBackupPolicy.validScalar("launcher_home",key,value))
    }
    verify(!LauncherBackupPolicy.validScalar("launcher_names",key,42))
    verify(LauncherBackupPolicy.validScalar("launcher_names","name:com.a/A","Nome"))
    for (w in listOf(-1,0,1,2,10,191,192,193,320,511,512,513,1024,4096,8000,16384,16385,Int.MAX_VALUE))
        for (h in listOf(-1,0,1,2,10,191,192,193,320,511,512,513,1024,4096,8000,16384,16385,Int.MAX_VALUE)) {
            val size = p.sourceSize(w,h)
            val allowed = w in 1..16384 && h in 1..16384 && w.toLong()*h <= 64_000_000L
            verify((size != null) == allowed)
            if (size != null) {
                verify(size.first in 1..512 && size.second in 1..512)
                verify(size.first <= w && size.second <= h)
                verify(maxOf(size.first,size.second) == minOf(512,maxOf(w,h)))
                verify(kotlin.math.abs(size.first - w.toDouble()*minOf(1.0,512.0/maxOf(w,h))) <= 1.0)
                verify(kotlin.math.abs(size.second - h.toDouble()*minOf(1.0,512.0/maxOf(w,h))) <= 1.0)
            }
        }
    println("$checks verificações Kotlin/JVM aprovadas")
}
