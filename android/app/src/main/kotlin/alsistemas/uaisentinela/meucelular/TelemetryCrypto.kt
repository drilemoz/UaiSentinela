package alsistemas.uaisentinela.meucelular

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Adaptado do CryptoBox do Uai Remoto. Domínio independente de câmeras. */
object TelemetryCrypto {
    private val rng = SecureRandom()
    private fun encode(bytes: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    private fun decode(value: String) = Base64.getUrlDecoder().decode(value)
    private fun cipher(mode: Int, key: String, nonce: ByteArray, direction: String): Cipher {
        require(direction == "request" || direction == "response")
        val bytes = decode(key)
        require(bytes.size == 32 && nonce.size == 12)
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, SecretKeySpec(bytes, "AES"), GCMParameterSpec(128, nonce))
            updateAAD("uaisentinela/meu-celular/v1/$direction".toByteArray(Charsets.UTF_8))
        }
    }
    fun seal(key: String, text: String, direction: String): String {
        val plain = text.toByteArray(Charsets.UTF_8)
        require(plain.size <= 4096)
        val nonce = ByteArray(12).also(rng::nextBytes)
        return encode(nonce + cipher(Cipher.ENCRYPT_MODE, key, nonce, direction).doFinal(plain))
    }
    fun open(key: String, packet: String, direction: String): String {
        require(packet.length <= 6000)
        val bytes = decode(packet)
        require(bytes.size in 28..4124)
        return String(cipher(Cipher.DECRYPT_MODE, key, bytes.copyOfRange(0, 12), direction)
            .doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8)
    }
}
