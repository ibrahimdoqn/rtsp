package tr.nobet.tv.core

import kotlin.random.Random

/** Yeniden bağlanma bekleme süreleri. */
object Backoff {
    private val normal = longArrayOf(1, 2, 5, 10, 30)

    /** Yanlış şifreyle sık denemek kameranın hesabını kilitleyebilir. */
    private val auth = longArrayOf(60, 120, 300, 600)

    /** [attempt] 0'dan başlar. Sonuç, taban süreye en fazla %10 rastgele sapma eklenmiş hâlidir. */
    fun delayMs(attempt: Int, authFailure: Boolean = false, random: Random = Random.Default): Long {
        val table = if (authFailure) auth else normal
        val base = table[attempt.coerceIn(0, table.size - 1)] * 1000
        return base + random.nextLong(base / 10 + 1)
    }
}
