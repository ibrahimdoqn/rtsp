package tr.nobet.tv.tv

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.TextUtils
import android.view.Gravity
import android.view.SurfaceView
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import tr.nobet.tv.R
import tr.nobet.tv.core.CameraStatus
import tr.nobet.tv.core.Layouts
import tr.nobet.tv.core.PlaybackMode
import tr.nobet.tv.core.Rect
import tr.nobet.tv.core.StreamError
import tr.nobet.tv.core.StreamKind
import tr.nobet.tv.core.StreamState
import tr.nobet.tv.core.StreamSupervisor
import tr.nobet.tv.core.Zoom
import tr.nobet.tv.player.Media3StreamPlayer
import tr.nobet.tv.player.StreamPlayer
import tr.nobet.tv.player.VlcStreamPlayer
import kotlin.math.roundToInt

/** Bir yayının neyle, nasıl oynatılacağı. Değişmeyen kutucuk yeniden açılmaz. */
data class TileSpec(
    val cameraId: String,
    /** null: adres geçersiz. */
    val request: StreamPlayer.Request?,
    val stream: StreamKind,
    /** 0 değilse görüntü ayrı katmana değil, bu genişlikteki ortak birleştiriciye çizilir. */
    val composite: Int = 0,
    val playback: PlaybackMode = PlaybackMode.IMMEDIATE,
)

