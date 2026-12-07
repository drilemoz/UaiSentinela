package alsistemas.uaisentinela.launcher

fun main() {
    val accepted = mapOf(
        "https://alsistemas.example" to "https://alsistemas.example",
        " HTTPS://AL.EXAMPLE/ " to "https://al.example",
        "https://al.example:443/" to "https://al.example",
        "https://al.example:8443" to "https://al.example:8443",
        "https://127.0.0.1:8443" to "https://127.0.0.1:8443",
        "https://[::1]:8443" to "https://[::1]:8443"
    )
    val rejected = listOf("", "http://al.example", "al.example", "https://", "https://u:p@al.example", "https://al.example/path", "https://al.example?token=x", "https://al.example#secret", "https://al.example:", "https://al.example:0", "https://al.example:65536", "https://al.example:-1", "https://al.example/%2e", "https://a b.example", "https://al.example\\evil", "https://al.example//", "https://"+"x".repeat(513), "file:///tmp/x", "https://al.example?", "https://al.example#")
    accepted.forEach { (raw,expected) -> check(LauncherSyncPolicy.serverOrigin(raw)==expected) { raw } }
    rejected.forEach { check(LauncherSyncPolicy.serverOrigin(it)==null) { it } }
    val id=LauncherSyncPolicy.newId()
    check(LauncherSyncPolicy.validId(id))
    check(!LauncherSyncPolicy.validId("invalid"))
    check(LauncherSyncPolicy.Descriptor(id,"1.0.448",448).installationId==id)
    println("${accepted.size+rejected.size+3} verificações Kotlin aprovadas")
}
