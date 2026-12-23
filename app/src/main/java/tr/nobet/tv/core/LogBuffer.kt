package tr.nobet.tv.core

import java.time.Instant

/** Bellekte tutulan son günlük satırları. Her satır eklenirken maskelenir. */
class LogBuffer(private val capacity: Int = 2000, private val echo: (String) -> Unit = {}) {
    private val lines = ArrayDeque<String>()

    fun add(message: String) {
        val masked = Mask.text(message)
        val line = "${Instant.now()} $masked"
        synchronized(lines) {
            lines.addLast(line)
            while (lines.size > capacity) lines.removeFirst()
        }
        echo(masked)
    }

    fun dump(): String = synchronized(lines) { lines.joinToString("\n", postfix = "\n") }
}