/** Duvardaki tek kutucuk: video, ad, durum iletisi, odak çerçevesi ve yayının yaşam döngüsü. */
class CameraTile(
    context: Context,
    val spec: TileSpec,
    private val onChanged: () -> Unit,
    private val slot: GridCompositor.Slot? = null,
) : FrameLayout(context) {

    private val surface = if (slot == null) SurfaceView(context) else null
    private val title = context.text(20f, R.color.text, bold = true)
    private val message = context.text(16f, R.color.muted)
    private val hint = context.text(13f, R.color.muted)
    private val panel = context.column(title, message, hint).apply {
        setBackgroundColor(0xFF11161D.toInt())
        setPadding(context.dp(16), context.dp(8), context.dp(16), context.dp(8))
    }
    private val nameDot = View(context)
    private val name = context.text(14f, R.color.text, bold = true).apply {
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    private val pill = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundResource(R.drawable.pill)
        setPadding(context.dp(12), context.dp(5), context.dp(14), context.dp(5))
        addView(nameDot, LinearLayout.LayoutParams(context.dp(9), context.dp(9)).apply { marginEnd = context.dp(8) })
        addView(name)
    }
    private val focusBorder = View(context).apply { setBackgroundResource(R.drawable.focus_border) }

    private val handler = Handler(Looper.getMainLooper())
    private val supervisor = StreamSupervisor(
        spec.request?.latency ?: tr.nobet.tv.core.LatencyProfile.BALANCED,
    )
    private var player: StreamPlayer? = null
    private var area = Rect(0, 0, 1, 1)
    private var videoWidth = 0
    private var videoHeight = 0
    private var detail = ""
    private var zoom = Zoom()
    private var stats = StreamPlayer.Stats()
    private var fps = 0f
    private var lastFrames = 0
    private var lastSampleAt = 0L
    private var released = false
    private var attempt = 0

    var cameraName: String = ""
        set(value) {
            field = value
            name.text = value
            title.text = value
        }
    var namesVisible = true
        set(value) {
            field = value
            refresh()
        }
    var focusVisible = false
        set(value) {
            field = value
            focusBorder.visibility = if (value) VISIBLE else GONE
        }

    init {
        surface?.let { addView(it) }
        addView(panel, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(
            pill,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.START)
                .apply { setMargins(context.dp(10), 0, context.dp(10), context.dp(10)) },
        )
        addView(focusBorder, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        focusBorder.visibility = GONE
    }

    fun place(rect: Rect) {
        if (rect == area && layoutParams != null) return
        area = rect
        slot?.place(rect)
        layoutParams = LayoutParams(rect.width, rect.height).apply {
            leftMargin = rect.x
            topMargin = rect.y
        }
        placeVideo()
    }

    private fun placeVideo() {
        val surface = surface ?: return
        val fit = Layouts.fit(Rect(0, 0, area.width, area.height), videoWidth, videoHeight)
        // Büyütmede video yüzeyi ekrandan taşacak kadar büyütülüp kaydırılır.
        val width = (fit.width * zoom.z).roundToInt()
        val height = (fit.height * zoom.z).roundToInt()
        surface.layoutParams = LayoutParams(width, height).apply {
            leftMargin = fit.x - (zoom.x * width).roundToInt()
            topMargin = fit.y - (zoom.y * height).roundToInt()
        }
    }

    fun setZoom(value: Zoom) {
        if (value == zoom) return
        zoom = value
        placeVideo()
    }

    fun start() {
        val now = SystemClock.elapsedRealtime()
        supervisor.start(now)
        if (spec.request == null) {
            supervisor.onFailure(now, StreamError.BAD_ADDRESS)
        } else {
            play()
        }
        refresh()
    }

    private fun play() {
        val request = spec.request ?: return
        attempt++
        lastFrames = 0
        lastSampleAt = SystemClock.elapsedRealtime()
        val current = player ?: (if (spec.playback == PlaybackMode.VLC || spec.playback == PlaybackMode.VLC_LOWEST) {
            VlcStreamPlayer(context, listener, lowest = spec.playback == PlaybackMode.VLC_LOWEST)
        } else {
            Media3StreamPlayer(context, listener, immediate = spec.playback == PlaybackMode.IMMEDIATE)
        }).also { player = it }
        val output = if (slot != null) StreamPlayer.Output.Buffer(slot.surface) else StreamPlayer.Output.View(surface!!)
        runCatching { current.play(output, request) }.onFailure {
            fail(StreamError.UNSUPPORTED, it.javaClass.simpleName)
        }
    }

    private val listener = object : StreamPlayer.Listener {
        override fun onVideoSize(width: Int, height: Int) {
            videoWidth = width
            videoHeight = height
            slot?.videoSize(width, height)
            placeVideo()
        }

        override fun onFirstFrame() {
            supervisor.onFirstFrame(SystemClock.elapsedRealtime())
            detail = ""
            refresh()
            onChanged()
        }

        // Oynatıcı kendi geri çağrısının içinde bırakılmaz.
        override fun onError(error: StreamError, detail: String) {
            val current = attempt
            handler.post { if (!released && current == attempt) fail(error, detail) }
        }
    }

    private fun fail(error: StreamError, why: String) {
        supervisor.onFailure(SystemClock.elapsedRealtime(), error)
        detail = why
        player?.release()
        slot?.clear()
        refresh()
        onChanged()
    }

    /** Saniyede bir çağrılır. */
    fun tick(now: Long) {
        if (spec.request == null || released) return
        if (supervisor.state != StreamState.WAITING) {
            player?.stats()?.let {
                stats = it
                val seconds = (now - lastSampleAt) / 1000f
                if (seconds > 0.5f) {
                    val measured = (it.renderedFrames - lastFrames).coerceAtLeast(0) / seconds
                    fps = if (lastFrames == 0) measured else (fps + measured) / 2
                    lastFrames = it.renderedFrames
                    lastSampleAt = now
                }
            }
        }
        val before = supervisor.state
        val restart = supervisor.tick(now, stats.renderedFrames)
        if (supervisor.state == StreamState.WAITING && before != StreamState.WAITING) {
            player?.release()
            slot?.clear()
        }
        if (restart) {
            stats = StreamPlayer.Stats()
            play()
        }
        if (before != supervisor.state) refresh()
    }

    fun onNetworkAvailable() = supervisor.onNetworkAvailable(SystemClock.elapsedRealtime())

    val playing: Boolean get() = supervisor.state == StreamState.PLAYING

    fun status() = CameraStatus(
        state = supervisor.state,
        error = supervisor.error,
        detail = detail,
        width = stats.width,
        height = stats.height,
        codec = when (stats.mimeType) {
            "video/avc" -> "H.264"
            "video/hevc" -> "H.265"
            else -> ""
        },
        fps = if (playing) (fps * 10).roundToInt() / 10f else 0f,
        decoder = stats.decoder ?: "",
        software = stats.software,
        reconnects = supervisor.reconnects,
        dropped = stats.droppedFrames,
        stream = spec.stream,
    )

    private fun refresh() {
        val error = supervisor.error
        panel.visibility = if (playing) GONE else VISIBLE
        pill.visibility = if (playing && namesVisible) VISIBLE else GONE
        nameDot.background = dot(context.getColor(if (playing) R.color.ok else R.color.wait))
        if (playing) return
        message.setText(
            when (error) {
                null -> R.string.connecting
                StreamError.UNREACHABLE -> R.string.error_unreachable
                StreamError.AUTH -> R.string.error_auth
                StreamError.UNSUPPORTED -> R.string.error_unsupported
                StreamError.NOT_FOUND -> R.string.error_not_found
                StreamError.FROZEN -> R.string.error_frozen
                StreamError.BAD_ADDRESS -> R.string.error_address
            },
        )
        message.setTextColor(context.getColor(if (error == null) R.color.muted else R.color.error))
        hint.visibility = if (error == StreamError.UNSUPPORTED) VISIBLE else GONE
        hint.setText(R.string.error_unsupported_hint)
    }

    fun release() {
        released = true
        handler.removeCallbacksAndMessages(null)
        player?.release()
        player = null
        slot?.release()
    }
}
