package alsistemas.uaisentinela.launcher

import java.time.Instant
import java.util.TimeZone

fun main() {
    val now = Instant.parse("2026-12-08T15:00:00Z")
    val origin = "https://painel.example.org"
    val future = "2026-12-08T16:00:00Z"
    val past = "2026-12-08T14:59:59Z"
    var count = 0
    for (readable in listOf(false, true)) {
        for (configured in listOf(null, origin, "https://other.example.org")) {
            for (linked in listOf(null, origin, "https://other.example.org")) {
                for (expiry in listOf(null, "invalid", past, now.toString(), future)) {
                    val expected = when {
                        !readable -> LauncherSyncPolicy.LinkState.UNAVAILABLE
                        linked == null -> LauncherSyncPolicy.LinkState.UNLINKED
                        configured != linked -> LauncherSyncPolicy.LinkState.DIFFERENT_ORIGIN
                        expiry != future -> LauncherSyncPolicy.LinkState.EXPIRED
                        else -> LauncherSyncPolicy.LinkState.SAVED
                    }
                    check(LauncherSyncPolicy.linkState(readable, configured, linked, expiry, now) == expected)
                    count++
                }
            }
        }
    }
    val original = TimeZone.getDefault()
    try {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"))
        check(LauncherSyncPolicy.confirmedLabel(now.toString()) == "08/12/2026 · 12:00"); count++
        check(LauncherSyncPolicy.confirmedLabel(null) == null); count++
        check(LauncherSyncPolicy.confirmedLabel("invalid") == null); count++
        check(LauncherSyncPolicy.confirmedLabel("2026-12-09T01:00:00Z") == "08/12/2026 · 22:00"); count++
    } finally { TimeZone.setDefault(original) }
    println("$count verificações Kotlin aprovadas")
}
