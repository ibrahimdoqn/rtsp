package tr.nobet.tv.web

import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex
import java.util.concurrent.ConcurrentHashMap
import java.net.InetAddress
import tr.nobet.tv.core.Settings
import tr.nobet.tv.core.OnvifPreset
import tr.nobet.tv.core.OnvifProfile
import tr.nobet.tv.core.OnvifException
import tr.nobet.tv.core.OnvifClient
import io.ktor.http.ContentDisposition
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.cio.CIO
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.connector
import io.ktor.server.engine.embeddedServer
import io.ktor.server.request.header
import io.ktor.server.request.httpMethod
import io.ktor.server.request.receiveChannel
import io.ktor.server.response.header
import io.ktor.server.response.respondBytes
import io.ktor.server.response.respondOutputStream
import io.ktor.server.response.respondText
import io.ktor.server.response.respondTextWriter
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.routing
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.io.readByteArray
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import tr.nobet.tv.core.AppConfig
import tr.nobet.tv.core.Backup
import tr.nobet.tv.core.BackupException
import tr.nobet.tv.core.Camera
import tr.nobet.tv.core.CameraStatus
import tr.nobet.tv.core.ConfigStore
import tr.nobet.tv.core.LatencyProfile
import tr.nobet.tv.core.LogBuffer
import tr.nobet.tv.core.NetGuard
import tr.nobet.tv.core.RtspAddress
import tr.nobet.tv.core.SecretBox
import tr.nobet.tv.core.sameServers
import tr.nobet.tv.core.StatusBoard
import tr.nobet.tv.core.StreamKind
import tr.nobet.tv.core.StreamState
import tr.nobet.tv.core.Transport
import tr.nobet.tv.core.TvState
import tr.nobet.tv.core.ViewAction
import tr.nobet.tv.core.WallLayout
import tr.nobet.tv.core.Zoom
import tr.nobet.tv.player.LiveStream
import tr.nobet.tv.core.rtsp.ProbeResult
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference

@Serializable
data class SystemInfo(
    val version: String,
    val uptimeSeconds: Long,
    val appMemoryMb: Long,
    val freeMemoryMb: Long,
    /** Okunamıyorsa null. */
    val temperature: Float?,
    /** HDMI çıkışı; güvenilir biçimde ölçülemiyorsa boş. */
    val screen: String,
    val safeMode: Boolean,
    val overlayAllowed: Boolean,
)

/** Sunucunun cihazdan istediği her şey. */
class AdminContext(
    val store: ConfigStore,
    val secrets: SecretBox,
    val board: StatusBoard,
    val log: LogBuffer,
    val asset: (String) -> ByteArray?,
    val system: () -> SystemInfo,
    val probe: (url: String, username: String, password: String) -> ProbeResult,
    /** Bu kodek ve boyut donanımla çözülebiliyor mu. */
    val canDecode: (codec: String, width: Int, height: Int) -> Boolean,
    val clearSafeMode: () -> Unit = {},
    /** Duvarı TV'de öne getirir; izin yoksa false. */
    val openWall: () -> Boolean = { false },
    /** Kameranın canlı videosunu açar; açılamazsa null. */
    val live: (url: String) -> LiveStream? = { null },
)

@Serializable
data class CameraView(
    val id: String,
    val name: String,
    val mainUrl: String,
    val subUrl: String,
    val username: String,
    val sifreVar: Boolean,
    val transport: Transport,
    val latency: LatencyProfile,
    val audio: Boolean,
    val enabled: Boolean,
    val gridStream: StreamKind,
    val fullStream: StreamKind,
    val ptzProfile: String = "",
)

@Serializable
data class CameraInput(
    val id: String? = null,
    val name: String = "",
    val mainUrl: String = "",
    val subUrl: String = "",
    val username: String = "",
    /** Boşsa kayıtlı şifre korunur. */
    val password: String = "",
    val clearPassword: Boolean = false,
    val transport: Transport = Transport.TCP,
    val latency: LatencyProfile = LatencyProfile.BALANCED,
    val audio: Boolean = false,
    val enabled: Boolean = true,
    val gridStream: StreamKind = StreamKind.SUB,
    val fullStream: StreamKind = StreamKind.MAIN,
)

