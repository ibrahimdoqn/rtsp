package tr.nobet.tv.core.rtsp

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import tr.nobet.tv.core.StreamError
import java.net.ServerSocket
import java.security.MessageDigest
import java.util.Base64
import kotlin.concurrent.thread

/** Kimlik doğrulayan ve SDP dönen küçük bir sahte RTSP sunucusu. */
private class FakeCamera(private val scheme: String, private val password: String = "p@:/#%w") : AutoCloseable {
    private val server = ServerSocket(0)
    val url get() = "rtsp://127.0.0.1:${server.localPort}/s"

    private val sdp = "v=0\r\nm=video 0 RTP/AVP 96\r\na=rtpmap:96 H265/90000\r\na=framerate:20\r\n" +
        "a=fmtp:96 sprop-sps=" + Base64.getEncoder().encodeToString(
        "420101016000000300900000030000030096a001e020021c596566924caf016808000003000800000300c840"
            .chunked(2).map { it.toInt(16).toByte() }.toByteArray(),
    ) + "\r\n"

    private fun md5(s: String) = MessageDigest.getInstance("MD5").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    init {
        thread(isDaemon = true) {
            runCatching {
                server.accept().use { socket ->
                    val input = socket.getInputStream().bufferedReader()
                    while (true) {
                        val request = generateSequence { input.readLine() }.takeWhile { it.isNotEmpty() }.toList()
                        if (request.isEmpty()) break
                        val (method, uri) = request[0].split(' ')
                        val auth = request.firstOrNull { it.startsWith("Authorization:") }?.substringAfter(": ") ?: ""
                        val accepted = when (scheme) {
                            "Basic" -> auth == "Basic " + Base64.getEncoder().encodeToString("admin:$password".toByteArray())
                            "Digest" -> auth.contains("response=\"${md5("${md5("admin:r:$password")}:n1:${md5("$method:$uri")}")}\"")
                            else -> true
                        }
                        val reply = when {
                            accepted -> "RTSP/1.0 200 OK\r\nContent-Length: ${sdp.length}\r\n\r\n$sdp"
                            scheme == "Basic" -> "RTSP/1.0 401 Unauthorized\r\nWWW-Authenticate: Basic realm=\"r\"\r\n\r\n"
                            else -> "RTSP/1.0 401 Unauthorized\r\nWWW-Authenticate: Digest realm=\"r\", nonce=\"n1\"\r\n\r\n"
                        }
                        socket.getOutputStream().write(reply.toByteArray())
                    }
                }
            }
        }
    }

    override fun close() = server.close()
}

class RtspProbeTest {
    private val cameras = mutableListOf<FakeCamera>()
    private fun camera(scheme: String) = FakeCamera(scheme).also(cameras::add)

    @After fun close() = cameras.forEach { it.close() }

    @Test fun readsStreamDetailsWithBasicAndDigest() {
        for (scheme in listOf("None", "Basic", "Digest")) {
            val r = RtspProbe().probe(camera(scheme).url, "admin", "p@:/#%w")
            assertTrue("$scheme $r", r.ok)
            assertEquals("H.265", r.codec)
            assertEquals(3840, r.width)
            assertEquals(2160, r.height)
            assertEquals(20f, r.fps, 0.01f)
        }
    }

    @Test fun wrongPasswordAndUnreachable() {
        for (scheme in listOf("Basic", "Digest")) {
            assertEquals(StreamError.AUTH, RtspProbe().probe(camera(scheme).url, "admin", "yanlis").error)
        }
        assertEquals(StreamError.UNREACHABLE, RtspProbe(timeoutMs = 500).probe("rtsp://127.0.0.1:1/s", "", "").error)
        assertEquals(StreamError.BAD_ADDRESS, RtspProbe().probe("http://x", "", "").error)
    }
}
