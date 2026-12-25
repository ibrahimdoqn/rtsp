package tr.nobet.tv.web

import io.ktor.server.engine.EmbeddedServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import tr.nobet.tv.core.PlaybackMode
import tr.nobet.tv.core.CameraStatus
import tr.nobet.tv.core.ConfigStore
import tr.nobet.tv.core.LogBuffer
import tr.nobet.tv.core.SecretBox
import tr.nobet.tv.core.StatusBoard
import tr.nobet.tv.core.StreamState
import tr.nobet.tv.core.TvState
import tr.nobet.tv.core.ViewAction
import tr.nobet.tv.core.WallLayout
import tr.nobet.tv.core.Zoom
import tr.nobet.tv.player.LiveStream
import tr.nobet.tv.core.rtsp.ProbeResult
import java.io.File
import java.net.Socket
import javax.crypto.KeyGenerator

/** Gerçek soket üzerinden uçtan uca. */
class AdminServerTest {
    @get:Rule val folder = TemporaryFolder()

    private val job = Job()
    private val board = StatusBoard()
    private val log = LogBuffer()
    private val probed = mutableListOf<Pair<String, String>>()
    private val lived = mutableListOf<String>()
    private var closed = 0
    private lateinit var store: ConfigStore
    private lateinit var secrets: SecretBox
    private lateinit var server: EmbeddedServer<*, *>
    private var port = 0

    private class Reply(val status: Int, val head: String, val body: String) {
        val json: JsonObject get() = Json.parseToJsonElement(body).jsonObject
    }

    @Before fun start() {
        val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        secrets = SecretBox { key }
        store = ConfigStore(File(folder.root, "config.json"), CoroutineScope(Dispatchers.IO + job))
        val context = AdminContext(
            store, secrets, board, log,
            asset = { name -> if (name == "index.html") "<html>".toByteArray() else null },
            system = { SystemInfo("t", 1, 1, 1, null, "", false, true) },
            probe = { url, _, password ->
                probed += url to password
                ProbeResult(true, codec = "H.264", width = 640, height = 360)
            },
            canDecode = { _, _, _ -> true },
            live = { url ->
                lived += url
                LiveStream("video/mp4; codecs=\"avc1.640029\"", "veri".byteInputStream()) { closed++ }
            },
        )
        server = AdminServer(context).create(0)
        server.start(wait = false)
        port = runBlocking { server.engine.resolvedConnectors().first().port }
    }

    @After fun stop() {
        server.stop(0, 500)
        job.cancel()
    }

    private fun send(
        method: String,
        path: String,
        body: String = "",
        host: String = "127.0.0.1:$port",
        headers: List<String> = listOf("X-Nobet: 1"),
    ): Reply = Socket("127.0.0.1", port).use { socket ->
        socket.soTimeout = 10_000
        val bytes = body.toByteArray()
        val request = "$method $path HTTP/1.1\r\nHost: $host\r\nConnection: close\r\n" +
            headers.joinToString("") { "$it\r\n" } +
            "Content-Type: application/json\r\nContent-Length: ${bytes.size}\r\n\r\n"
        socket.getOutputStream().apply { write(request.toByteArray()); write(bytes); flush() }
        val text = socket.getInputStream().readBytes().decodeToString()
        val head = text.substringBefore("\r\n\r\n")
        var payload = text.substringAfter("\r\n\r\n", "")
        if (head.contains("chunked", true)) {
            payload = payload.split("\r\n").filterIndexed { i, _ -> i % 2 == 1 }.joinToString("")
        }
        Reply(head.split(' ')[1].toInt(), head, payload)
    }

    private fun add(extra: String = ""): String {
        val reply = send("POST", "/api/cameras", """{"name":"Kapı","mainUrl":"rtsp://admin:g%40zli@10.0.0.2/s1"$extra}""")
        assertEquals(reply.body, 200, reply.status)
        return reply.json["id"]!!.jsonPrimitive.content
    }

    private fun config() = send("GET", "/api/config").json
    private fun names() = config()["cameras"]!!.jsonArray.map { it.jsonObject["name"]!!.jsonPrimitive.content }

    @Test fun liveVideoOnlyWhileTvShowsThatCameraAlone() {
        val id = add()
        assertEquals(409, send("GET", "/api/live/$id", headers = emptyList()).status)
        board.tv.value = TvState(foreground = true, layout = WallLayout.QUAD, visible = listOf(id))
        assertEquals(409, send("GET", "/api/live/$id", headers = emptyList()).status)
        board.tv.value = TvState(foreground = true, layout = WallLayout.SINGLE, visible = listOf(id))
        // TV henüz oynatmıyorsa kameraya ikinci bağlantı açılmaz.
        board.put(id, CameraStatus(StreamState.CONNECTING))
        assertEquals(409, send("GET", "/api/live/$id", headers = emptyList()).status)
        assertTrue(lived.isEmpty())
        board.put(id, CameraStatus(StreamState.PLAYING))
        val reply = send("GET", "/api/live/$id", headers = emptyList())
        assertEquals(200, reply.status)
        assertTrue(reply.head, reply.head.contains("avc1.640029"))
        assertTrue(reply.body.contains("veri"))
        assertEquals(listOf("rtsp://admin:g%40zli@10.0.0.2:554/s1"), lived)
        assertEquals(1, closed)
        assertEquals(403, send("GET", "/api/live/$id", headers = listOf("Sec-Fetch-Site: cross-site")).status)
    }