@Serializable data class OrderInput(val ids: List<String>)

@Serializable data class ZoomInput(val id: String, val z: Float = 1f, val x: Float = 0f, val y: Float = 0f)
@Serializable data class ScreenInput(val layout: WallLayout, val rotationEnabled: Boolean, val rotationSeconds: Int, val showNames: Boolean)
@Serializable data class ViewInput(val action: ViewAction, val id: String? = null)
@Serializable data class SettingsInput(val language: String, val port: Int, val autostart: Boolean, val maxZoom: Int = 3)
@Serializable data class BackupInput(val data: String)
@Serializable data class OnvifInput(
    val host: String,
    val port: Int = 80,
    val username: String = "",
    val password: String = "",
    val clearPassword: Boolean = false,
)
@Serializable data class OnvifView(val host: String, val port: Int, val username: String, val sifreVar: Boolean)
@Serializable data class ProfilesView(val profiles: List<OnvifProfile>)
@Serializable data class PresetsView(val presets: List<OnvifPreset>)
@Serializable data class MappingInput(val profile: String)
@Serializable data class MoveInput(val id: String, val pan: Float = 0f, val tilt: Float = 0f, val zoom: Float = 0f)
@Serializable data class PresetInput(val token: String = "", val name: String = "")
@Serializable data class ConfigView(val cameras: List<CameraView>, val screen: ScreenInput, val settings: SettingsInput, val onvif: OnvifView)
@Serializable data class StatusView(val cameras: Map<String, CameraStatus>, val tv: TvState, val system: SystemInfo)
@Serializable data class TestView(val result: ProbeResult, val decodable: Boolean)
@Serializable data class ErrorView(val error: String)

private class ApiError(val status: HttpStatusCode, val code: String) : Exception(code)

private fun bad(code: String): Nothing = throw ApiError(HttpStatusCode.BadRequest, code)

