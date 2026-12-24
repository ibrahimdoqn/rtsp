package tr.nobet.tv.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable

@Serializable
data class CameraStatus(
    val state: StreamState,
    val error: StreamError? = null,
    /** Teknik ayrıntı; yalnızca yönetim sayfasında gösterilir. */
    val detail: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val codec: String = "",
    val fps: Float = 0f,
    val decoder: String = "",
    val software: Boolean = false,
    val reconnects: Int = 0,
    val dropped: Int = 0,
    val stream: StreamKind = StreamKind.MAIN,
    /** Görüntü bu kutucuk için çok büyük; donanım katmanı yerine GPU ile çizilir. */
    val overScaled: Boolean = false,
)

enum class ViewAction { WALL, FULLSCREEN, NEXT, PREVIOUS, RELOAD }

/** Tek kamera görünümünde büyütme: [z] kat, [x]/[y] görünen bölgenin sol üst köşesi (0..1). */
@Serializable
data class Zoom(val id: String = "", val z: Float = 1f, val x: Float = 0f, val y: Float = 0f) {
    companion object {
        const val MAX = 8f

        fun of(id: String, z: Float, x: Float, y: Float, max: Float = MAX): Zoom {
            if (!z.isFinite() || !x.isFinite() || !y.isFinite() || z <= 1f) return Zoom()
            val scale = z.coerceAtMost(max.coerceIn(1f, MAX))
            val limit = 1f - 1f / scale
            return Zoom(id, scale, x.coerceIn(0f, limit), y.coerceIn(0f, limit))
        }
    }
}

/** TV'nin o an ne gösterdiği; yönetim sayfası kumanda yerine bunu kullanır. */
@Serializable
data class TvState(
    val foreground: Boolean = false,
    val layout: WallLayout = WallLayout.QUAD,
    val page: Int = 0,
    val pageCount: Int = 1,
    val visible: List<String> = emptyList(),
    val fullscreen: String? = null,
    val zoom: Zoom = Zoom(),
) {
    /** TV yalnızca bu kamerayı mı gösteriyor (tek kamera düzeni veya tam ekran). */
    fun showsOnly(id: String): Boolean = foreground &&
        (fullscreen == id || fullscreen == null && layout == WallLayout.SINGLE && visible.firstOrNull() == id)
}

/** Ekrandaki yayınların canlı durumu ve yönetim sayfasından gelen görünüm istekleri. */
class StatusBoard {
    val cameras = MutableStateFlow<Map<String, CameraStatus>>(emptyMap())
    val tv = MutableStateFlow(TvState())

    val zoom = MutableStateFlow(Zoom())

    data class ViewRequest(val serial: Int, val action: ViewAction, val cameraId: String?)

    val view = MutableStateFlow(ViewRequest(0, ViewAction.WALL, null))
    private var handled = 0

    fun request(action: ViewAction, cameraId: String? = null) =
        view.update { ViewRequest(it.serial + 1, action, cameraId) }

    /** İstek henüz uygulanmadıysa döner; TV kapalıyken gelen istek açılınca uygulanır. */
    @Synchronized
    fun take(request: ViewRequest): ViewRequest? {
        if (request.serial <= handled) return null
        handled = request.serial
        return request
    }

    fun put(id: String, status: CameraStatus) = cameras.update { it + (id to status) }

    fun retain(ids: Set<String>) = cameras.update { map -> map.filterKeys { it in ids } }
}
