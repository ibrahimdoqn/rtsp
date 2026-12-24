package tr.nobet.tv.core

import java.io.File
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

/**
 * Son günlük satırları. Her satır eklenirken maskelenir. [file] verilirse satırlar diske de yazılır ve
 * uygulama yeniden başlayınca geri okunur; dosya büyüyünce bir önceki dosya `.1` olarak saklanır.
 */
class LogBuffer(
    private val capacity: Int = 5000,
    private val file: File? = null,
    private val maxFileBytes: Long = 512 * 1024,
    private val echo: (String) -> Unit = {},
) {
    private val lines = ArrayDeque<String>()
    private val old = file?.let { File(it.path + ".1") }

    init {
        // Diskteki günlük okunamazsa uygulama yine açılır.
        runCatching {
            listOfNotNull(old, file).filter { it.exists() }.forEach { lines.addAll(it.readLines()) }
            while (lines.size > capacity) lines.removeFirst()
        }
    }

    fun add(message: String) {
        val masked = Mask.text(message)
        val line = "${OffsetDateTime.now().format(TIME)} $masked"
        synchronized(lines) {
            lines.addLast(line)
            while (lines.size > capacity) lines.removeFirst()
            write(line)
        }
        echo(masked)
    }

    private fun write(line: String) {
        val target = file ?: return
        runCatching {
            if (target.length() > maxFileBytes) {
                old!!.delete()
                target.renameTo(old)
            }
            target.appendText(line + "\n")
        }
    }

    fun dump(): String = synchronized(lines) { lines.joinToString("\n", postfix = "\n") }

    private companion object {
        val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS xxx")
    }
}
