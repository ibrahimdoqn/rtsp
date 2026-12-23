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
)

enum class ViewAction { WALL, FULLSCREEN, NEXT, PREVIOUS }

/** TV'nin o an ne gösterdiği; yönetim sayfası kumanda yerine bunu kullanır. */
@Serializable
data class TvState(
    val foreground: Boolean = false,
    val layout: WallLayout = WallLayout.QUAD,
    val page: Int = 0,
    val pageCount: Int = 1,
    val visible: List<String> = emptyList(),
    val fullscreen: String? = null,
)

/** Ekrandaki yayınların canlı durumu ve yönetim sayfasından gelen görünüm istekleri. */
class StatusBoard {
    val cameras = MutableStateFlow<Map<String, CameraStatus>>(emptyMap())
    val tv = MutableStateFlow(TvState())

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
