package alsistemas.uaisentinela.launcher

fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok) { "577 case ${count + 1}" }; count++ }
    val policy = LauncherDrawerFolderPolicy
    val pages = listOf(listOf("app", "github", null, null, "other", null), listOf(null, "app2", null))
    val snapshot = pages.map { it.toList() }
    val anchor = LauncherDrawerFolderPolicy.Placement(0, 1)
    verify(policy.placement(pages, { emptySet() }, anchor, 3) == LauncherDrawerFolderPolicy.Placement(0, 2))
    verify(policy.placement(pages, { if (it == 0) setOf(2, 3) else emptySet() }, anchor, 3) == LauncherDrawerFolderPolicy.Placement(0, 5))
    verify(policy.placement(pages, { if (it == 0) (0..5).toSet() else emptySet() }, anchor, 3) == LauncherDrawerFolderPolicy.Placement(1, 0))
    verify(policy.placement(pages, { (0..5).toSet() }, anchor, 3) == null)
    verify(policy.placement(pages, { emptySet() }, LauncherDrawerFolderPolicy.Placement(1, 1), 3) == LauncherDrawerFolderPolicy.Placement(1, 0))
    verify(pages == snapshot)
    val folders = listOf(LauncherFolder("custom", "Minha pasta", listOf("hidden", "maps", "app")))
    val projection = policy.project(listOf("maps", "energy", "app", "other"), setOf("maps", "energy", "hidden"), folders)
    verify(projection.groups.first().id == policy.SENTINELA_ID)
    verify(projection.groups.first().keys == listOf("maps", "energy"))
    verify(projection.groups.last().keys == listOf("app"))
    verify(projection.standalone == listOf("other"))
    verify(folders.first().members == listOf("hidden", "maps", "app"))
    val mailbox = LauncherModuleRequest
    mailbox.clear()
    val first = mailbox.offer(LauncherModule.MAPS, 10, "folder")
    verify(mailbox.peek(11) == mapOf("id" to "maps", "token" to first, "origin" to "folder"))
    val second = mailbox.offer(LauncherModule.DEVICE, 12, "dock")
    verify(first != second)
    verify(!mailbox.cancel(first))
    verify(!mailbox.acknowledge(first, 13))
    verify(mailbox.peek(13)?.get("token") == second)
    verify(mailbox.acknowledge(second, 14))
    verify(mailbox.peek(15) == null)
    val third = mailbox.offer(LauncherModule.CAMERAS, 16, "home")
    verify(mailbox.cancel(third))
    verify(mailbox.peek(17) == null)
    mailbox.offer(LauncherModule.HISTORY, 20, "drawer")
    verify(mailbox.peek(120021) == null)
    verify(listOf("pushed", "current", "covered", "blocked", "invalid").all { mailbox.validOutcome(it) })
    verify(!mailbox.validOutcome(null) && !mailbox.validOutcome("dispatched"))
    val g = LauncherIconGesture<String>()
    g.begin("module", 10f, 10f, 100L); g.markHeld(); g.interrupt()
    verify(g.release(10f, 10f, 700L, 8f, 400L, true) != LauncherIconGesture.Release.TAP)
    g.clear(); g.begin("module", 10f, 10f, 800L)
    verify(!g.wasInterrupted)
    verify(g.release(10f, 10f, 900L, 8f, 400L, true) == LauncherIconGesture.Release.TAP)
    println("$count verificações 577 aprovadas")
}
