package tr.nobet.tv.player

import android.content.Context
import android.net.Uri
import android.view.SurfaceView
import androidx.annotation.OptIn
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
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import tr.nobet.tv.core.Mask

@OptIn(UnstableApi::class)
class Media3StreamPlayer(
    private val context: Context,
    private val listener: StreamPlayer.Listener,
) : StreamPlayer {

    private var player: ExoPlayer? = null
    private var decoder: String? = null
    private var format: Format? = null

    /** Yalnızca donanım çözücüler: yazılım çözmeye sessizce düşülmez. */
    private val hardwareOnly = MediaCodecSelector { mimeType, secure, tunneling ->
        MediaCodecSelector.DEFAULT.getDecoderInfos(mimeType, secure, tunneling)
            .filter { it.hardwareAccelerated }
    }

    override fun play(surface: SurfaceView, url: String, forceTcp: Boolean) {
        release()
        val trackSelector = DefaultTrackSelector(context)
        trackSelector.parameters = trackSelector.buildUponParameters()
            // Arayüz 720p olsa da yayın kalitesi görünüm boyutuna göre düşürülmez.
            .clearViewportSizeConstraints()
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
            .build()
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(1_000, 3_000, 500, 1_000)
            .build()
        val renderers = DefaultRenderersFactory(context).setMediaCodecSelector(hardwareOnly)

        val exo = ExoPlayer.Builder(context, renderers)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .build()
        exo.addListener(object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                listener.onVideoSize(videoSize.width, videoSize.height)
            }

            override fun onRenderedFirstFrame() = listener.onFirstFrame()

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) listener.onEnded()
            }

            override fun onPlayerError(error: PlaybackException) {
                val causes = generateSequence(error.cause) { it.cause }
                    .joinToString(" <- ") { "${it.javaClass.simpleName}: ${it.message}" }
                listener.onError(error.errorCodeName, Mask.text(causes))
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
            }

            override fun onVideoInputFormatChanged(
                eventTime: AnalyticsListener.EventTime,
                newFormat: Format,
                decoderReuseEvaluation: DecoderReuseEvaluation?,
            ) {
                format = newFormat
            }
        })

        val source = RtspMediaSource.Factory()
            .setForceUseRtpTcp(forceTcp)
            .setTimeoutMs(8_000)
            .createMediaSource(MediaItem.fromUri(Uri.parse(url)))
        exo.setVideoSurfaceView(surface)
        exo.setMediaSource(source)
        exo.playWhenReady = true
        exo.prepare()
        player = exo
    }

    override fun stats(): StreamPlayer.Stats {
        val counters = player?.videoDecoderCounters?.also { it.ensureUpdated() }
        val current = format
        return StreamPlayer.Stats(
            decoder = decoder,
            mimeType = current?.sampleMimeType,
            width = player?.videoSize?.width ?: 0,
            height = player?.videoSize?.height ?: 0,
            declaredFps = current?.frameRate ?: Format.NO_VALUE.toFloat(),
            renderedFrames = counters?.renderedOutputBufferCount ?: 0,
            droppedFrames = counters?.droppedBufferCount ?: 0,
        )
    }

    override fun release() {
        player?.release()
        player = null
        decoder = null
        format = null
    }
}
