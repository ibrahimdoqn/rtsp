package tr.nobet.tv.core

import kotlinx.serialization.Serializable

enum class Transport { AUTO, TCP, UDP }

enum class LatencyProfile { LOW, BALANCED, STABLE }

enum class StreamKind { MAIN, SUB }

@Serializable
data class Camera(
    val id: String,
    val name: String,
    /** Kimlik bilgisi içermeyen RTSP adresi. */
    val mainUrl: String,
    val subUrl: String = "",
    val username: String = "",
    /** [SecretBox] ile şifrelenmiş; boşsa şifre yok. */
    val passwordEnc: String = "",
    val transport: Transport = Transport.TCP,
    val latency: LatencyProfile = LatencyProfile.BALANCED,
    val audio: Boolean = false,
    val enabled: Boolean = true,
    val gridStream: StreamKind = StreamKind.SUB,
    val fullStream: StreamKind = StreamKind.MAIN,
    /** Bu kameranın ONVIF aygıtı (görüntü adresinden bağımsız). Boş adres: PTZ yok. */
    val onvifHost: String = "",
    val onvifPort: Int = 80,
    val onvifUser: String = "",
    val onvifPasswordEnc: String = "",
    /** ONVIF profil kimliği; boşsa bu kamerada PTZ yok. */
    val ptzProfile: String = "",
) {
    /** İstenen akış tanımlı değilse diğerine düşer. */
    fun urlFor(kind: StreamKind): String =
        if (kind == StreamKind.SUB && subUrl.isNotBlank()) subUrl else mainUrl
}

@Serializable
data class Settings(
    val layout: WallLayout = WallLayout.QUAD,
    val rotationEnabled: Boolean = false,
    val rotationSeconds: Int = 15,
    val showNames: Boolean = true,
    val autostart: Boolean = true,
    val language: String = "tr",
    val port: Int = 8080,
    val maxZoom: Int = 3,
    /** Web arayüzündeki PTZ ve zoom özellikleri; Ayarlar'dan açılıp kapatılır. */
    val opticalZoom: Boolean = true,
    val presets: Boolean = true,
    val ptzSpeed: Boolean = false,
    val digitalZoom: Boolean = false,
)

@Serializable
data class AppConfig(
    val schema: Int = SCHEMA,
    val cameras: List<Camera> = emptyList(),
    val settings: Settings = Settings(),
) {
    companion object {
        const val SCHEMA = 1
    }
}
