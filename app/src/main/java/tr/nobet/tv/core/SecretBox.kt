package tr.nobet.tv.core

import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** AES-GCM ile metin şifreleme. Anahtar cihazda Android Keystore'dan gelir. */
class SecretBox(private val key: () -> SecretKey) {

    fun seal(plain: String): String {
        if (plain.isEmpty()) return ""
        val cipher = Cipher.getInstance(TRANSFORM)
        // IV'yi sağlayıcı üretir: Android Keystore dışarıdan IV kabul etmez.
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val data = cipher.doFinal(plain.toByteArray())
        return Base64.getEncoder().encodeToString(byteArrayOf(cipher.iv.size.toByte()) + cipher.iv + data)
    }

    /** Anahtar değişmişse ya da veri bozuksa null. */
    fun open(sealed: String): String? {
        if (sealed.isEmpty()) return ""
        return runCatching {
            val raw = Base64.getDecoder().decode(sealed)
            val n = raw[0].toInt()
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, raw, 1, n))
            String(cipher.doFinal(raw, 1 + n, raw.size - 1 - n))
        }.getOrNull()
    }

    private companion object {
        const val TRANSFORM = "AES/GCM/NoPadding"
    }
}
