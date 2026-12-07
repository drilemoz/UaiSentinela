package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(value: Boolean) { check(value) { "case ${count+1}" }; count++ }
    LauncherModuleRequest.clear()
    verify(LauncherModuleRequest.peek(0) == null)
    for (module in LauncherModule.values()) {
        LauncherModuleRequest.offer(module, 10)
        val request = checkNotNull(LauncherModuleRequest.peek(11))
        verify(request["id"] == module.id)
        verify(LauncherModuleRequest.peek(12) == request)
        verify(!LauncherModuleRequest.acknowledge("wrong", 12))
        verify(LauncherModuleRequest.peek(13) == request)
        verify(LauncherModuleRequest.acknowledge(request.getValue("token"), 14))
        verify(LauncherModuleRequest.peek(15) == null)
        verify(!LauncherModuleRequest.acknowledge(request.getValue("token"), 15))
    }
    LauncherModuleRequest.offer(LauncherModule.MAPS, 100)
    val first = checkNotNull(LauncherModuleRequest.peek(100))
    LauncherModuleRequest.offer(LauncherModule.MAPS, 100)
    val second = checkNotNull(LauncherModuleRequest.peek(100))
    verify(first != second)
    verify(!LauncherModuleRequest.acknowledge(first.getValue("token"), 100))
    verify(LauncherModuleRequest.peek(100) == second)
    verify(LauncherModuleRequest.peek(120100) == second)
    verify(!LauncherModuleRequest.acknowledge(second.getValue("token"), 120101))
    verify(LauncherModuleRequest.peek(120101) == null)
    LauncherModuleRequest.offer(LauncherModule.DEVICE, 100)
    verify(LauncherModuleRequest.peek(99) == null)
    LauncherModuleRequest.offer(LauncherModule.DEVICE, 100)
    LauncherModuleRequest.clear()
    verify(LauncherModuleRequest.peek(101) == null)
    println("$count verificações de confirmação aprovadas")
}
