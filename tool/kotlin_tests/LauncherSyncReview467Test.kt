package alsistemas.uaisentinela.launcher
import java.time.Instant
fun main() {
    val now = Instant.parse("2026-12-07T12:00:00Z")
    check(LauncherSyncPolicy.credentialCurrent("2026-12-07T12:00:01Z", now))
    check(!LauncherSyncPolicy.credentialCurrent("2026-12-07T12:00:00Z", now))
    check(!LauncherSyncPolicy.credentialCurrent("2026-12-07T11:59:59Z", now))
    check(!LauncherSyncPolicy.credentialCurrent("invalid", now))
    for (status in listOf(301, 307, 400, 401, 403, 404, 405, 409, 413, 415, 422)) check(LauncherSyncPolicy.requiresReview(status))
    for (status in listOf(200, 408, 429, 500, 502, 503, 504)) check(!LauncherSyncPolicy.requiresReview(status))
    println("22 review policy cases passed")
}
