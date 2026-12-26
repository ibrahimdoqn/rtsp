package tr.nobet.tv.measure

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Base64
import android.util.Log
import android.view.Gravity
import android.view.SurfaceView
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import org.json.JSONObject
import tr.nobet.tv.R
import tr.nobet.tv.core.Layouts
import tr.nobet.tv.core.Rect
import tr.nobet.tv.core.StreamError
import tr.nobet.tv.core.Transport
import tr.nobet.tv.core.WallLayout
import tr.nobet.tv.player.StreamPlayer
import tr.nobet.tv.player.Media3StreamPlayer
import kotlin.math.roundToInt

/**
 * 1. aşama risk denemesi ekranı. Adresler intent ile gelir, sonuçlar "NobetOlcum"
 * etiketiyle tek satırlık JSON olarak günlüğe yazılır.
 */
class MeasureActivity : Activity() {

    private class Tile(val surface: SurfaceView, val label: TextView) {
        var player: StreamPlayer? = null
        var startedAt = 0L
        var firstFrameMs = -1L
        var lastFrames = 0
        var lastAt = 0L
        var error: String? = null
    }

    private val handler = Handler(Looper.getMainLooper())
    private val tiles = mutableListOf<Tile>()
    private var scenario = ""
    private var urls = emptyList<String>()
    private var layout = WallLayout.SINGLE
    private var forceTcp = true

    private val report = object : Runnable {
        override fun run() {
            tiles.forEachIndexed(::sample)
            handler.postDelayed(this, REPORT_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        read(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        stopPlayback()
        read(intent)
        startPlayback()
    }

    override fun onStart() {
        super.onStart()
        startPlayback()
    }

    override fun onStop() {
        stopPlayback()
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }

    private fun read(intent: Intent) {
        scenario = intent.getStringExtra("scenario") ?: ""
        // Adresler base64 gelir: adb kabuğunda özel karakterler bozulmasın.
        urls = runCatching {
            String(Base64.decode(intent.getStringExtra("urls") ?: "", Base64.DEFAULT))
                .lines().map { it.trim() }.filter { it.isNotEmpty() }
        }.getOrDefault(emptyList())
        layout = WallLayout.entries.firstOrNull { it.name == intent.getStringExtra("layout") }
            ?: WallLayout.SINGLE
        forceTcp = intent.getStringExtra("transport") != "udp"
    }

    private fun startPlayback() {
        if (tiles.isNotEmpty()) return
        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        setContentView(root)
        if (urls.isEmpty()) {
            root.addView(TextView(this).apply {
                setText(R.string.measure_idle)
                setTextColor(Color.WHITE)
                textSize = 20f
                gravity = Gravity.CENTER
            })
            return
        }
        root.post {
            if (tiles.isNotEmpty() || isFinishing) return@post
            logHeader(root)
            Layouts.tiles(layout, root.width, root.height).take(urls.size).forEachIndexed { index, area ->
                tiles.add(createTile(root, area, index))
            }
            handler.removeCallbacks(report)
            handler.postDelayed(report, REPORT_MS)
        }
    }

    private fun createTile(root: FrameLayout, area: Rect, index: Int): Tile {
        val surface = SurfaceView(this)
        val label = TextView(this).apply {
            setTextColor(Color.WHITE)
            setShadowLayer(4f, 0f, 0f, Color.BLACK)
            textSize = 14f
            setPadding(12, 8, 12, 8)
        }
        root.addView(surface, params(area))
        root.addView(label, FrameLayout.LayoutParams(area.width, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
            leftMargin = area.x
            topMargin = area.y
        })
        val tile = Tile(surface, label)
        val player = Media3StreamPlayer(this, object : StreamPlayer.Listener {
            override fun onVideoSize(width: Int, height: Int) {
                surface.layoutParams = params(Layouts.fit(area, width, height))
            }

            override fun onFirstFrame() {
                if (tile.firstFrameMs >= 0) return
                tile.firstFrameMs = SystemClock.elapsedRealtime() - tile.startedAt
                log(JSONObject().put("kind", "firstFrame").put("tile", index).put("ms", tile.firstFrameMs))
            }

            override fun onError(error: StreamError, detail: String) {
                val code = error.name
                tile.error = code
                label.text = getString(R.string.app_name) + " ${index + 1}: $code"
                log(JSONObject().put("kind", "error").put("tile", index).put("code", code).put("detail", detail))
            }

        })
        tile.player = player
        tile.startedAt = SystemClock.elapsedRealtime()
        tile.lastAt = tile.startedAt
        val transport = if (forceTcp) Transport.TCP else Transport.AUTO
        runCatching { player.play(StreamPlayer.Output.View(surface), StreamPlayer.Request(urls[index], transport = transport)) }.onFailure {
            log(JSONObject().put("kind", "error").put("tile", index).put("code", it.javaClass.simpleName))
        }
        return tile
    }

    private fun sample(index: Int, tile: Tile) {
        val stats = tile.player?.stats() ?: return
        val now = SystemClock.elapsedRealtime()
        val seconds = (now - tile.lastAt) / 1000.0
        val fps = if (seconds > 0) (stats.renderedFrames - tile.lastFrames) / seconds else 0.0
        tile.lastAt = now
        tile.lastFrames = stats.renderedFrames
        val shownFps = (fps * 10).roundToInt() / 10.0
        log(
            JSONObject().put("kind", "stats").put("tile", index)
                .put("decoder", stats.decoder ?: JSONObject.NULL)
                .put("mime", stats.mimeType ?: JSONObject.NULL)
                .put("width", stats.width).put("height", stats.height)
                .put("fps", shownFps).put("software", stats.software)
                .put("rendered", stats.renderedFrames).put("dropped", stats.droppedFrames),
        )
        if (tile.error == null) {
            val codec = when (stats.mimeType) {
                "video/avc" -> "H.264"
                "video/hevc" -> "H.265"
                else -> "?"
            }
            tile.label.text = "${index + 1}: ${stats.width}x${stats.height} $codec, $shownFps fps, -${stats.droppedFrames}"
        }
    }

    private fun logHeader(root: View) {
        val runtime = Runtime.getRuntime()
        log(
            JSONObject().put("kind", "start").put("scenario", scenario).put("layout", layout.name)
                .put("streams", urls.size).put("tcp", forceTcp)
                .put("model", "${Build.MANUFACTURER} ${Build.MODEL}").put("sdk", Build.VERSION.SDK_INT)
                .put("abi", Build.SUPPORTED_ABIS.joinToString())
                .put("uiSize", "${root.width}x${root.height}")
                .put("maxHeapMb", runtime.maxMemory() / (1024 * 1024)),
        )
        DecoderReport.entries().forEach(::log)
    }

    private fun stopPlayback() {
        handler.removeCallbacks(report)
        tiles.forEachIndexed(::sample)
        tiles.forEach { it.player?.release() }
        tiles.clear()
    }

    private fun params(area: Rect) = FrameLayout.LayoutParams(area.width, area.height).apply {
        leftMargin = area.x
        topMargin = area.y
    }

    private fun log(entry: JSONObject) {
        Log.i(TAG, entry.toString())
    }

    private companion object {
        const val TAG = "NobetOlcum"
        const val REPORT_MS = 5_000L
    }
}
