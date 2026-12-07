package alsistemas.uaisentinela.launcher

fun main() {
    with(LauncherSyncPolicy) {
        check(network(false,false,false)==LauncherSyncPolicy.Network.UNKNOWN)
        check(network(false,true,true)==LauncherSyncPolicy.Network.UNKNOWN)
        check(network(true,false,false)==LauncherSyncPolicy.Network.OFFLINE)
        check(network(true,false,true)==LauncherSyncPolicy.Network.OFFLINE)
        check(network(true,true,false)==LauncherSyncPolicy.Network.UNVALIDATED)
        check(network(true,true,true)==LauncherSyncPolicy.Network.VALIDATED)
        val id=newId()
        check(validId(id)); check(newId()!=id)
        check(!validId("")); check(!validId("1-1-1-1-1")); check(!validId("00000000-0000-0000-0000-000000000000"))
        val d=LauncherSyncPolicy.Descriptor(id,"1.0.417",417)
        check(d.schema==1); check(d.appId=="alsistemas.uaisentinela"); check(d.installationId==id)
        check(runCatching { LauncherSyncPolicy.Descriptor("invalid","1.0.417",417) }.isFailure)
        check(runCatching { LauncherSyncPolicy.Descriptor(id,"",417) }.isFailure)
        check(runCatching { LauncherSyncPolicy.Descriptor(id,"1.0.417",0) }.isFailure)
        val cfg=LauncherWidgetPolicy.decode("none","energy,al_systems,al_systems,updates,invalid,maps,module_maps,storage")
        check(cfg.shortcuts.size==4); check(cfg.shortcuts[1]==HomeShortcut.AL_SYSTEMS)
        check(LauncherWidgetPolicy.encode(cfg)=="energy,al_systems,updates,module_maps")
    }
    println("20 verificações Kotlin aprovadas")
}