class AdminServer(private val context: AdminContext) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    /** Silinen kameralar, geri alınabilsin diye bellekte tutulur. */
    private val trash = LinkedHashMap<String, Pair<Int, Camera>>()

    fun create(port: Int): EmbeddedServer<*, *> = embeddedServer(
        CIO,
        configure = {
            connector {
                this.port = port
                host = "0.0.0.0"
            }
            reuseAddress = true
        },
    ) {
        intercept(ApplicationCallPipeline.Plugins) {
            try {
                guard(call)
                proceed()
            } catch (e: ApiError) {
                call.reply(ErrorView.serializer(), ErrorView(e.code), e.status)
                finish()
            } catch (e: BackupException) {
                call.reply(ErrorView.serializer(), ErrorView(e.code), HttpStatusCode.BadRequest)
                finish()
            } catch (e: kotlinx.serialization.SerializationException) {
                call.reply(ErrorView.serializer(), ErrorView("bad_request"), HttpStatusCode.BadRequest)
                finish()
            }
        }
        routing {
            static()
            cameras()
            screenAndStatus()
            live()
            ptz()
            settings()
        }
    }

    // ------------------------------------------------------------------ koruma

    private fun guard(call: ApplicationCall) {
        val request = call.request
        call.response.header("X-Content-Type-Options", "nosniff")
        call.response.header("X-Frame-Options", "DENY")
        call.response.header("Referrer-Policy", "no-referrer")
        call.response.header("Cache-Control", "no-store")
        call.response.header(
            "Content-Security-Policy",
            "default-src 'self'; img-src 'self' data:; media-src blob:; frame-ancestors 'none'; base-uri 'none'; form-action 'self'",
        )
        if (!NetGuard.isLocal(request.local.remoteAddress)) throw ApiError(HttpStatusCode.Forbidden, "not_local")
        val host = request.header(HttpHeaders.Host)
        if (!NetGuard.hostAllowed(host, request.local.localPort)) throw ApiError(HttpStatusCode.Forbidden, "bad_host")
        val changes = request.httpMethod != HttpMethod.Get && request.httpMethod != HttpMethod.Head
        if (changes && !NetGuard.originAllowed(request.header(HttpHeaders.Origin), host!!)) {
            throw ApiError(HttpStatusCode.Forbidden, "bad_origin")
        }
        // Sayfada giriş yoktur. Özel başlık, başka bir sitenin tarayıcı üzerinden ayar
        // değiştirmesini engeller (ön denetim isteği yanıtlanmaz).
        if (changes && request.header("X-Nobet") == null) throw ApiError(HttpStatusCode.Forbidden, "csrf")
    }

    // ------------------------------------------------------------------ yardımcılar

    private fun describe(c: Camera) = "${c.name}, ${RtspAddress.parse(c.mainUrl)?.bare}, ${c.transport}, " +
        "${if (c.enabled) "açık" else "kapalı"}, şifre ${if (c.passwordEnc.isEmpty()) "yok" else "var"}"

    private suspend fun <T> ApplicationCall.reply(
        serializer: KSerializer<T>,
        value: T,
        status: HttpStatusCode = HttpStatusCode.OK,
    ) = respondText(json.encodeToString(serializer, value), ContentType.Application.Json, status)

    private suspend fun ApplicationCall.done() = respondText("{}", ContentType.Application.Json)

    private suspend fun <T> ApplicationCall.body(serializer: KSerializer<T>): T {
        val bytes = receiveChannel().readRemaining(MAX_BODY + 1L).readByteArray()
        if (bytes.size > MAX_BODY) throw ApiError(HttpStatusCode.PayloadTooLarge, "too_large")
        return try {
            json.decodeFromString(serializer, bytes.decodeToString())
        } catch (e: IllegalArgumentException) {
            bad("bad_request")
        }
    }

    private fun view(c: Camera) = CameraView(
        c.id, c.name, c.mainUrl, c.subUrl, c.username, c.passwordEnc.isNotEmpty(),
        c.transport, c.latency, c.audio, c.enabled, c.gridStream, c.fullStream, c.ptzProfile,
    )

    private fun configView(config: AppConfig) = ConfigView(
        config.cameras.map(::view),
        config.settings.run { ScreenInput(layout, rotationEnabled, rotationSeconds, showNames) },
        config.settings.run { SettingsInput(language, port, autostart, maxZoom) },
        config.settings.run { OnvifView(onvifHost, onvifPort, onvifUser, onvifPasswordEnc.isNotEmpty()) },
    )

    /** Formdan gelen veriyi doğrular; adrese gömülü kimlik bilgisini ayrı alanlara taşır. */
    private fun build(input: CameraInput, old: Camera?): Camera {
        val name = input.name.trim()
        if (name.isEmpty() || name.length > 60) bad("name")
        val main = RtspAddress.parse(input.mainUrl) ?: bad("main_url")
        val sub = if (input.subUrl.isBlank()) null else RtspAddress.parse(input.subUrl) ?: bad("sub_url")
        val username = input.username.ifEmpty { main.username.ifEmpty { sub?.username ?: "" } }
        val password = input.password.ifEmpty { main.password.ifEmpty { sub?.password ?: "" } }
        if (':' in username) bad("username")
        val sealed = when {
            password.isNotEmpty() -> context.secrets.seal(password)
            input.clearPassword -> ""
            else -> old?.passwordEnc ?: ""
        }
        val camera = Camera(
            id = old?.id ?: UUID.randomUUID().toString(),
            name = name,
            mainUrl = main.bare,
            subUrl = sub?.bare ?: "",
            username = username,
            passwordEnc = sealed,
            transport = input.transport,
            latency = input.latency,
            audio = input.audio,
            enabled = input.enabled,
            gridStream = input.gridStream,
            fullStream = input.fullStream,
            ptzProfile = old?.ptzProfile ?: "",
        )
        // Kayıtlı şifre yeni bir sunucuya kendiliğinden gönderilmez.
        if (password.isEmpty() && sealed.isNotEmpty() && !old!!.sameServers(camera)) bad("password_needed")
        return camera
    }

    // ------------------------------------------------------------------ yollar

    private fun io.ktor.server.routing.Route.static() {
        val files = mapOf(
            "/" to ("index.html" to ContentType.Text.Html),
            "/app.js" to ("app.js" to ContentType.Application.JavaScript),
            "/style.css" to ("style.css" to ContentType.Text.CSS),
            "/favicon.svg" to ("favicon.svg" to ContentType.Image.SVG),
        )
        for ((route, file) in files) {
            get(route) {
                val bytes = context.asset(file.first) ?: throw ApiError(HttpStatusCode.NotFound, "not_found")
                call.respondBytes(bytes, file.second)
            }
        }
    }

    private fun io.ktor.server.routing.Route.cameras() {
        get("/api/config") {
            call.reply(ConfigView.serializer(), configView(context.store.current()))
        }
        post("/api/cameras") {
            val camera = build(call.body(CameraInput.serializer()), null)
            context.store.update {
                if (it.cameras.size >= MAX_CAMERAS) bad("too_many")
                it.copy(cameras = it.cameras + camera)
            }
            context.log.add("Kamera eklendi: ${describe(camera)}")
            call.reply(CameraView.serializer(), view(camera))
        }
        put("/api/cameras/{id}") {
            val id = call.parameters["id"]
            val input = call.body(CameraInput.serializer())
            var saved: Camera? = null
            context.store.update { config ->
                val old = config.cameras.firstOrNull { it.id == id }
                    ?: throw ApiError(HttpStatusCode.NotFound, "not_found")
                val camera = build(input, old)
                saved = camera
                config.copy(cameras = config.cameras.map { if (it.id == id) camera else it })
            }
            context.log.add("Kamera kaydedildi: ${describe(saved!!)}")
            call.reply(CameraView.serializer(), view(saved!!))
        }
        delete("/api/cameras/{id}") {
            val id = call.parameters["id"]
            context.store.update { config ->
                val index = config.cameras.indexOfFirst { it.id == id }
                if (index < 0) throw ApiError(HttpStatusCode.NotFound, "not_found")
                synchronized(trash) {
                    trash[config.cameras[index].id] = index to config.cameras[index]
                    while (trash.size > 10) trash.remove(trash.keys.first())
                }
                context.log.add("Kamera silindi: ${config.cameras[index].name}")
                config.copy(cameras = config.cameras.filterNot { it.id == id })
            }
            call.done()
        }
        post("/api/cameras/{id}/restore") {
            val removed = synchronized(trash) { trash.remove(call.parameters["id"]) }
                ?: throw ApiError(HttpStatusCode.NotFound, "not_found")
            context.store.update { config ->
                val list = config.cameras.toMutableList()
                if (list.none { it.id == removed.second.id }) {
                    list.add(removed.first.coerceIn(0, list.size), removed.second)
                }
                context.log.add("Kamera geri alındı: ${removed.second.name}")
                config.copy(cameras = list)
            }
            call.done()
        }
        post("/api/cameras/{id}/duplicate") {
            context.store.update { config ->
                val index = config.cameras.indexOfFirst { it.id == call.parameters["id"] }
                if (index < 0) throw ApiError(HttpStatusCode.NotFound, "not_found")
                if (config.cameras.size >= MAX_CAMERAS) bad("too_many")
                val source = config.cameras[index]
                val copy = source.copy(id = UUID.randomUUID().toString(), name = "${source.name} (2)".take(60))
                context.log.add("Kamera kopyalandı: ${source.name}")
                config.copy(cameras = config.cameras.toMutableList().apply { add(index + 1, copy) })
            }
            call.done()
        }
        put("/api/order") {
            val ids = call.body(OrderInput.serializer()).ids
            context.store.update { config ->
                val byId = config.cameras.associateBy { it.id }
                if (ids.size != byId.size || ids.toSet() != byId.keys) bad("order")
                context.log.add("Kamera sırası değişti")
                config.copy(cameras = ids.map { byId.getValue(it) })
            }
            call.done()
        }
        post("/api/test") {
            val input = call.body(CameraInput.serializer())
            val old = context.store.current().cameras.firstOrNull { it.id == input.id }
            val address = RtspAddress.parse(input.mainUrl) ?: bad("main_url")
            val username = input.username.ifEmpty { address.username }
            var password = input.password.ifEmpty { address.password }
            // Kayıtlı şifre yalnızca kayıtlı sunucuya gönderilir.
            if (password.isEmpty() && !input.clearPassword && old != null) {
                val saved = listOf(old.mainUrl, old.subUrl).mapNotNull(RtspAddress::parse)
                if (saved.any { it.host == address.host && it.port == address.port }) {
                    password = context.secrets.open(old.passwordEnc) ?: ""
                }
            }
            val result = withContext(Dispatchers.IO) { context.probe(address.bare, username, password) }
            val decodable = !result.ok || result.width == 0 ||
                context.canDecode(result.codec, result.width, result.height)
            context.log.add(
                "Test ${address.bare}: " + if (result.ok) {
                    "tamam, ${result.width}x${result.height} ${result.codec}"
                } else {
                    "${result.error} ${result.detail}"
                },
            )
            call.reply(TestView.serializer(), TestView(result, decodable))
        }
    }

    /** Açık olan tek önizleme. Kameraya TV dışında en fazla bir bağlantı açılır. */
    private class Preview(val id: String) {
        @Volatile var stream: LiveStream? = null
        @Volatile var progressAt = System.nanoTime()
    }

    private val preview = AtomicReference<Preview?>()

    /** Önizleme hakkı olan sayfa: son açılan veya en son "burada izle" denen. */
    private var owner: String? = null
    private var ownerSeenAt = 0L

    /** [claim]: kullanıcı bu sayfada bir şey yaptı; hak bu sayfaya geçer. */
    @Synchronized
    private fun own(client: String, claim: Boolean): Boolean {
        val now = System.nanoTime()
        val lapsed = preview.get() == null && now - ownerSeenAt > OWNER_NANOS
        if (claim || owner == null || lapsed) owner = client
        if (owner != client) return false
        ownerSeenAt = now
        return true
    }

    /** TV önceliklidir: önizleme yalnızca TV bu kamerayı tek başına gösterip oynatırken açılır. */
    private fun previewAllowed(id: String) = context.board.tv.value.showsOnly(id) &&
        context.board.cameras.value[id]?.state == StreamState.PLAYING

    private fun end(session: Preview) {
        if (preview.compareAndSet(session, null)) session.stream?.close()
    }

    private fun io.ktor.server.routing.Route.live() {
        get("/api/live/{id}") {
            // Başka bir sitenin sayfası kamerayı açtıramasın.
            val site = call.request.header("Sec-Fetch-Site")
            if (site != null && site != "same-origin" && site != "none") {
                throw ApiError(HttpStatusCode.Forbidden, "bad_origin")
            }
            val id = call.parameters["id"].orEmpty()
            val camera = context.store.current().cameras.firstOrNull { it.id == id }
                ?: throw ApiError(HttpStatusCode.NotFound, "not_found")
            val client = call.request.queryParameters["client"].orEmpty()
            val claim = call.request.queryParameters["claim"] == "1"
            if (!own(client, claim)) throw ApiError(HttpStatusCode.Locked, "elsewhere")
            val from = call.request.local.remoteAddress
            // Yayın tek yere gider: öncekinin bağlantısı hemen kapatılır.
            if (preview.get() != null && claim) context.log.add("Canlı önizleme başka sayfaya geçiyor: $from")
            preview.getAndSet(null)?.stream?.close()
            if (!previewAllowed(id)) throw ApiError(HttpStatusCode.Conflict, "tv_first")
            val session = Preview(id)
            preview.getAndSet(session)?.stream?.close()
            var watchdog: Job? = null
            var startedAt = 0L
            try {
                val url = RtspAddress.playbackUrl(
                    camera.urlFor(camera.fullStream), camera.username, context.secrets.open(camera.passwordEnc) ?: "",
                ) ?: throw ApiError(HttpStatusCode.BadGateway, "live_failed")
                val stream = withContext(Dispatchers.IO) { context.live(url) }
                if (stream == null) {
                    context.log.add("Canlı önizleme açılamadı: ${camera.name}")
                    throw ApiError(HttpStatusCode.BadGateway, "live_failed")
                }
                session.stream = stream
                if (preview.get() !== session) {
                    stream.close()
                    throw ApiError(HttpStatusCode.Locked, "elsewhere")
                }
                session.progressAt = System.nanoTime()
                context.log.add("Canlı önizleme başladı: ${camera.name} -> $from")
                startedAt = System.nanoTime()
                // İzleyici yavaşsa veya kaybolduysa yazma takılı kalır. Aktarıcı kamerayı tutmasın
                // diye süreç dışarıdan kapatılır.
                watchdog = CoroutineScope(Dispatchers.IO).launch {
                    while (previewAllowed(id) && System.nanoTime() - session.progressAt < STALL_NANOS) delay(500)
                    end(session)
                }
                call.respondOutputStream(ContentType.parse(stream.contentType)) {
                    withContext(Dispatchers.IO) {
                        val buffer = ByteArray(64 * 1024)
                        while (preview.get() === session) {
                            val count = stream.input.read(buffer)
                            if (count < 0) break
                            write(buffer, 0, count)
                            flush()
                            session.progressAt = System.nanoTime()
                        }
                    }
                }
            } finally {
                watchdog?.cancel()
                if (startedAt != 0L) {
                    context.log.add("Canlı önizleme bitti: ${camera.name} -> $from, ${(System.nanoTime() - startedAt) / 1_000_000_000} sn")
                }
                end(session)
            }
        }
        post("/api/zoom") {
            val input = call.body(ZoomInput.serializer())
            val max = context.store.current().settings.maxZoom.toFloat()
            context.board.zoom.value = Zoom.of(input.id, input.z, input.x, input.y, max)
            call.done()
        }
    }

    // ------------------------------------------------------------------ PTZ

    private var client: Pair<String, OnvifClient>? = null
    private val ptzLock = Mutex()
    private val stops = ConcurrentHashMap<String, Job>()

    /** Kayıtlı ayarla istemci; ayar değişmedikçe yeniden bağlanmaz. */
    private fun onvif(settings: Settings): OnvifClient {
        if (settings.onvifHost.isEmpty()) throw ApiError(HttpStatusCode.Conflict, "onvif_off")
        val key = with(settings) { "$onvifHost|$onvifPort|$onvifUser|$onvifPasswordEnc" }
        client?.let { if (it.first == key) return it.second }
        val created = OnvifClient(
            settings.onvifHost, settings.onvifPort, settings.onvifUser,
            context.secrets.open(settings.onvifPasswordEnc) ?: "",
        )
        client = key to created
        return created
    }

    /** ONVIF çağrıları sırayla yapılır: "dur", önceki "git" komutunu geçemez. */
    private suspend fun <T> talk(what: String, block: () -> T): T = ptzLock.withLock {
        try {
            withContext(Dispatchers.IO) { block() }
        } catch (e: OnvifException) {
            context.log.add("ONVIF hatası ($what): ${e.code} ${e.message}")
            throw ApiError(HttpStatusCode.BadGateway, "onvif_${e.code}")
        }
    }

    private suspend fun target(id: String): Pair<Camera, OnvifClient> {
        val config = context.store.current()
        val camera = config.cameras.firstOrNull { it.id == id }
            ?: throw ApiError(HttpStatusCode.NotFound, "not_found")
        if (camera.ptzProfile.isEmpty()) throw ApiError(HttpStatusCode.Conflict, "no_ptz")
        return camera to onvif(config.settings)
    }

    private fun io.ktor.server.routing.Route.ptz() {
        put("/api/onvif") {
            val input = call.body(OnvifInput.serializer())
            val host = input.host.trim()
            val old = context.store.current().settings
            var sealed = ""
            var found = emptyList<OnvifProfile>()
            if (host.isNotEmpty()) {
                if (input.port !in 1..65535) bad("onvif_host")
                val local = withContext(Dispatchers.IO) {
                    host.none { it in "/@?# " } &&
                        runCatching { NetGuard.isLocal(InetAddress.getByName(host).hostAddress!!) }.getOrDefault(false)
                }
                if (!local) bad("onvif_host")
                val same = host == old.onvifHost && input.port == old.onvifPort
                sealed = when {
                    input.password.isNotEmpty() -> context.secrets.seal(input.password)
                    input.clearPassword -> ""
                    // Kayıtlı şifre başka bir aygıta gönderilmez.
                    old.onvifPasswordEnc.isNotEmpty() && !same -> bad("password_needed")
                    else -> old.onvifPasswordEnc
                }
                val probe = OnvifClient(host, input.port, input.username, context.secrets.open(sealed) ?: "")
                found = talk("$host:${input.port}") { probe.profiles() }
                context.log.add(
                    "ONVIF bağlandı: $host:${input.port}, " +
                        found.joinToString { "${it.name}${if (it.ptz) " (PTZ)" else ""}" },
                )
            } else {
                context.log.add("ONVIF kapatıldı")
            }
            context.store.update {
                it.copy(
                    settings = it.settings.copy(
                        onvifHost = host, onvifPort = input.port, onvifUser = input.username,
                        onvifPasswordEnc = sealed,
                    ),
                )
            }
            call.reply(ProfilesView.serializer(), ProfilesView(found))
        }
        get("/api/onvif/profiles") {
            val client = onvif(context.store.current().settings)
            call.reply(ProfilesView.serializer(), ProfilesView(talk("profiller") { client.profiles() }))
        }
        put("/api/cameras/{id}/ptz") {
            val id = call.parameters["id"]
            val profile = call.body(MappingInput.serializer()).profile.take(200)
            context.store.update { config ->
                val camera = config.cameras.firstOrNull { it.id == id }
                    ?: throw ApiError(HttpStatusCode.NotFound, "not_found")
                context.log.add("PTZ eşleştirme: ${camera.name} -> ${profile.ifEmpty { "yok" }}")
                config.copy(cameras = config.cameras.map { if (it.id == id) it.copy(ptzProfile = profile) else it })
            }
            call.done()
        }
        post("/api/ptz") {
            val input = call.body(MoveInput.serializer())
            val (camera, client) = target(input.id)
            fun speed(v: Float) = if (v.isFinite()) v.coerceIn(-1f, 1f) else 0f
            val pan = speed(input.pan)
            val tilt = speed(input.tilt)
            val zoom = speed(input.zoom)
            val profile = camera.ptzProfile
            stops.remove(profile)?.cancel()
            if (pan == 0f && tilt == 0f && zoom == 0f) {
                talk(camera.name) { client.stop(profile) }
            } else {
                talk(camera.name) { client.move(profile, pan, tilt, zoom) }
                // Tarayıcı kaybolursa kamera dönmeye devam etmesin.
                stops[profile] = CoroutineScope(Dispatchers.IO).launch {
                    delay(PTZ_STOP_MS)
                    runCatching { talk(camera.name) { client.stop(profile) } }
                }
            }
            call.done()
        }
        get("/api/ptz/{id}/presets") {
            val (camera, client) = target(call.parameters["id"].orEmpty())
            val presets = talk(camera.name) { client.presets(camera.ptzProfile) }
            call.reply(PresetsView.serializer(), PresetsView(presets.take(64)))
        }
        post("/api/ptz/{id}/preset") {
            val token = call.body(PresetInput.serializer()).token.take(200)
            val (camera, client) = target(call.parameters["id"].orEmpty())
            talk(camera.name) { client.gotoPreset(camera.ptzProfile, token) }
            context.log.add("PTZ konuma git: ${camera.name} $token")
            call.done()
        }
        post("/api/ptz/{id}/preset/save") {
            val name = call.body(PresetInput.serializer()).name.trim().take(40)
            if (name.isEmpty()) bad("preset_name")
            val (camera, client) = target(call.parameters["id"].orEmpty())
            talk(camera.name) { client.savePreset(camera.ptzProfile, name) }
            context.log.add("PTZ konum kaydedildi: ${camera.name} \"$name\"")
            call.done()
        }
    }

    private fun io.ktor.server.routing.Route.screenAndStatus() {
        put("/api/screen") {
            val input = call.body(ScreenInput.serializer())
            context.store.update {
                it.copy(
                    settings = it.settings.copy(
                        layout = input.layout,
                        rotationEnabled = input.rotationEnabled,
                        rotationSeconds = input.rotationSeconds.coerceIn(5, 3600),
                        showNames = input.showNames,
                    ),
                )
            }
            context.log.add(
                "Düzen ayarı: ${input.layout}, sırayla gezme ${if (input.rotationEnabled) "${input.rotationSeconds} sn" else "kapalı"}, " +
                    "adlar ${if (input.showNames) "açık" else "kapalı"}",
            )
            call.done()
        }
        post("/api/view") {
            val input = call.body(ViewInput.serializer())
            context.board.request(input.action, input.id)
            call.done()
        }
        post("/api/tv/open") {
            context.log.add("Web: TV ekranını aç")
            if (!context.openWall()) throw ApiError(HttpStatusCode.Conflict, "no_overlay")
            call.done()
        }
        post("/api/safe-mode/clear") {
            context.log.add("Web: güvenli moddan çıkıldı")
            context.clearSafeMode()
            call.done()
        }
        get("/api/status") {
            call.reply(StatusView.serializer(), status())
        }
        get("/api/events") {
            call.respondTextWriter(ContentType.Text.EventStream) {
                // İstemci ayrılınca yazma hata verir ve döngü biter.
                while (true) {
                    write("data: ${json.encodeToString(StatusView.serializer(), status())}\n\n")
                    flush()
                    delay(1_500)
                }
            }
        }
        get("/api/logs") {
            call.response.header(
                HttpHeaders.ContentDisposition,
                ContentDisposition.Attachment.withParameter("filename", "nobet-gunluk.txt").toString(),
            )
            call.respondText(context.log.dump())
        }
    }

    private fun status() = StatusView(context.board.cameras.value, context.board.tv.value, context.system())

    private fun io.ktor.server.routing.Route.settings() {
        put("/api/settings") {
            val input = call.body(SettingsInput.serializer())
            if (input.language !in setOf("tr", "en")) bad("language")
            if (input.port !in 1024..65535) bad("port")
            if (input.maxZoom !in 2..Zoom.MAX.toInt()) bad("max_zoom")
            context.store.update {
                it.copy(
                    settings = it.settings.copy(
                        language = input.language, port = input.port, autostart = input.autostart,
                        maxZoom = input.maxZoom,
                    ),
                )
            }
            context.log.add(
                "Ayarlar: dil ${input.language}, port ${input.port}, açılışta başlat ${if (input.autostart) "açık" else "kapalı"}, " +
                    "en fazla zoom ${input.maxZoom}x",
            )
            // Sınır düşürüldüyse TV'deki büyütme de küçülür.
            val zoom = context.board.zoom.value
            context.board.zoom.value = Zoom.of(zoom.id, zoom.z, zoom.x, zoom.y, input.maxZoom.toFloat())
            call.done()
        }
        post("/api/backup") {
            context.log.add("Yedek alındı")
            call.respondText(Backup.export(context.store.current()), ContentType.Application.Json)
        }
        post("/api/restore") {
            val input = call.body(BackupInput.serializer())
            val restored = context.store.update { Backup.restore(it, input.data) }
            context.log.add("Yedek geri yüklendi: ${restored.cameras.size} kamera")
            call.done()
        }
    }

    companion object {
        const val MAX_BODY = 256 * 1024
        const val PTZ_STOP_MS = 2_000L
        const val STALL_NANOS = 5_000_000_000L
        const val OWNER_NANOS = 15_000_000_000L
        const val MAX_CAMERAS = 64
    }
}
