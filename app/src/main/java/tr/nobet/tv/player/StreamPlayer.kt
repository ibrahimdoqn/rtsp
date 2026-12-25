package tr.nobet.tv.player

import android.view.Surface
import android.view.SurfaceView
import tr.nobet.tv.core.LatencyProfile
import tr.nobet.tv.core.StreamError
import tr.nobet.tv.core.Transport

/** Tek bir yayını tek bir yüzeye oynatır. Başka bir motor (ör. libVLC) bu arayüzle eklenebilir. */
interface StreamPlayer {
    interface Listener {
        fun onVideoSize(width: Int, height: Int) {}
        fun onFirstFrame() {}
        fun onError(error: StreamError, detail: String) {}
    }

    data class Request(
        /** Kimlik bilgisi yüzde kodlanmış olarak içinde. */
        val url: String,
        val secure: Boolean = false,
        val transport: Transport = Transport.TCP,
        val latency: LatencyProfile = LatencyProfile.BALANCED,
        val audio: Boolean = false,
    ) {
        /** Adres şifre içerdiğinden günlüğe yazılamaz. */
        override fun toString() = "Request(transport=$transport, latency=$latency, audio=$audio)"
    }

    data class Stats(
        val decoder: String? = null,
        val software: Boolean = false,
        val mimeType: String? = null,
        val width: Int = 0,
        val height: Int = 0,
        val declaredFps: Float = -1f,
        val renderedFrames: Int = 0,
        val droppedFrames: Int = 0,
        /** Oynatıcıda henüz gösterilmemiş görüntünün süresi. */
        val bufferedMs: Long = 0,
    )

    /** Görüntünün gideceği yer: kendi video katmanı ya da birleştiricinin yüzeyi. */
    sealed interface Output {
        class View(val view: SurfaceView) : Output
        class Buffer(val surface: Surface) : Output
    }

    fun play(output: Output, request: Request)
    fun stats(): Stats
    fun release()
}
