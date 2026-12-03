package alsistemas.uaisentinela.launcher
fun main() {
    val p = LauncherUpdatePolicy
    var tests = 0
    fun test(value: Boolean) { check(value) { "Falha ${tests+1}" }; tests++ }
    val installed = p.version("1.0.410+410")!!
    val next = p.version("v1.0.411+411")!!
    test(next.newerThan(installed))
    test(!installed.newerThan(installed))
    test(!p.version("v1.0.409+999")!!.newerThan(installed))
    test(!p.version("v2.0.0+409")!!.newerThan(installed))
    test(p.version("v1.0.410+411")!!.newerThan(installed))
    test(p.version("v1.0.411") == null)
    test(p.version("v1.0.999999999999999+411") == null)
    test(p.preferredAbis(listOf("armeabi-v7a", "arm64-v8a", "mips", "armeabi-v7a")) == listOf("armeabi-v7a", "arm64-v8a", "universal"))
    test(p.preferredAbis(emptyList()) == listOf("universal"))
    test(p.digest("sha256:" + "A".repeat(64)) == "a".repeat(64))
    test(p.digest("sha256:abc") == null)
    val tag = "v1.0.411+411"
    val name = p.assetName(next, "arm64-v8a")
    test(name == "UaiSentinela-v1.0.411+411-arm64-v8a.apk")
    val url = "https://github.com/drilemoz/UaiSentinela/releases/download/$tag/$name"
    test(p.validAssetUrl(url,tag,name))
    test(p.validAssetUrl(url.replace("+", "%2B"),tag,name))
    test(!p.validAssetUrl(url.replace("github.com", "github.com.evil.test"),tag,name))
    test(!p.validAssetUrl(url+"?x=1",tag,name))
    test(!p.validAssetUrl(url.replace("https:", "http:"),tag,name))
    test(!p.validAssetUrl(url.replace("github.com", "github.com:443"),tag,name))
    test(p.validRedirect(java.net.URI("https://release-assets.githubusercontent.com/asset?token=1")))
    test(!p.validRedirect(java.net.URI("https://evil.test/asset")))
    test(!p.validRedirect(java.net.URI("http://release-assets.githubusercontent.com/asset")))
    println("$tests verificações de política Kotlin aprovadas")
}
