package alsistemas.uaisentinela.launcher
fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value); checks++ }
    val modules = LauncherModule.values()
    verify(modules.size == 15)
    verify(modules.map { it.id }.distinct().size == 15)
    for (module in modules) {
        LauncherModuleRequest.offer(module, 100L)
        verify(LauncherModuleRequest.take(100L) == module.id)
        verify(LauncherModuleRequest.take(100L) == null)
        LauncherModuleRequest.offer(module, 100L)
        verify(LauncherModuleRequest.take(120100L) == module.id)
        LauncherModuleRequest.offer(module, 100L)
        verify(LauncherModuleRequest.take(120101L) == null)
        LauncherModuleRequest.offer(module, 100L)
        verify(LauncherModuleRequest.take(99L) == null)
        LauncherModuleRequest.offer(module, 100L)
        LauncherModuleRequest.clear()
        verify(LauncherModuleRequest.take(100L) == null)
    }
    LauncherModuleRequest.offer(LauncherModule.DEVICE, 100L)
    LauncherModuleRequest.offer(LauncherModule.UPDATES, 110L)
    verify(LauncherModuleRequest.take(120L) == "updates")
    println("$checks verificações Kotlin/JVM aprovadas")
}
