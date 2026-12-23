package tr.nobet.tv.player

import android.view.SurfaceView

/** Tek bir yayını tek bir yüzeye oynatır. Başka bir motor (ör. libVLC) bu arayüzle eklenebilir. */
interface StreamPlayer {
    interface Listener {
        fun onVideoSize(width: Int, height: Int) {}
        fun onFirstFrame() {}
        fun onError(code: String, detail: String) {}
        fun onEnded() {}
    }

    data class Stats(
        val decoder: String?,
        val mimeType: String?,
        val width: Int,
        val height: Int,
        val declaredFps: Float,
        val renderedFrames: Int,
        val droppedFrames: Int,
    )

    fun play(surface: SurfaceView, url: String, forceTcp: Boolean)
    fun stats(): Stats
    fun release()
}
