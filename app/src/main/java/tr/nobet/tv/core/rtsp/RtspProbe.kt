package tr.nobet.tv.core.rtsp

import kotlinx.serialization.Serializable
import tr.nobet.tv.core.RtspAddress
import tr.nobet.tv.core.StreamError
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest
import java.util.Base64
import javax.net.ssl.SSLSocketFactory
import kotlin.math.roundToInt

@Serializable
data class ProbeResult(
    val ok: Boolean,
    val error: StreamError? = null,
    val detail: String = "",
    val codec: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val fps: Float = 0f,
    val audio: Boolean = false,
)

/**
 * "Bağlantıyı test et" için küçük bir RTSP istemcisi: çözücü kullanmadan kodek,
 * çözünürlük ve kare hızını öğrenir.
 */
class RtspProbe(private val timeoutMs: Int = 6_000, private val sampleMs: Long = 2_500) {

    private class Response(val status: Int, val headers: List<Pair<String, String>>, val body: String) {
        fun header(name: String) = headers.firstOrNull { it.first.equals(name, true) }?.second
        fun all(name: String) = headers.filter { it.first.equals(name, true) }.map { it.second }
    }

    private class Failure(val error: StreamError, message: String) : Exception(message)

    private class Connection(
        private val socket: Socket,
        private val username: String,
        private val password: String,
    ) {
        val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
        private var sequence = 0
        private var challenge: String? = null
        var session: String? = null

        fun request(method: String, url: String, extra: List<String> = emptyList()): Response {
            var response = send(method, url, extra)
            if (response.status == 401 && username.isNotEmpty()) {
                val offers = response.all("WWW-Authenticate")
                challenge = offers.firstOrNull { it.startsWith("Digest", true) } ?: offers.firstOrNull()
                response = send(method, url, extra)
            }
            return response
        }

        fun send(method: String, url: String, extra: List<String>, await: Boolean = true): Response {
            val text = buildString {
                append("$method $url RTSP/1.0\r\n")
                append("CSeq: ${++sequence}\r\n")
                append("User-Agent: Nobet\r\n")
                authorization(method, url)?.let { append("Authorization: $it\r\n") }
                session?.let { append("Session: $it\r\n") }
                extra.forEach { append("$it\r\n") }
                append("\r\n")
            }
            socket.getOutputStream().apply {
                write(text.toByteArray())
                flush()
            }
            return if (await) read() else Response(200, emptyList(), "")
        }

        private fun line(): String {
            val out = StringBuilder()
            while (true) {
                val c = input.read()
                if (c < 0) throw Failure(StreamError.UNREACHABLE, "Bağlantı kapandı")
                if (c == '\n'.code) return out.toString().trimEnd('\r')
                out.append(c.toChar())
                if (out.length > 8192) throw Failure(StreamError.UNSUPPORTED, "RTSP yanıtı değil")
            }
        }

        private fun read(): Response {
            val status = line()
            if (!status.startsWith("RTSP/")) throw Failure(StreamError.UNSUPPORTED, "RTSP yanıtı değil")
            val headers = mutableListOf<Pair<String, String>>()
            while (true) {
                val l = line()
                if (l.isEmpty()) break
                if (headers.size > 100) throw Failure(StreamError.UNSUPPORTED, "Çok fazla başlık")
                headers += l.substringBefore(':').trim() to l.substringAfter(':', "").trim()
            }
            val length = headers.firstOrNull { it.first.equals("Content-Length", true) }
                ?.second?.toIntOrNull() ?: 0
            if (length !in 0..65_536) throw Failure(StreamError.UNSUPPORTED, "Yanıt çok büyük")
            val body = ByteArray(length).also { input.readFully(it) }
            return Response(status.split(' ').getOrNull(1)?.toIntOrNull() ?: 0, headers, body.decodeToString())
        }

        private fun authorization(method: String, url: String): String? {
            val c = challenge ?: return null
            if (c.startsWith("Basic", true)) {
                return "Basic " + Base64.getEncoder().encodeToString("$username:$password".toByteArray())
            }
            val fields = Regex("""(\w+)=(?:"([^"]*)"|([^,\s]+))""").findAll(c)
                .associate { it.groupValues[1].lowercase() to it.groupValues[2].ifEmpty { it.groupValues[3] } }
            val realm = fields["realm"] ?: ""
            val nonce = fields["nonce"] ?: ""
            val ha1 = md5("$username:$realm:$password")
            val ha2 = md5("$method:$url")
            val qop = fields["qop"]?.split(',')?.map { it.trim() }
            val base = "Digest username=\"$username\", realm=\"$realm\", nonce=\"$nonce\", uri=\"$url\""
            val opaque = fields["opaque"]?.let { ", opaque=\"$it\"" } ?: ""
            return if (qop != null && "auth" in qop) {
                val nc = "%08x".format(sequence)
                val cnonce = md5("$nonce$sequence${System.nanoTime()}").take(16)
                val response = md5("$ha1:$nonce:$nc:$cnonce:auth:$ha2")
                "$base, qop=auth, nc=$nc, cnonce=\"$cnonce\", response=\"$response\"$opaque"
            } else {
                "$base, response=\"${md5("$ha1:$nonce:$ha2")}\"$opaque"
            }
        }

        private fun md5(s: String) = MessageDigest.getInstance("MD5").digest(s.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    private class Video(
        val codec: String,
        val payload: Int,
        val control: String,
        var size: Pair<Int, Int>?,
        var fps: Float,
    )

    fun probe(url: String, username: String, password: String): ProbeResult {
        val address = RtspAddress.parse(url) ?: return ProbeResult(false, StreamError.BAD_ADDRESS)
        val socket = if (address.secure) SSLSocketFactory.getDefault().createSocket() else Socket()
        return try {
            socket.soTimeout = timeoutMs
            socket.connect(InetSocketAddress(address.host, address.port), timeoutMs)
            run(Connection(socket, username, password), address)
        } catch (e: Failure) {
            ProbeResult(false, e.error, e.message ?: "")
        } catch (e: java.io.IOException) {
            ProbeResult(false, StreamError.UNREACHABLE, e.javaClass.simpleName + ": " + (e.message ?: ""))
        } finally {
            runCatching { socket.close() }
        }
    }

    private fun check(response: Response, step: String) {
        val error = when (response.status) {
            200 -> return
            401, 403 -> StreamError.AUTH
            404 -> StreamError.NOT_FOUND
            else -> StreamError.UNSUPPORTED
        }
        throw Failure(error, "$step ${response.status}")
    }

    private fun run(connection: Connection, address: RtspAddress): ProbeResult {
        val url = address.bare
        val describe = connection.request("DESCRIBE", url, listOf("Accept: application/sdp"))
        check(describe, "DESCRIBE")
        val sdp = describe.body.lines().map { it.trim() }
        val video = parseVideo(sdp) ?: throw Failure(StreamError.UNSUPPORTED, "SDP içinde H.264/H.265 yok")
        val audio = sdp.any { it.startsWith("m=audio") }

        if (video.size == null || video.fps <= 0f) {
            // Yayını kısa süre açıp RTP zaman damgalarından ölç.
            runCatching { sample(connection, describe.header("Content-Base") ?: url, video) }
        }
        val size = video.size
        return ProbeResult(
            ok = true, codec = video.codec, width = size?.first ?: 0, height = size?.second ?: 0,
            fps = (video.fps * 10).roundToInt() / 10f, audio = audio,
        )
    }

    private fun parseVideo(sdp: List<String>): Video? {
        val start = sdp.indexOfFirst { it.startsWith("m=video") }
        if (start < 0) return null
        val section = sdp.drop(start + 1).takeWhile { !it.startsWith("m=") }
        val map = section.firstNotNullOfOrNull {
            Regex("""a=rtpmap:(\d+) (H264|H265|HEVC)/""", RegexOption.IGNORE_CASE).find(it)
        } ?: return null
        val codec = if (map.groupValues[2].equals("H264", true)) "H.264" else "H.265"
        val params = section.filter { it.startsWith("a=fmtp:") }.flatMap { it.substringAfter(' ').split(';') }
            .associate { it.substringBefore('=').trim().lowercase() to it.substringAfter('=', "").trim() }
        val sps = if (codec == "H.264") params["sprop-parameter-sets"]?.substringBefore(',') else params["sprop-sps"]
        val size = sps?.let { runCatching { Base64.getDecoder().decode(it) }.getOrNull() }
            ?.let { if (codec == "H.264") Sps.h264(it) else Sps.h265(it) }
        val fps = section.firstOrNull { it.startsWith("a=framerate:") }?.substringAfter(':')?.toFloatOrNull() ?: 0f
        val control = section.firstOrNull { it.startsWith("a=control:") }?.substringAfter(':') ?: ""
        return Video(codec, map.groupValues[1].toInt(), control, size, fps)
    }

    private fun sample(connection: Connection, base: String, video: Video) {
        val control = when {
            video.control.startsWith("rtsp", true) -> video.control
            video.control.isEmpty() || video.control == "*" -> base
            else -> base.trimEnd('/') + "/" + video.control
        }
        val setup = connection.request("SETUP", control, listOf("Transport: RTP/AVP/TCP;unicast;interleaved=0-1"))
        check(setup, "SETUP")
        connection.session = setup.header("Session")?.substringBefore(';')
        connection.send("PLAY", base, listOf("Range: npt=0.000-"), await = false)

        val input = connection.input
        val stamps = mutableSetOf<Long>()
        val end = System.currentTimeMillis() + sampleMs
        try {
            while (System.currentTimeMillis() < end && stamps.size < 120) {
                if (input.read() != '$'.code) continue // PLAY yanıtının metni atlanır
                val channel = input.readUnsignedByte()
                val packet = ByteArray(input.readUnsignedShort()).also { input.readFully(it) }
                if (channel != 0 || packet.size < 13 || (packet[1].toInt() and 0x7f) != video.payload) continue
                var stamp = 0L
                for (i in 4..7) stamp = (stamp shl 8) or (packet[i].toLong() and 0xff)
                stamps += stamp
                if (video.size == null) video.size = inBandSize(packet, video.codec)
            }
        } finally {
            runCatching { connection.send("TEARDOWN", base, emptyList(), await = false) }
        }
        if (video.fps <= 0f && stamps.size > 2) {
            val span = stamps.max() - stamps.min()
            if (span > 0) video.fps = (stamps.size - 1) * 90_000f / span
        }
    }

    /** SDP'de SPS yoksa akış içinden (tek birim ya da toplu paket) aranır. */
    private fun inBandSize(packet: ByteArray, codec: String): Pair<Int, Int>? {
        var offset = 12 + 4 * (packet[0].toInt() and 0x0f)
        if (packet[0].toInt() and 0x10 != 0 && packet.size >= offset + 4) {
            offset += 4 + 4 * (((packet[offset + 2].toInt() and 0xff) shl 8) or (packet[offset + 3].toInt() and 0xff))
        }
        if (offset + 2 >= packet.size) return null
        val payload = packet.copyOfRange(offset, packet.size)
        val h264 = codec == "H.264"
        fun type(b: Byte) = if (h264) b.toInt() and 0x1f else (b.toInt() shr 1) and 0x3f
        val wanted = if (h264) 7 else 33
        val aggregate = if (h264) 24 else 48
        fun size(nal: ByteArray) = if (h264) Sps.h264(nal) else Sps.h265(nal)
        if (type(payload[0]) == wanted) return size(payload)
        if (type(payload[0]) != aggregate) return null
        var i = if (h264) 1 else 2
        while (i + 2 < payload.size) {
            val n = ((payload[i].toInt() and 0xff) shl 8) or (payload[i + 1].toInt() and 0xff)
            if (n == 0 || i + 2 + n > payload.size) break
            if (type(payload[i + 2]) == wanted) return size(payload.copyOfRange(i + 2, i + 2 + n))
            i += 2 + n
        }
        return null
    }
}
