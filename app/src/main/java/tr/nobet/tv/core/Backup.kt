package tr.nobet.tv.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BackupFile(
    val app: String = "nobet",
    val version: Int = 1,
    val cameras: List<Camera>,
    val settings: Settings,
)

class BackupException(val code: String) : Exception(code)

/**
 * Kamera listesi ve ayarlar. Yönetim sayfası girişsiz olduğundan kamera şifreleri
 * yedeğe hiçbir biçimde girmez.
 */
object Backup {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

    fun export(config: AppConfig): String = json.encodeToString(
        BackupFile.serializer(),
        BackupFile(cameras = config.cameras.map { it.copy(passwordEnc = "") }, settings = config.settings.copy(onvifPasswordEnc = "")),
    )

    /** Port korunur. Aynı kimlikli ve aynı sunuculu kameranın kayıtlı şifresi kalır. */
    fun restore(current: AppConfig, text: String): AppConfig {
        val file = runCatching { json.decodeFromString(BackupFile.serializer(), text) }
            .getOrElse { throw BackupException("bad_file") }
        if (file.app != "nobet" || file.version != 1) throw BackupException("bad_file")
        if (file.cameras.any { RtspAddress.parse(it.mainUrl) == null || it.id.isBlank() } ||
            file.cameras.map { it.id }.toSet().size != file.cameras.size
        ) throw BackupException("bad_file")

        val old = current.cameras.associateBy { it.id }
        val cameras = file.cameras.map { camera ->
            val sealed = old[camera.id]?.takeIf { it.sameServers(camera) }?.passwordEnc ?: ""
            camera.copy(passwordEnc = sealed)
        }
        // ONVIF şifresi yalnızca aynı aygıt için korunur.
        val now = current.settings
        val sealed = if (file.settings.onvifHost == now.onvifHost && file.settings.onvifPort == now.onvifPort) {
            now.onvifPasswordEnc
        } else {
            ""
        }
        return current.copy(
            cameras = cameras,
            settings = file.settings.copy(port = now.port, onvifPasswordEnc = sealed),
        )
    }
}

/** [next] kayıtlı şifrenin daha önce gönderilmediği bir sunucu içermiyorsa true. */
fun Camera.sameServers(next: Camera): Boolean {
    fun servers(c: Camera) = listOf(c.mainUrl, c.subUrl).mapNotNull(RtspAddress::parse).map { it.host to it.port }.toSet()
    return servers(this).containsAll(servers(next))
}
