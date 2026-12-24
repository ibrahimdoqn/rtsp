package tr.nobet.tv.web

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.request.receiveText
import io.ktor.server.response.respondText
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.runBlocking

/** Testler için ONVIF aygıtı: parola özetini gerçekten doğrular. */
class FakeOnvif(private val user: String, private val password: String) {
    val requests = CopyOnWriteArrayList<String>()

    private val server = embeddedServer(CIO, port = 0, host = "127.0.0.1") {
        routing {
            post("/onvif/{service}") {
                val body = call.receiveText()
                val action = body.substringAfter("<s:Body>").substringAfter('<').takeWhile { it != ' ' && it != '/' && it != '>' }
                if (action != "GetSystemDateAndTime" && !authorised(body)) {
                    call.respondText("<Fault>ter:NotAuthorized</Fault>", status = HttpStatusCode.BadRequest)
                    return@post
                }
                requests += body.substringAfter("<s:Body>")
                call.respondText(envelope(reply(action)), ContentType.parse("application/soap+xml"))
            }
        }
    }.also { it.start(wait = false) }

    val port: Int = runBlocking { server.engine.resolvedConnectors().first().port }

    fun stop() = server.stop(0, 200)

    private fun authorised(body: String): Boolean {
        fun tag(name: String) = Regex("<$name[^>]*>([^<]*)</$name>").find(body)?.groupValues?.get(1)
        val nonce = tag("Nonce") ?: return false
        val digest = MessageDigest.getInstance("SHA-1").run {
            update(Base64.getDecoder().decode(nonce))
            update(tag("Created")!!.toByteArray())
            digest(password.toByteArray())
        }
        return tag("Username") == user && tag("Password") == Base64.getEncoder().encodeToString(digest)
    }

    private fun envelope(body: String) =
        "<e:Envelope xmlns:e=\"http://www.w3.org/2003/05/soap-envelope\" xmlns:t=\"urn:t\"><e:Body>$body</e:Body></e:Envelope>"

    private fun reply(action: String) = when (action) {
        "GetCapabilities" -> "<t:R><t:Media><t:XAddr>http://10.9.9.9/onvif/media</t:XAddr></t:Media>" +
            "<t:PTZ><t:XAddr>http://10.9.9.9/onvif/ptz</t:XAddr></t:PTZ></t:R>"
        "GetProfiles" -> "<t:R><t:Profiles token=\"Profile_1\"><t:Name>Kanal 1</t:Name><t:PTZConfiguration/></t:Profiles></t:R>"
        "GetPresets" -> "<t:R><t:Preset token=\"1\"><t:Name>Kapı</t:Name></t:Preset></t:R>"
        else -> "<t:R/>"
    }
}
