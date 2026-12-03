import alsistemas.uaisentinela.meucelular.TelemetryCrypto
import java.util.Base64

fun main() {
    val key = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32) { it.toByte() })
    val wrong = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32) { (it + 1).toByte() })
    val text = "{\"currentMa\":-210,\"levelPercent\":64}"
    val packet = TelemetryCrypto.seal(key, text, "response")
    check(TelemetryCrypto.open(key, packet, "response") == text)
    check(packet != TelemetryCrypto.seal(key, text, "response"))
    check(runCatching { TelemetryCrypto.open(wrong, packet, "response") }.isFailure)
    check(runCatching { TelemetryCrypto.open(key, packet, "request") }.isFailure)
    val bytes = Base64.getUrlDecoder().decode(packet)
    bytes[15] = (bytes[15].toInt() xor 1).toByte()
    check(runCatching { TelemetryCrypto.open(key, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes), "response") }.isFailure)
    check(runCatching { TelemetryCrypto.open(key, "bad", "response") }.isFailure)
    check(runCatching { TelemetryCrypto.seal(key, "x".repeat(4097), "request") }.isFailure)
    println("7 verificações AES-GCM aprovadas")
}
