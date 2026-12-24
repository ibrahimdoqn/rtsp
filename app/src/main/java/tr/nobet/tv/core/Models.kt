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

/** Seçilebilen birleştirme yüzeyi genişlikleri (720p … 4K). */
val COMPOSITE_WIDTHS = listOf(1280, 1920, 2544, 2560, 3840)

/** Seçilebilen çizim sıklığı sınırları (kare/sn). */
val COMPOSITE_FPS = listOf(15, 20, 25, 30, 60)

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
    /** Deneme: 4'lü ızgarayı GPU ile tek yüzeyde birleştir. */
    val composite: Boolean = false,
    /** Birleştirilmiş yüzeyin genişliği; yükseklik 16:9 orandan bulunur. */
    val compositeWidth: Int = 1920,
    /** Birleştirilmiş ızgaranın saniyede en çok çizim sayısı; düşük değer kutuyu daha az ısıtır. */
    val compositeFps: Int = 15,
    /** 2560x1440 yüzey için deneme yöntemi: 0 normal, 1 saydamlıksız, 2 16 bit, 3 iki yarım, 4 taşırmalı. */
    val compositeMethod: Int = 0,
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
