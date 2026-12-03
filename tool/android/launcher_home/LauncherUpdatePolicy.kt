package alsistemas.uaisentinela.launcher

import java.net.URI

/** Pure policy shared by discovery and download validation. */
internal object LauncherUpdatePolicy {
    const val repository = "drilemoz/UaiSentinela"
    const val maxApkBytes = 600L * 1024 * 1024
    const val maxResponseBytes = 4 * 1024 * 1024
    private val tagPattern = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)\\+(\\d+)$")
    private val digestPattern = Regex("^sha256:([a-fA-F0-9]{64})$")
    private val abis = setOf("arm64-v8a", "armeabi-v7a", "x86_64")

    data class Version(val major: Int, val minor: Int, val patch: Int, val build: Long) {
        val name get() = "$major.$minor.$patch"
        fun newerThan(other: Version): Boolean = build > other.build &&
            (major > other.major || major == other.major &&
                (minor > other.minor || minor == other.minor && patch >= other.patch))
    }
    fun version(tag: String): Version? {
        val g = tagPattern.matchEntire(tag)?.groupValues ?: return null
        return Version(g[1].toIntOrNull() ?: return null, g[2].toIntOrNull() ?: return null,
            g[3].toIntOrNull() ?: return null, g[4].toLongOrNull() ?: return null)
    }
    fun preferredAbis(device: List<String>) = (device.filter { it in abis } + "universal").distinct()
    fun digest(raw: String) = digestPattern.matchEntire(raw)?.groupValues?.get(1)?.lowercase()
    fun assetName(version: Version, abi: String) = "UaiSentinela-v${version.name}+${version.build}-$abi.apk"
    fun validAssetUrl(raw: String, tag: String, name: String): Boolean = runCatching {
        val uri = URI(raw)
        uri.scheme == "https" && uri.host == "github.com" && uri.userInfo == null &&
            uri.port == -1 && uri.rawQuery == null && uri.rawFragment == null &&
            uri.path == "/$repository/releases/download/$tag/$name" &&
            !uri.rawPath.contains("%2f", ignoreCase = true)
    }.getOrDefault(false)
    fun validRedirect(uri: URI) = uri.scheme == "https" && uri.userInfo == null &&
        uri.port == -1 && uri.rawFragment == null && uri.host in
        setOf("github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")
}
