package tr.nobet.tv.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DecoderReuseEvaluation
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.video.MediaCodecVideoRenderer
import androidx.media3.exoplayer.video.VideoRendererEventListener
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import tr.nobet.tv.core.CatchUp
import tr.nobet.tv.core.LatencyProfile
import tr.nobet.tv.core.Mask
import tr.nobet.tv.core.StreamError
import tr.nobet.tv.core.Transport
import javax.net.ssl.SSLSocketFactory

@OptIn(UnstableApi::class)
class Media3StreamPlayer(
    private val context: Context,
    private val listener: StreamPlayer.Listener,
    /** Kareler zaman damgası beklenmeden, çözülür çözülmez gösterilir. */
    private val immediate: Boolean = false,
) : StreamPlayer {

    private var player: ExoPlayer? = null
    private var decoder: String? = null
    private var format: Format? = null
    private val softwareDecoders = mutableSetOf<String>()
    private val handler = Handler(Looper.getMainLooper())
    private var latency = LatencyProfile.BALANCED

    /** Takılma ya da açılış birikmesi kalıcı gecikmeye dönmesin. */
    private val catchUp = object : Runnable {
        override fun run() {
            val current = player ?: return
            if (current.playbackState == Player.STATE_READY) {
                val speed = CatchUp.speed(current.totalBufferedDuration, latency)
                if (current.playbackParameters.speed != speed) current.setPlaybackSpeed(speed)
            }
            handler.postDelayed(this, 500)
        }
    }

    /** Donanım çözücüler önce; yazılım yalnızca Full HD'ye kadar (aşağıda denetlenir). */
    private val hardwareFirst = MediaCodecSelector { mimeType, secure, tunneling ->
        MediaCodecSelector.DEFAULT.getDecoderInfos(mimeType, secure, tunneling)
            .onEach { if (!it.hardwareAccelerated) softwareDecoders.add(it.name) }
            .sortedByDescending { it.hardwareAccelerated }
    }

    override fun play(output: StreamPlayer.Output, request: StreamPlayer.Request) {
        release()
        val trackSelector = DefaultTrackSelector(context)
        trackSelector.parameters = trackSelector.buildUponParameters()
            // Arayüz 720p olsa da yayın kalitesi görünüm boyutuna göre düşürülmez.
            .clearViewportSizeConstraints()
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, !request.audio)
            .build()
        val (min, max, start, rebuffer) = when (request.latency) {
            LatencyProfile.LOW -> intArrayOf(500, 1_000, 100, 250)
            LatencyProfile.BALANCED -> intArrayOf(1_000, 3_000, 500, 1_000)
            LatencyProfile.STABLE -> intArrayOf(3_000, 8_000, 1_500, 3_000)
        }
        val exo = ExoPlayer.Builder(context, renderers().setMediaCodecSelector(hardwareFirst))
            .setTrackSelector(trackSelector)
            // Yavaş kutularda çözücünün bırakılması varsayılan 500 ms'yi aşabilir.
            .setReleaseTimeoutMs(2_000)
            .setLoadControl(
                DefaultLoadControl.Builder().setBufferDurationsMs(
                    min, max,
                    // Hemen gösterimde duraklayıp yedek biriktirmenin anlamı yoktur.
                    if (immediate) 100 else start,
                    if (immediate) 100 else rebuffer,
                ).build(),
            )
            .build()
        if (request.audio) {
            val attributes = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build()
            exo.setAudioAttributes(attributes, true)
        }
        exo.addListener(object : Player.Listener {
            // Bırakılmış oynatıcının geç gelen bildirimleri yeni denemeyi etkilemesin.
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (player === exo) listener.onVideoSize(videoSize.width, videoSize.height)
            }

            override fun onRenderedFirstFrame() {
                if (player === exo) listener.onFirstFrame()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (player === exo && playbackState == Player.STATE_ENDED) {
                    listener.onError(StreamError.UNREACHABLE, "Yayın bitti")
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (player === exo) report(error)
            }
        })
        exo.addAnalyticsListener(object : AnalyticsListener {
            override fun onVideoDecoderInitialized(
                eventTime: AnalyticsListener.EventTime,
                decoderName: String,
                initializedTimestampMs: Long,
                initializationDurationMs: Long,
            ) {
                decoder = decoderName
                rejectLargeSoftwareDecode()
            }

            override fun onVideoInputFormatChanged(
                eventTime: AnalyticsListener.EventTime,
                newFormat: Format,
                decoderReuseEvaluation: DecoderReuseEvaluation?,
            ) {
                format = newFormat
                rejectLargeSoftwareDecode()
            }
        })

        val source = RtspMediaSource.Factory()
            .setForceUseRtpTcp(request.transport == Transport.TCP || request.secure)
            .setTimeoutMs(8_000)
            .apply { if (request.secure) setSocketFactory(SSLSocketFactory.getDefault()) }
            .createMediaSource(MediaItem.fromUri(Uri.parse(request.url)))
        player = exo
        when (output) {
            is StreamPlayer.Output.View -> exo.setVideoSurfaceView(output.view)
            is StreamPlayer.Output.Buffer -> exo.setVideoSurface(output.surface)
        }
        exo.setMediaSource(source)
        exo.playWhenReady = true
        exo.prepare()
        latency = request.latency
        handler.postDelayed(catchUp, 500)
    }

    private fun renderers(): DefaultRenderersFactory {
        if (!immediate) return DefaultRenderersFactory(context)
        return object : DefaultRenderersFactory(context) {
            override fun buildVideoRenderers(
                context: Context,
                extensionRendererMode: Int,
                mediaCodecSelector: MediaCodecSelector,
                enableDecoderFallback: Boolean,
                eventHandler: Handler,
                eventListener: VideoRendererEventListener,
                allowedVideoJoiningTimeMs: Long,
                out: ArrayList<Renderer>,
            ) {
                out.add(
                    ImmediateVideoRenderer(
                        MediaCodecVideoRenderer.Builder(context)
                            .setMediaCodecSelector(mediaCodecSelector)
                            .setEnableDecoderFallback(enableDecoderFallback)
                            .setEventHandler(eventHandler)
                            .setEventListener(eventListener)
                            .setAllowedJoiningTimeMs(allowedVideoJoiningTimeMs)
                            .setMaxDroppedFramesToNotify(50),
                    ),
                )
            }
        }
    }

    /** İlk kareden sonra her kareyi "şimdi göster" der; birikme olmaz. */
    private class ImmediateVideoRenderer(builder: Builder) : MediaCodecVideoRenderer(builder) {
        override fun shouldForceRenderOutputBuffer(earlyUs: Long, elapsedSinceLastRenderUs: Long) = true
    }

    /** 1080p üstünde sessizce yazılımla çözülmez. */
    private fun rejectLargeSoftwareDecode() {
        val current = format ?: return
        if (decoder in softwareDecoders && current.width.toLong() * current.height > 1920L * 1088) {
            player?.stop()
            listener.onError(StreamError.UNSUPPORTED, "Donanım çözücü yok: ${current.width}x${current.height}")
        }
    }

    private fun report(error: PlaybackException) {
        val chain = generateSequence<Throwable>(error.cause) { it.cause }.toList()
        val detail = error.errorCodeName + " " +
            chain.joinToString(" <- ") { "${it.javaClass.simpleName}: ${it.message}" }
        val kind = when {
            Regex("""\b(401|403)\b""").containsMatchIn(detail) -> StreamError.AUTH
            Regex("""\b404\b""").containsMatchIn(detail) -> StreamError.NOT_FOUND
            // Hiçbir iz seçilemediğinde Media3 RtspClient NullPointerException verir.
            error.errorCodeName.startsWith("ERROR_CODE_DECOD") ||
                chain.any { it is NullPointerException } -> StreamError.UNSUPPORTED
            else -> StreamError.UNREACHABLE
        }
        listener.onError(kind, Mask.text(detail))
    }

    override fun stats(): StreamPlayer.Stats {
        val counters = player?.videoDecoderCounters?.also { it.ensureUpdated() }
        val current = format
        return StreamPlayer.Stats(
            decoder = decoder,
            software = decoder in softwareDecoders,
            mimeType = current?.sampleMimeType,
            width = player?.videoSize?.width?.takeIf { it > 0 } ?: current?.width?.coerceAtLeast(0) ?: 0,
            height = player?.videoSize?.height?.takeIf { it > 0 } ?: current?.height?.coerceAtLeast(0) ?: 0,
            declaredFps = current?.frameRate ?: -1f,
            renderedFrames = counters?.renderedOutputBufferCount ?: 0,
            droppedFrames = counters?.droppedBufferCount ?: 0,
        )
    }

    override fun release() {
        // Önce sahipliği bırak: release() sırasında gelen bildirimler yok sayılır.
        handler.removeCallbacks(catchUp)
        val old = player
        player = null
        old?.release()
        decoder = null
        format = null
    }
}
