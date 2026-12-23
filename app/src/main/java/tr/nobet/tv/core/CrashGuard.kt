package tr.nobet.tv.core

import java.io.File

/**
 * Çökme döngüsü koruması. Yayın başlatılırken bir işaret bırakılır; uygulama bir süre
 * ayakta kalınca ya da düzgün kapanınca silinir. Yerel (native) çökmeleri de yakalar.
 */
class CrashGuard(private val file: File, private val clock: () -> Long = System::currentTimeMillis) {

    private fun marks(): List<Long> {
        val now = clock()
        return runCatching { file.readLines().mapNotNull { it.toLongOrNull() } }
            .getOrDefault(emptyList())
            .filter { now - it in 0..WINDOW_MS }
    }

    val safeMode: Boolean get() = marks().size >= LIMIT

    @Synchronized
    fun starting() {
        val next = (marks() + clock()).takeLast(LIMIT)
        runCatching { file.writeText(next.joinToString("\n")) }
    }

    @Synchronized
    fun stable() {
        file.delete()
    }

    companion object {
        const val LIMIT = 3
        const val WINDOW_MS = 5 * 60_000L
        const val STABLE_AFTER_MS = 30_000L
    }
}
