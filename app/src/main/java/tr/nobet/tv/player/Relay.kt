package tr.nobet.tv.player

import tr.nobet.tv.core.RtspAddress
import java.io.File
import java.io.InputStream
import java.net.InetAddress

/** Web önizlemesi için canlı video: MIME türü ve parçalı MP4 akışı. */
class LiveStream(val contentType: String, val input: InputStream, private val onClose: () -> Unit) : AutoCloseable {
    override fun close() = onClose()
}

/**
 * APK içindeki küçük aktarıcıyı (relay/main.go) çalıştırır. Aktarıcı kameraya bağlanır ve videoyu
 * çözmeden MP4'e çevirir. Yalnızca biri izlerken çalışır; [LiveStream.close] süreci bitirir.
 */
class Relay(nativeLibraryDir: String) {
    private val binary = File(nativeLibraryDir, "libnobetrelay.so")

    /** [url] kimlik bilgisiyle tam adres. Açılamazsa null. Bağlanana kadar bekler. */
    fun open(url: String): LiveStream? {
        val target = numericHost(url) ?: return null
        val process = runCatching { ProcessBuilder(binary.path).start() }.getOrNull() ?: return null
        val type = runCatching {
            // Adres komut satırına yazılmaz: süreç listesinde şifre görünmesin.
            process.outputStream.apply { write("$target\n".toByteArray()); flush() }
            firstLine(process.inputStream)
        }.getOrNull()
        if (type == null || !type.startsWith("video/mp4")) {
            process.destroy()
            return null
        }
        return LiveStream(type, process.inputStream) { process.destroy() }
    }

    private fun firstLine(input: InputStream): String? {
        val line = StringBuilder()
        while (line.length < 200) {
            val c = input.read()
            if (c < 0) return null
            if (c == '\n'.code) return line.toString()
            line.append(c.toChar())
        }
        return null
    }

    /** Aktarıcı Android'in ad çözümleyicisini kullanamaz; ad burada IP'ye çevrilir. */
    private fun numericHost(url: String): String? {
        // rtsps: aktarıcı cihazın sertifika deposunu okuyamaz, önizleme verilmez.
        if (!url.startsWith("rtsp://", ignoreCase = true)) return null
        val host = RtspAddress.parse(url)?.host ?: return null
        if (host.all { it.isDigit() || it == '.' } || ':' in host) return url
        val ip = runCatching { InetAddress.getByName(host).hostAddress }.getOrNull() ?: return null
        val start = url.indexOf('@').takeIf { it >= 0 }?.plus(1) ?: "rtsp://".length
        val at = url.indexOf(host, start)
        return if (at < 0) null else url.replaceRange(at, at + host.length, if (':' in ip) "[$ip]" else ip)
    }
}
