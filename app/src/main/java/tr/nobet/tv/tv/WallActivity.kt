package tr.nobet.tv.tv

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.Network
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import tr.nobet.tv.BuildConfig
import tr.nobet.tv.R
import tr.nobet.tv.app.AdminService
import tr.nobet.tv.app.NobetApp
import tr.nobet.tv.core.AppConfig
import tr.nobet.tv.core.Camera
import tr.nobet.tv.core.StreamState
import tr.nobet.tv.core.CameraStatus
import tr.nobet.tv.core.CrashGuard
import tr.nobet.tv.core.Direction
import tr.nobet.tv.core.Layouts
import tr.nobet.tv.core.Rect
import tr.nobet.tv.core.RtspAddress
import tr.nobet.tv.core.StatusBoard
import tr.nobet.tv.core.StreamKind
import tr.nobet.tv.core.TvState
import tr.nobet.tv.core.ViewAction
import tr.nobet.tv.core.WallLayout
import tr.nobet.tv.core.WallState
import tr.nobet.tv.core.Zoom
import tr.nobet.tv.player.StreamPlayer
import java.util.Locale

/** Ana ekran: kamera duvarı. Yayınlar yalnızca bu ekran görünürken oynar. */
class WallActivity : Activity() {

    private val app get() = application as NobetApp
    private val handler = Handler(Looper.getMainLooper())
    private var scope: CoroutineScope? = null

    private lateinit var root: FrameLayout
    private lateinit var wall: FrameLayout
    private lateinit var info: InfoScreen
    private lateinit var menu: SettingsMenu

    private var config: AppConfig? = null
    private var state = WallState()
    private val tiles = LinkedHashMap<TileSpec, CameraTile>()
    private val passwords = HashMap<String, String>()
    private var language = "tr"
    private var safeMode = false
    private var address: String? = null

    private var interactedAt = 0L
    private var namesShownAt = 0L
    private var pageShownAt = 0L
    private var ticks = 0
    private var longPressed = false

    private val ticker = object : Runnable {
        override fun run() {
            tick()
            handler.postDelayed(this, 1_000)
        }
    }
    private val markStable = Runnable { app.guard.stable() }