    @Test fun previewGoesOnlyToTheNewestPage() {
        val id = add()
        board.tv.value = TvState(foreground = true, layout = WallLayout.SINGLE, visible = listOf(id))
        board.put(id, CameraStatus(StreamState.PLAYING))
        fun get(query: String) = send("GET", "/api/live/$id?$query", headers = emptyList()).status
        assertEquals(200, get("client=a&claim=1"))
        assertEquals(423, get("client=b"))
        assertEquals(200, get("client=b&claim=1"))
        // Eski sayfanın kendiliğinden yeniden denemesi hakkı geri alamaz.
        assertEquals(423, get("client=a"))
        assertEquals(200, get("client=b"))
    }

    @Test fun maximumZoomComesFromSettings() {
        fun put(max: Int) = send("PUT", "/api/settings", """{"language":"tr","port":8080,"autostart":true,"digitalZoom":true,"maxZoom":$max}""").status
        assertEquals(400, put(9))
        assertEquals(200, put(6))
        send("POST", "/api/zoom", """{"id":"a","z":20}""")
        assertEquals(6f, board.zoom.value.z)
        assertEquals(200, put(2))
        assertEquals(2f, board.zoom.value.z)
    }

    @Test fun ptzTalksOnvifWithDigestAndStops() {
        val device = FakeOnvif("kamera", "gizli-onvif")
        try {
            val id = add()
            fun body(password: String, profile: String = "", port: Int = device.port, host: String = "127.0.0.1") =
                """{"id":"$id","name":"Kapı","mainUrl":"rtsp://10.0.0.2/s1","username":"admin","onvifHost":"$host",""" +
                    """"onvifPort":$port,"onvifUser":"kamera","onvifPassword":"$password","ptzProfile":"$profile"}"""
            assertEquals(502, send("POST", "/api/onvif/test", body("yanlis")).status)
            val found = send("POST", "/api/onvif/test", body("gizli-onvif"))
            assertTrue(found.body, "Profile_1" in found.body)
            assertEquals(409, send("POST", "/api/ptz", """{"id":"$id","pan":1}""").status)
            val saved = send("PUT", "/api/cameras/$id", body("gizli-onvif", "Profile_1"))
            assertEquals(saved.body, 200, saved.status)
            assertFalse(config().toString().contains("gizli-onvif"))
            assertTrue(send("POST", "/api/backup", "{}").body.contains("\"onvifPasswordEnc\": \"\""))
            assertEquals(200, send("POST", "/api/ptz", """{"id":"$id","pan":5,"tilt":-0.5}""").status)
            assertTrue(device.requests.last(), device.requests.last().let { "ContinuousMove" in it && "x=\"1.0\" y=\"-0.5\"" in it })
            // Yenilenmeyen hareket kendiliğinden durdurulur.
            Thread.sleep(2_800)
            assertTrue(device.requests.last(), "<Stop " in device.requests.last())
            assertTrue(send("GET", "/api/ptz/$id/presets").body.contains("Kapı"))
            assertEquals(200, send("POST", "/api/ptz/$id/preset", """{"token":"1"}""").status)
            assertTrue("GotoPreset" in device.requests.last())
            // Boş şifre kayıtlıyı korur; başka aygıta ise gönderilmez.
            assertEquals(200, send("PUT", "/api/cameras/$id", body("", "Profile_1")).status)
            assertEquals(200, send("POST", "/api/ptz", """{"id":"$id","zoom":1}""").status)
            assertEquals(400, send("PUT", "/api/cameras/$id", body("", "Profile_1", port = 1)).status)
            assertEquals(400, send("PUT", "/api/cameras/$id", body("x", "Profile_1", host = "8.8.8.8")).status)
        } finally {
            device.stop()
        }
    }

    @Test fun gridSurfaceWidthIsStoredAndChecked() {
        send("PUT", "/api/settings", """{"language":"tr","port":8080,"autostart":true,"composite":true,"compositeWidth":3840}""")
        assertEquals(3840, runBlocking { store.current() }.settings.compositeWidth)
        send("PUT", "/api/settings", """{"language":"tr","port":8080,"autostart":true,"composite":true,"compositeWidth":5000}""")
        assertEquals(3840, runBlocking { store.current() }.settings.compositeWidth)
        send("PUT", "/api/settings", """{"language":"tr","port":8080,"autostart":true,"compositeFps":25}""")
        assertEquals(25, runBlocking { store.current() }.settings.compositeFps)
        send("PUT", "/api/settings", """{"language":"tr","port":8080,"autostart":true,"compositeFps":0}""")
        assertEquals(0, runBlocking { store.current() }.settings.compositeFps)
        send("PUT", "/api/settings", """{"language":"tr","port":8080,"autostart":true,"playback":"VLC_LOWEST"}""")
        assertEquals(PlaybackMode.VLC_LOWEST, runBlocking { store.current() }.settings.playback)
    }

