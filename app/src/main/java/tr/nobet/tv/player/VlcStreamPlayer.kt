package tr.nobet.tv.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.SurfaceView
import android.view.View
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.interfaces.IVLCVout
import tr.nobet.tv.core.LatencyProfile
import tr.nobet.tv.core.RtspAddress
import tr.nobet.tv.core.StreamError
import tr.nobet.tv.core.Transport
import java.util.concurrent.Executors

/**
 * libVLC ile oynatır; geciken kareler atılır, yalnızca donanım çözücü kullanılır.
 * [lowest] ise hiç yedek tutulmaz ve yayın saatine uyum beklenmez.
 */
class VlcStreamPlayer(
    private val context: Context,
    private val listener: StreamPlayer.Listener,
    private val lowest: Boolean = false,
) : StreamPlayer {

    private var player: MediaPlayer? = null
    private var view: SurfaceView? = null
    private var stats = StreamPlayer.Stats()
    private var firstFrame = false
    private var videoWidth = 0
    private var videoHeight = 0
    private val handler = Handler(Looper.getMainLooper())

    private val resize = View.OnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
        if (v.width > 0 && v.height > 0) player?.vlcVout?.setWindowSize(v.width, v.height)
    }

    /** Sayaçlar ve görüntü boyutu olaylarla güvenilir gelmediğinden düzenli okunur. */
    private val poll = object : Runnable {
        override fun run() {
            val current = player ?: return
            read(current)
            handler.postDelayed(this, POLL_MS)
        }
    }

    override fun play(output: StreamPlayer.Output, request: StreamPlayer.Request) {
        release()
        // libVLC'nin RTSP istemcisi şifreli bağlantıyı (rtsps) desteklemez.
        if (request.secure) {
            listener.onError(StreamError.UNSUPPORTED, "rtsps desteklenmiyor")
            return
        }
        val address = RtspAddress.parse(request.url)
        if (address == null) {
            listener.onError(StreamError.BAD_ADDRESS, "")
            return
        }
        val vlc = library(context)
        val current = MediaPlayer(vlc)
        // Şifre adrese değil seçeneğe yazılır; böylece kitaplığın günlüğünde adresle görünmez.
        val media = Media(vlc, Uri.parse(address.bare))
        val caching = when (request.latency) {
            LatencyProfile.LOW -> 100
            LatencyProfile.BALANCED -> 200
            LatencyProfile.STABLE -> 1_000
        }
        media.setHWDecoderEnabled(true, true)
        media.addOption(":network-caching=${if (lowest) 0 else caching}")
        if (lowest) {
            media.addOption(":clock-jitter=0")
            media.addOption(":clock-synchro=0")
        }
        if (request.transport == Transport.TCP) media.addOption(":rtsp-tcp")
        if (!request.audio) media.addOption(":no-audio")
        if (address.username.isNotEmpty()) {
            media.addOption(":rtsp-user=${address.username}")
            media.addOption(":rtsp-pwd=${address.password}")
        }

        player = current
        current.setEventListener { event ->
            if (player !== current) return@setEventListener
            when (event.type) {
                MediaPlayer.Event.EncounteredError -> listener.onError(StreamError.UNREACHABLE, "libVLC hata bildirdi")
                MediaPlayer.Event.EndReached -> listener.onError(StreamError.UNREACHABLE, "Yayın bitti")
            }
        }
        val vout = current.vlcVout
        val layout = IVLCVout.OnNewVideoLayoutListener { _, _, _, visibleWidth, visibleHeight, _, _ ->
            if (player === current) handler.post { size(visibleWidth, visibleHeight) }
        }
        when (output) {
            is StreamPlayer.Output.View -> {
                val surface = output.view
                view = surface
                vout.setVideoView(surface)
                surface.addOnLayoutChangeListener(resize)
                vout.setWindowSize(surface.width.coerceAtLeast(1), surface.height.coerceAtLeast(1))
            }
            is StreamPlayer.Output.Buffer -> {
                vout.setVideoSurface(output.surface, null)
                vout.setWindowSize(DEFAULT_WIDTH, DEFAULT_HEIGHT)
            }
        }
        vout.attachViews(layout)
        current.media = media
        media.release()
        current.play()
        handler.postDelayed(poll, POLL_MS)
    }

    private fun size(width: Int, height: Int) {
        if (width <= 0 || height <= 0 || (width == videoWidth && height == videoHeight)) return
        videoWidth = width
        videoHeight = height
        // Birleştiriciye çizerken pencere görüntüyle aynı boyda olmalı.
        if (view == null) player?.vlcVout?.setWindowSize(width, height)
        listener.onVideoSize(width, height)
    }

    private fun read(current: MediaPlayer) {
        val track = current.currentVideoTrack
        if (track != null) size(track.width, track.height)
        val media = current.media ?: return
        val counters = media.stats
        media.release()
        val shown = counters?.let { if (it.displayedPictures > 0) it.displayedPictures else it.decodedVideo } ?: 0
        val codec = track?.codec.orEmpty().uppercase()
        stats = StreamPlayer.Stats(
            decoder = "libVLC (donanım)",
            mimeType = when {
                "H264" in codec || "H.264" in codec || "AVC" in codec -> "video/avc"
                "HEVC" in codec || "H265" in codec || "H.265" in codec -> "video/hevc"
                else -> null
            },
            width = videoWidth,
            height = videoHeight,
            declaredFps = track?.takeIf { it.frameRateDen > 0 }?.let { it.frameRateNum.toFloat() / it.frameRateDen } ?: -1f,
            renderedFrames = shown,
            droppedFrames = counters?.lostPictures ?: 0,
        )
        if (!firstFrame && shown > 0) {
            firstFrame = true
            listener.onFirstFrame()
        }
    }

    override fun stats(): StreamPlayer.Stats = stats

    override fun release() {
        handler.removeCallbacks(poll)
        view?.removeOnLayoutChangeListener(resize)
        view = null
        // Önce sahipliği bırak: bırakılırken gelen bildirimler yok sayılır.
        val old = player
        player = null
        stats = StreamPlayer.Stats()
        firstFrame = false
        videoWidth = 0
        videoHeight = 0
        if (old == null) return
        old.setEventListener(null)
        // Yüzey yok edilmeden çıktı ayrılır; durdurma ağ beklerken arayüzü kilitleyebilir.
        old.vlcVout.detachViews()
        closer.execute {
            runCatching {
                old.stop()
                old.release()
            }
        }
    }

    private companion object {
        const val POLL_MS = 500L
        const val DEFAULT_WIDTH = 1280
        const val DEFAULT_HEIGHT = 720

        private val closer = Executors.newSingleThreadExecutor()
        private var shared: LibVLC? = null

        /** Bütün kutucuklar tek kitaplık örneğini paylaşır. */
        fun library(context: Context): LibVLC = shared
            ?: LibVLC(context.applicationContext, arrayListOf("--quiet", "--drop-late-frames", "--skip-frames"))
                .also { shared = it }
    }
}