    private val network = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            app.log.add("Ağ bağlantısı var")
            handler.post { tiles.values.forEach { it.onNetworkAvailable() } }
        }

        override fun onLost(network: Network) = app.log.add("Ağ bağlantısı koptu")
    }

    override fun attachBaseContext(base: Context) {
        language = (base.applicationContext as NobetApp).language()
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(language))
        super.attachBaseContext(base.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        AdminService.start(this)

        root = FrameLayout(this)
        wall = FrameLayout(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        info = InfoScreen(this).apply { visibility = View.GONE }
        menu = SettingsMenu(this)
        root.addView(wall)
        root.addView(info)
        root.addView(
            menu,
            FrameLayout.LayoutParams(dp(340), -2, Gravity.CENTER_VERTICAL or Gravity.END).apply { marginEnd = dp(24) },
        )
        root.setOnContextClickListener {
            openMenu()
            true
        }
        wall.addOnLayoutChangeListener { _, l, t, r, b, ol, ot, or, ob ->
            if (r - l != or - ol || b - t != ob - ot) handler.post(::render)
        }
        setContentView(root)
    }

    override fun onStart() {
        super.onStart()
        app.log.add("TV ekranı açıldı")
        safeMode = app.guard.safeMode
        if (!safeMode) markStarting()
        val main = MainScope()
        scope = main
        main.launch {
            app.store.config.collect {
                val first = config == null
                config = it
                if (it.settings.language != language) {
                    // Yansı güncellenmiş olmayabilir: yeniden kurmadan önce yaz.
                    getSharedPreferences("ui", MODE_PRIVATE).edit().putString("language", it.settings.language).commit()
                    recreate()
                    return@collect
                }
                if (first) namesShownAt = SystemClock.elapsedRealtime()
                render()
            }
        }
        main.launch(Dispatchers.Main) { app.board.view.collect(::apply) }
        main.launch(Dispatchers.Main) {
            app.board.zoom.collect {
                if (config != null) {
                    applyZoom()
                    publish()
                }
            }
        }
        runCatching { getSystemService(ConnectivityManager::class.java).registerDefaultNetworkCallback(network) }
        handler.post(ticker)
    }

    override fun onStop() {
        app.log.add("TV ekranı kapandı")
        loggedView = ""
        playingSince.clear()
        scope?.cancel()
        scope = null
        handler.removeCallbacks(ticker)
        handler.removeCallbacks(markStable)
        if (!safeMode) app.guard.stable()
        runCatching { getSystemService(ConnectivityManager::class.java).unregisterNetworkCallback(network) }
        // Arka planda çözücü ve bağlantı tutulmaz.
        tiles.values.forEach { release(it) }
        tiles.clear()
        dropCompositor()
        config = null
        menu.visibility = View.GONE
        app.board.retain(emptySet())
        app.board.tv.value = app.board.tv.value.copy(foreground = false)
        super.onStop()
    }

    private fun markStarting() {
        app.guard.starting()
        handler.removeCallbacks(markStable)
        handler.postDelayed(markStable, CrashGuard.STABLE_AFTER_MS)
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

    // ------------------------------------------------------------------ görünüm

    private fun render() {
        val current = config ?: return
        val enabled = current.cameras.filter { it.enabled }
        val layout = current.settings.layout
        val before = state
        state = state.update(layout, enabled.map { it.id })
        if (before.visible != state.visible || before.fullscreen != state.fullscreen) {
            pageShownAt = SystemClock.elapsedRealtime()
            namesShownAt = pageShownAt
        }

        val width = wall.width
        val height = wall.height
        val wanted = LinkedHashMap<TileSpec, Pair<Rect, Camera>>()
        if (width > 0 && !safeMode) {
            val byId = enabled.associateBy { it.id }
            val fullscreen = state.fullscreen
            val shown = if (fullscreen != null) listOf(fullscreen) else state.visible
            val rects = Layouts.tiles(if (fullscreen != null) WallLayout.SINGLE else layout, width, height)
            shown.forEachIndexed { index, id ->
                val camera = byId.getValue(id)
                val single = fullscreen != null || layout == WallLayout.SINGLE
                val gap = if (rects.size > 1) 1 else 0
                val r = rects[index]
                val composite = if (!single && layout == WallLayout.QUAD && current.settings.composite && !compositorFailed) {
                    // Genişlik ve yöntem tek anahtarda: biri değişince kutucuklar yeni yüzeye bağlanır.
                    val size = current.settings.compositeWidth
                    size * 10 + if (size == 2560) current.settings.compositeMethod else 0
                } else {
                    0
                }
                // Birleştirmede boşluk bırakılmaz: her kutucuk tam 1280x720 olur.
                val area = if (composite > 0) r else Rect(r.x + gap, r.y + gap, r.width - 2 * gap, r.height - 2 * gap)
                wanted[spec(camera, single).copy(composite = composite)] = area to camera
            }
        }

        // Önce artık gerekmeyen çözücüler bırakılır, sonra yenileri açılır.
        tiles.keys.filter { it !in wanted }.forEach { release(tiles.remove(it)!!) }
        prepareCompositor(wanted.keys.firstOrNull { it.composite > 0 }?.composite ?: 0, width, height)
        wanted.forEach { (spec, target) ->
            val (rect, camera) = target
            val tile = tiles[spec] ?: CameraTile(this, spec, ::publish, if (spec.composite > 0) compositor?.acquire() else null).also {
                tiles[spec] = it
                openedAt[spec.cameraId] = SystemClock.elapsedRealtime()
                playingSince.remove(spec.cameraId)
                if (!rotating()) app.log.add(
                    "Yayın açılıyor (${camera.name}): ${spec.stream} ${camera.transport}, gecikme ${camera.latency}, " +
                        (RtspAddress.parse(camera.urlFor(spec.stream))?.bare ?: "adres geçersiz"),
                )
                wall.addView(it)
                it.place(rect)
                it.cameraName = camera.name
                it.setOnClickListener { _ -> click(spec.cameraId) }
                it.setOnContextClickListener {
                    openMenu()
                    true
                }
                it.start()
            }
            tile.place(rect)
            tile.cameraName = camera.name
        }
        decorate()
        applyZoom()
        showPanels(current, enabled)
        publish()
    }

    /** Büyütme yalnızca tek kamera görünümünde geçerlidir; kamera değişince sıfırlanır. */
    private fun applyZoom() {
        val zoom = app.board.zoom.value
        val single = tiles.size == 1 && (state.fullscreen != null || state.layout == WallLayout.SINGLE)
        val matches = single && tiles.keys.first().cameraId == zoom.id
        if (zoom.id.isNotEmpty() && !matches && tiles.isNotEmpty()) app.board.zoom.value = Zoom()
        tiles.forEach { (_, tile) -> tile.setZoom(if (matches) zoom else Zoom()) }
    }

    private var compositor: GridCompositor? = null
    private var compositorKey = 0
    private var compositorFailed = false

    /** Izgara birleştirici yalnızca gerektiği sürece tutulur. */
    private fun prepareCompositor(key: Int, width: Int, height: Int) {
        if (key != compositorKey) dropCompositor()
        if (key == 0) return
        if (compositor == null) {
            val bufferWidth = key / 10
            val bufferHeight = bufferWidth * 9 / 16
            val method = GridCompositor.Method.entries[key % 10]
            val created = GridCompositor(this, bufferWidth, bufferHeight, method)
            if (!created.ready) {
                created.release()
                compositorFailed = true
                app.log.add("Izgara birleştirme açılamadı; ayrı yüzeyler kullanılacak")
                handler.post { if (scope != null) render() }
                return
            }
            compositor = created
            compositorKey = key
            // Arayüzün 1 pikseli panelde 2 pikseldir; taşan kenar ekranın dışında kalır.
            val over = method.extra / 2
            wall.addView(created.view, 0, FrameLayout.LayoutParams(width + over, height + over))
            app.log.add("Izgara birleştirme: ${bufferWidth}x$bufferHeight ${method.label}")
        }
        compositor?.setDesignSize(width, height)
        compositor?.maxFps = config?.settings?.compositeFps ?: 0
    }

    private fun dropCompositor() {
        val current = compositor ?: return
        compositor = null
        compositorKey = 0
        wall.removeView(current.view)
        current.release()
    }

    private fun release(tile: CameraTile) {
        tile.release()
        wall.removeView(tile)
    }

    private fun spec(camera: Camera, single: Boolean): TileSpec {
        val kind = if (single) camera.fullStream else camera.gridStream
        val url = camera.urlFor(kind)
        val actual = if (url == camera.subUrl && camera.subUrl.isNotBlank()) StreamKind.SUB else StreamKind.MAIN
        val password = passwords.getOrPut(camera.passwordEnc) { app.secrets.open(camera.passwordEnc) ?: "" }
        val request = RtspAddress.playbackUrl(url, camera.username, password)?.let {
            StreamPlayer.Request(
                url = it,
                secure = url.startsWith("rtsps:", ignoreCase = true),
                transport = camera.transport,
                latency = camera.latency,
                audio = camera.audio && state.fullscreen != null || camera.audio && single,
            )
        }
        return TileSpec(camera.id, request, actual)
    }

    private fun showPanels(current: AppConfig, enabled: List<Camera>) {
        address = lanAddress()?.let { "http://$it:${current.settings.port}" }
        val panel = when {
            safeMode -> R.string.safe_title to R.string.safe_text
            current.cameras.isEmpty() -> R.string.welcome to R.string.welcome_hint
            enabled.isEmpty() -> R.string.all_disabled to R.string.welcome_hint
            else -> null
        }
        info.visibility = if (panel != null) View.VISIBLE else View.GONE
        if (panel != null) info.show(getString(panel.first), getString(panel.second), address)
    }

    private fun decorate() {
        val current = config ?: return
        val now = SystemClock.elapsedRealtime()
        val names = current.settings.showNames && now - namesShownAt < NAMES_MS
        val focused = state.visible.getOrNull(state.focus)
        val showFocus = state.fullscreen == null && tiles.size > 1 && now - interactedAt < FOCUS_MS
        tiles.forEach { (spec, tile) ->
            tile.namesVisible = names
            tile.focusVisible = showFocus && spec.cameraId == focused
        }
    }

    private val failures = HashMap<String, Pair<String, Long>>()
    private val playingSince = HashMap<String, Long>()
    private val openedAt = HashMap<String, Long>()
    private var loggedView = ""

    /** Sayfalar kendiliğinden dönerken rutin satırlar günlüğü doldurmasın; hatalar yine yazılır. */
    private fun rotating() =
        config?.settings?.rotationEnabled == true && state.fullscreen == null && state.pageCount > 1

    /** Yayının her yeni hatası, açılışı ve düzelmesi günlüğe bir kez yazılır. */
    private fun logChange(id: String, name: String, status: CameraStatus) {
        val now = SystemClock.elapsedRealtime()
        val error = status.error
        if (status.state == StreamState.PLAYING) {
            // Çözünürlük belli olmadan satır yazılmaz.
            if (status.width == 0 || id in playingSince) return
            playingSince[id] = now
            val failure = failures.remove(id)
            if (failure == null && rotating()) return
            val waited = if (failure != null) {
                "${(now - failure.second) / 1000} sn kesintiden sonra düzeldi"
            } else {
                "${(now - (openedAt[id] ?: now)) / 1000} sn'de açıldı"
            }
            app.log.add(
                "Yayın oynuyor ($name): ${status.width}x${status.height} ${status.codec}, ${status.stream}, " +
                    "${status.decoder}${if (status.software) " (yazılım)" else ""}, $waited",
            )
        } else if (error != null) {
            val line = "$error ${status.detail}".trim()
            val previous = failures[id]
            if (previous?.first == line) return
            val played = playingSince.remove(id)?.let { ", ${(now - it) / 1000} sn oynadıktan sonra" } ?: ""
            failures[id] = line to (previous?.second ?: now)
            app.log.add(
                "Yayın hatası ($name): $line$played, yeniden bağlanma ${status.reconnects}, düşen kare ${status.dropped}",
            )
        }
    }

    /** Ekranda ne olduğu değişince bir satır. */
    private fun logView() {
        val names = tiles.values.joinToString(", ") { it.cameraName }
        val view = "${state.layout}${if (state.fullscreen != null) " tam ekran" else ""}: $names"
        if (view == loggedView || rotating()) return
        loggedView = view
        app.log.add("Görünüm $view")
    }

    private fun publish() {
        val board = app.board
        tiles.forEach { (spec, tile) ->
            val status = tile.status()
            logChange(spec.cameraId, tile.cameraName, status)
            board.put(spec.cameraId, status)
        }
        board.retain(tiles.keys.map { it.cameraId }.toSet())
        if (tiles.isNotEmpty()) logView()
        board.tv.value = TvState(
            foreground = scope != null,
            layout = state.layout,
            page = state.page,
            pageCount = state.pageCount,
            visible = state.visible,
            fullscreen = state.fullscreen,
            zoom = board.zoom.value,
        )
    }

    private fun tick() {
        ticks++
        val current = config ?: return
        val now = SystemClock.elapsedRealtime()
        val safe = app.guard.safeMode && safeMode
        if (safeMode && !safe) {
            safeMode = false
            markStarting()
            render()
        }
        tiles.values.forEach { it.tick(now) }
        val settings = current.settings
        if (settings.rotationEnabled && state.fullscreen == null && state.pageCount > 1 &&
            menu.visibility != View.VISIBLE &&
            now - maxOf(pageShownAt, interactedAt) >= settings.rotationSeconds * 1000L
        ) {
            state = state.nextPage()
            pageShownAt = now
            namesShownAt = now
            render()
        }
        if (ticks % 5 == 0 && info.visibility == View.VISIBLE) {
            showPanels(current, current.cameras.filter { it.enabled })
        }
        if (ticks % 60 == 0) info.shift(ticks / 60)
        decorate()
        publish()
    }

    /** Yönetim sayfasından gelen görünüm isteği. */
    private fun apply(request: StatusBoard.ViewRequest) {
        if (config == null) {
            handler.postDelayed({ if (scope != null) apply(request) }, 100)
            return
        }
        val wanted = app.board.take(request) ?: return
        app.log.add("Komut (web): ${wanted.action}")
        menu.visibility = View.GONE
        state = when (wanted.action) {
            ViewAction.WALL -> state.close()
            ViewAction.FULLSCREEN -> wanted.cameraId?.let(state::show) ?: state
            ViewAction.NEXT -> step(1)
            ViewAction.PREVIOUS -> step(-1)
            ViewAction.RELOAD -> {
                // Oynatıcılar bırakılır; render() hepsini yeniden açar.
                tiles.values.forEach { release(it) }
                tiles.clear()
                app.log.add("Akışlar yenilendi")
                state
            }
        }
        pageShownAt = SystemClock.elapsedRealtime()
        namesShownAt = pageShownAt
        render()
    }

    private fun step(by: Int): WallState =
        if (state.fullscreen != null) state.move(if (by > 0) Direction.RIGHT else Direction.LEFT) else state.nextPage(by)

    // ------------------------------------------------------------------ giriş aygıtları

    private fun interacted() {
        interactedAt = SystemClock.elapsedRealtime()
        namesShownAt = interactedAt
    }

    private fun change(next: WallState) {
        state = next
        render()
    }

    private fun click(cameraId: String) {
        interacted()
        if (menu.visibility == View.VISIBLE) {
            menu.visibility = View.GONE
            return
        }
        change(if (state.fullscreen != null) state.close() else state.showFullscreen(cameraId))
    }

    // TV kumandasının Geri tuşu; dokunmatik hareket değil.
    @SuppressLint("GestureBackNavigation")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        val down = event.action == KeyEvent.ACTION_DOWN
        if (menu.visibility == View.VISIBLE) {
            if (code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE || code == KeyEvent.KEYCODE_MENU) {
                if (!down) menu.visibility = View.GONE
                return true
            }
            return super.dispatchKeyEvent(event)
        }
        val direction = when (code) {
            KeyEvent.KEYCODE_DPAD_LEFT -> Direction.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> Direction.RIGHT
            KeyEvent.KEYCODE_DPAD_UP -> Direction.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> Direction.DOWN
            else -> null
        }
        if (direction != null) {
            if (down) {
                // İlk basış yalnızca seçimi gösterir.
                val visible = state.fullscreen != null || SystemClock.elapsedRealtime() - interactedAt < FOCUS_MS
                interacted()
                if (visible) change(state.move(direction)) else decorate()
            }
            return true
        }
        when (code) {
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                // Menü tuşu olmayan kumandalar için: uzun basış ayarları açar.
                if (down) {
                    if (event.repeatCount == 0) longPressed = false
                    else if (!longPressed) {
                        longPressed = true
                        openMenu()
                    }
                } else if (!longPressed) {
                    interacted()
                    change(if (state.fullscreen != null) state.close() else state.open())
                }
                return true
            }
            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS, KeyEvent.KEYCODE_M -> {
                if (!down) openMenu()
                return true
            }
            KeyEvent.KEYCODE_PAGE_DOWN, KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_PAGE_UP, KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                if (down) {
                    interacted()
                    val forward = code == KeyEvent.KEYCODE_PAGE_DOWN || code == KeyEvent.KEYCODE_CHANNEL_UP
                    change(step(if (forward) 1 else -1))
                }
                return true
            }
            KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> {
                if (!down) {
                    interacted()
                    if (state.fullscreen != null) {
                        change(state.close())
                    } else {
                        AdminService.userLeft()
                        moveTaskToBack(true)
                    }
                }
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_HOVER_MOVE) interactedAt = SystemClock.elapsedRealtime()
        return super.dispatchGenericMotionEvent(event)
    }

    // ------------------------------------------------------------------ ayar listesi

    private fun openMenu() {
        val current = config ?: return
        val s = current.settings
        fun onOff(value: Boolean) = getString(if (value) R.string.on else R.string.off)
        fun save(change: (AppConfig) -> AppConfig) {
            app.scope.launch { app.store.update(change) }
            // Liste yeni değerlerle yeniden çizilir.
            handler.postDelayed({ if (menu.visibility == View.VISIBLE) openMenu() }, 250)
        }
        val layoutName = getString(
            when (s.layout) {
                WallLayout.SINGLE -> R.string.layout_single
                WallLayout.DUAL -> R.string.layout_dual
                WallLayout.QUAD -> R.string.layout_quad
                WallLayout.ONE_PLUS_THREE -> R.string.layout_one_three
            },
        )
        val steps = listOf(0, 10, 15, 30, 60)
        val items = mutableListOf(
            SettingsMenu.Item(getString(R.string.menu_layout, layoutName)) {
                save { c ->
                    val next = WallLayout.entries[(c.settings.layout.ordinal + 1) % WallLayout.entries.size]
                    c.copy(settings = c.settings.copy(layout = next))
                }
            },
            SettingsMenu.Item(
                if (s.rotationEnabled) getString(R.string.menu_rotation, s.rotationSeconds)
                else getString(R.string.menu_rotation_off),
            ) {
                val now = if (s.rotationEnabled) s.rotationSeconds else 0
                val next = steps.firstOrNull { it > now } ?: 0
                save { c ->
                    c.copy(
                        settings = c.settings.copy(
                            rotationEnabled = next > 0,
                            rotationSeconds = if (next > 0) next else c.settings.rotationSeconds,
                        ),
                    )
                }
            },
            SettingsMenu.Item(getString(R.string.menu_names, onOff(s.showNames))) {
                save { it.copy(settings = it.settings.copy(showNames = !it.settings.showNames)) }
            },
            SettingsMenu.Item(getString(R.string.menu_autostart, onOff(s.autostart))) {
                save { it.copy(settings = it.settings.copy(autostart = !it.settings.autostart)) }
            },
        )
        if (!app.overlayAllowed()) {
            items += SettingsMenu.Item(getString(R.string.menu_overlay), ::requestOverlay)
        }
        items += SettingsMenu.Item(getString(R.string.menu_close)) {
            menu.visibility = View.GONE
        }
        menu.show(items, getString(R.string.menu_about, BuildConfig.VERSION_NAME, address ?: ""))
    }

    private fun requestOverlay() {
        runCatching {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }.onFailure {
            menu.show(listOf(SettingsMenu.Item(getString(R.string.menu_close)) { menu.visibility = View.GONE }), getString(R.string.overlay_manual))
        }
    }

    private companion object {
        const val NAMES_MS = 6_000L
        const val FOCUS_MS = 6_000L
    }
}