    @Test fun zoomIsClamped() {
        assertEquals(200, send("POST", "/api/zoom", """{"id":"a","z":20,"x":2,"y":-1}""").status)
        assertEquals(Zoom("a", 3f, 1f - 1f / 3f, 0f), board.zoom.value)
        send("POST", "/api/zoom", """{"id":"a","z":1}""")
        assertEquals(Zoom(), board.zoom.value)
    }

    @Test fun opensWithoutLogin() {
        assertEquals(200, send("GET", "/", headers = emptyList()).status)
        assertEquals(200, send("GET", "/api/config", headers = emptyList()).status)
    }

    @Test fun passwordsAreNeverReturned() {
        val id = add()
        val replies = listOf(
            send("GET", "/api/config"), send("POST", "/api/backup", "{}"), send("GET", "/api/logs"),
            send("PUT", "/api/cameras/$id", """{"name":"Yeni","mainUrl":"rtsp://10.0.0.2/s1","username":"admin"}"""),
        )
        val stored = runBlocking { store.current() }.cameras.single()
        assertEquals("g@zli", secrets.open(stored.passwordEnc))
        assertEquals("rtsp://10.0.0.2/s1", stored.mainUrl)
        for (r in replies) {
            assertFalse(r.body, r.body.contains("g@zli") || r.body.contains("g%40zli") || r.body.contains(stored.passwordEnc))
        }
        assertTrue(replies[0].body.contains("\"sifreVar\":true"))
    }

    @Test fun storedPasswordIsNotSentToAnotherServer() {
        val id = add()
        val moved = send("PUT", "/api/cameras/$id", """{"name":"Kapı","mainUrl":"rtsp://10.0.0.66/s1","username":"admin"}""")
        assertEquals(400, moved.status)
        assertTrue(moved.body.contains("password_needed"))
        send("POST", "/api/test", """{"id":"$id","mainUrl":"rtsp://10.0.0.66/s1","username":"admin"}""")
        send("POST", "/api/test", """{"id":"$id","mainUrl":"rtsp://10.0.0.2/s2","username":"admin"}""")
        assertEquals(listOf("" , "g@zli"), probed.map { it.second })
    }

    @Test fun otherSitesAndForeignHostsAreRejected() {
        val body = """{"name":"x","mainUrl":"rtsp://10.0.0.2/s"}"""
        assertEquals(403, send("POST", "/api/cameras", body, headers = emptyList()).status)
        assertEquals(403, send("POST", "/api/cameras", body, headers = listOf("X-Nobet: 1", "Origin: http://evil.example")).status)
        assertEquals(403, send("GET", "/api/config", host = "evil.example:$port").status)
        assertEquals(200, send("POST", "/api/cameras", body, headers = listOf("X-Nobet: 1", "Origin: http://127.0.0.1:$port")).status)
        assertEquals(1, names().size)
    }

    @Test fun deleteUndoCopyAndOrder() {
        val a = add()
        val b = send("POST", "/api/cameras", """{"name":"Bahçe","mainUrl":"rtsp://10.0.0.3/s"}""").json["id"]!!.jsonPrimitive.content
        send("DELETE", "/api/cameras/$a")
        assertEquals(listOf("Bahçe"), names())
        send("POST", "/api/cameras/$a/restore")
        assertEquals(listOf("Kapı", "Bahçe"), names())
        assertEquals(200, send("PUT", "/api/order", """{"ids":["$b","$a"]}""").status)
        send("POST", "/api/cameras/$b/duplicate")
        assertEquals(listOf("Bahçe", "Bahçe (2)", "Kapı"), names())
        assertEquals(400, send("PUT", "/api/order", """{"ids":["$a"]}""").status)
    }

    @Test fun screenSettingsViewAndValidation() {
        send("PUT", "/api/screen", """{"layout":"DUAL","rotationEnabled":true,"rotationSeconds":1,"showNames":false}""")
        val screen = config()["screen"]!!.jsonObject
        assertEquals("DUAL", screen["layout"]!!.jsonPrimitive.content)
        assertEquals("5", screen["rotationSeconds"]!!.jsonPrimitive.content)
        send("POST", "/api/view", """{"action":"FULLSCREEN","id":"z"}""")
        assertEquals(ViewAction.FULLSCREEN, board.take(board.view.value)?.action)
        assertEquals(null, board.take(board.view.value))
        assertEquals(400, send("PUT", "/api/settings", """{"language":"tr","port":80,"autostart":true}""").status)
        assertEquals(400, send("POST", "/api/cameras", """{"name":"x","mainUrl":"file:///etc"}""").status)
        assertEquals(400, send("POST", "/api/test", """{"mainUrl":"http://10.0.0.2/"}""").status)
        assertEquals(400, send("POST", "/api/cameras", "{bozuk").status)
        assertEquals(409, send("POST", "/api/tv/open").status)
    }
}
