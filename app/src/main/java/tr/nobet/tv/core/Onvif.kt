package tr.nobet.tv.core

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.Base64
import javax.xml.parsers.DocumentBuilderFactory
import kotlinx.serialization.Serializable
import org.w3c.dom.Element

/** [ptz]: bu profilde kamera çevirme açık. */
@Serializable
data class OnvifProfile(val token: String, val name: String, val ptz: Boolean)

@Serializable
data class OnvifPreset(val token: String, val name: String)

/** [code]: auth, unreachable, failed. */
class OnvifException(val code: String, message: String) : IOException(message)

/**
 * PTZ için gereken kadar ONVIF. Aygıtın bildirdiği hizmet adreslerinin yalnızca yolu alınır; sunucu ve
 * port her zaman kullanıcının girdiği adrestir, böylece şifre başka bir yere gönderilmez.
 */
class OnvifClient(
    private val host: String,
    private val port: Int,
    private val username: String,
    private val password: String,
    private val timeoutMs: Int = 4_000,
) {
    private var mediaPath: String? = null
    private var ptzPath: String? = null

    /** Aygıtın saati ile bizimki arasındaki fark; parola özeti aygıt saatine göre hesaplanır. */
    private var clockOffset = 0L
    private val random = SecureRandom()

    @Synchronized
    private fun connect() {
        if (ptzPath != null) return
        clockOffset = runCatching { deviceTime().epochSecond - Instant.now().epochSecond }.getOrDefault(0L)
        val reply = call(
            DEVICE_PATH,
            """<GetCapabilities xmlns="http://www.onvif.org/ver10/device/wsdl"><Category>All</Category></GetCapabilities>""",
        )
        fun path(service: String) = reply.all(service).firstOrNull()?.all("XAddr")?.firstOrNull()?.textContent?.trim()
            ?.let { runCatching { URI(it).rawPath }.getOrNull() }?.takeIf { it.startsWith("/") }
        mediaPath = path("Media") ?: throw OnvifException("failed", "Aygıt medya hizmeti bildirmedi")
        ptzPath = path("PTZ") ?: throw OnvifException("failed", "Aygıt PTZ hizmeti bildirmedi")
    }

    private fun deviceTime(): Instant {
        val reply = call(
            DEVICE_PATH,
            """<GetSystemDateAndTime xmlns="http://www.onvif.org/ver10/device/wsdl"/>""",
            auth = false,
        )
        val utc = reply.all("UTCDateTime").first()
        fun n(tag: String) = utc.all(tag).first().textContent.trim().toInt()
        return ZonedDateTime.of(n("Year"), n("Month"), n("Day"), n("Hour"), n("Minute"), n("Second"), 0, ZoneOffset.UTC)
            .toInstant()
    }

    fun profiles(): List<OnvifProfile> {
        connect()
        return call(mediaPath!!, """<GetProfiles xmlns="http://www.onvif.org/ver10/media/wsdl"/>""")
            .all("Profiles").map { profile ->
                val token = profile.getAttribute("token")
                val name = profile.children("Name").firstOrNull()?.textContent?.trim().orEmpty()
                OnvifProfile(token, name.ifEmpty { token }, profile.all("PTZConfiguration").isNotEmpty())
            }
    }

    /** Hızlar -1..1. Komut yenilenmezse kamera [seconds] sonra kendisi durur. */
    fun move(profile: String, pan: Float, tilt: Float, zoom: Float, seconds: Int = 2) {
        connect()
        val velocity = buildString {
            if (pan != 0f || tilt != 0f) append("""<PanTilt xmlns="$SCHEMA" x="$pan" y="$tilt"/>""")
            if (zoom != 0f) append("""<Zoom xmlns="$SCHEMA" x="$zoom"/>""")
        }
        ptz("ContinuousMove", profile, "<Velocity>$velocity</Velocity><Timeout>PT${seconds}S</Timeout>")
    }

    fun stop(profile: String) {
        connect()
        ptz("Stop", profile, "<PanTilt>true</PanTilt><Zoom>true</Zoom>")
    }

    fun presets(profile: String): List<OnvifPreset> {
        connect()
        return ptz("GetPresets", profile, "").all("Preset").map { preset ->
            val token = preset.getAttribute("token")
            OnvifPreset(token, preset.children("Name").firstOrNull()?.textContent?.trim().orEmpty().ifEmpty { token })
        }
    }

    fun gotoPreset(profile: String, preset: String) {
        connect()
        ptz("GotoPreset", profile, "<PresetToken>${escape(preset)}</PresetToken>")
    }

    fun savePreset(profile: String, name: String) {
        connect()
        ptz("SetPreset", profile, "<PresetName>${escape(name)}</PresetName>")
    }

    private fun ptz(action: String, profile: String, body: String) = call(
        ptzPath!!,
        """<$action xmlns="http://www.onvif.org/ver20/ptz/wsdl"><ProfileToken>${escape(profile)}</ProfileToken>$body</$action>""",
    )

    private fun security(): String {
        val nonce = ByteArray(16).also(random::nextBytes)
        val created = Instant.now().plusSeconds(clockOffset).truncatedTo(ChronoUnit.SECONDS).toString()
        val digest = MessageDigest.getInstance("SHA-1").run {
            update(nonce)
            update(created.toByteArray())
            digest(password.toByteArray())
        }
        val base64 = Base64.getEncoder()
        return """<s:Header><Security s:mustUnderstand="1" xmlns="$WSSE"><UsernameToken>""" +
            "<Username>${escape(username)}</Username>" +
            """<Password Type="$PASSWORD_DIGEST">${base64.encodeToString(digest)}</Password>""" +
            "<Nonce>${base64.encodeToString(nonce)}</Nonce>" +
            """<Created xmlns="$WSU">$created</Created></UsernameToken></Security></s:Header>"""
    }

    private fun call(path: String, body: String, auth: Boolean = true): Element {
        val envelope = """<?xml version="1.0" encoding="utf-8"?><s:Envelope xmlns:s="http://www.w3.org/2003/05/soap-envelope">""" +
            (if (auth && username.isNotEmpty()) security() else "") + "<s:Body>$body</s:Body></s:Envelope>"
        val (status, text) = try {
            post(path, envelope.toByteArray())
        } catch (e: IOException) {
            throw OnvifException("unreachable", "${e.javaClass.simpleName}: ${e.message}")
        }
        if (status == 401 || status == 403 || AUTH_FAULT.containsMatchIn(text)) {
            throw OnvifException("auth", "Kullanıcı adı veya şifre kabul edilmedi (HTTP $status)")
        }
        val document = parse(text) ?: throw OnvifException("failed", "HTTP $status: ONVIF yanıtı değil")
        if (status != 200) {
            val reason = document.all("Text").firstOrNull()?.textContent?.trim()
            throw OnvifException("failed", "HTTP $status ${reason.orEmpty()}".trim().take(200))
        }
        return document
    }

    private fun post(path: String, body: ByteArray): Pair<Int, String> {
        val h = if (':' in host) "[$host]" else host
        val connection = URL("http://$h:$port$path").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = timeoutMs
            connection.readTimeout = timeoutMs
            connection.requestMethod = "POST"
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/soap+xml; charset=utf-8")
            connection.outputStream.use { it.write(body) }
            val status = connection.responseCode
            val stream = if (status < 400) connection.inputStream else connection.errorStream
            val bytes = stream?.use { it.readNBytesCompat(MAX_REPLY) } ?: ByteArray(0)
            return status to bytes.decodeToString()
        } finally {
            connection.disconnect()
        }
    }

    private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        while (out.size() < limit) {
            val count = read(buffer)
            if (count < 0) break
            out.write(buffer, 0, count)
        }
        return out.toByteArray()
    }

    /** DTD içeren yanıt ayrıştırılmaz (dış varlık saldırısı). */
    private fun parse(text: String): Element? {
        if (text.contains("<!DOCTYPE", ignoreCase = true)) return null
        return runCatching {
            val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            factory.newDocumentBuilder().parse(text.byteInputStream()).documentElement
        }.getOrNull()
    }

    private fun Element.all(name: String): List<Element> {
        val nodes = getElementsByTagNameNS("*", name)
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    private fun Element.children(name: String) = all(name).filter { it.parentNode === this }

    private fun escape(value: String) =
        value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private companion object {
        const val DEVICE_PATH = "/onvif/device_service"
        const val MAX_REPLY = 1024 * 1024
        const val SCHEMA = "http://www.onvif.org/ver10/schema"
        const val WSSE = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd"
        const val WSU = "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd"
        const val PASSWORD_DIGEST =
            "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordDigest"
        val AUTH_FAULT = Regex("NotAuthorized|FailedAuthentication", RegexOption.IGNORE_CASE)
    }
}
