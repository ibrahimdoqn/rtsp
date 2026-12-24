package tr.nobet.tv.tv

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLSurface
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.LinearLayout
import tr.nobet.tv.core.Layouts
import tr.nobet.tv.core.Rect
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Izgaradaki bütün yayınları GPU ile tek bir [bufferWidth]x[bufferHeight] yüzeyde birleştirir.
 * Kutunun donanımı aynı anda tek video katmanı gösterebildiği için böylece her kutucuk,
 * 1280x720 arayüze indirilmeden tam çözünürlükte çizilir.
 */
class GridCompositor(
    context: Context,
    private val bufferWidth: Int,
    private val bufferHeight: Int,
    private val method: Method = Method.NORMAL,
) {

    /**
     * Allwinner ekran donanımı birebir basılan 2560x1440 RGBA yüzeyi bozuk gösteriyor; diğerleri
     * bunu aşmak için denenen biçimlerdir. [parts] yan yana kaç yüzey kullanıldığıdır.
     */
    enum class Method(val format: Int, val red: Int, val green: Int, val alpha: Int, val parts: Int, val label: String, val extra: Int = 0) {
        NORMAL(PixelFormat.RGBA_8888, 8, 8, 8, 1, "tek yüzey"),
        OPAQUE(PixelFormat.RGBX_8888, 8, 8, 0, 1, "saydamlıksız yüzey"),
        LOW_COLOR(PixelFormat.RGB_565, 5, 6, 0, 1, "16 bit yüzey"),
        HALVES(PixelFormat.RGBA_8888, 8, 8, 8, 2, "iki yarım yüzey"),
        /** Yüzey ekrandan 2 piksel büyüktür; ekran dışında kalan kenar siyahtır ve kırpılır. */
        OVERSCAN(PixelFormat.RGBA_8888, 8, 8, 8, 1, "taşırmalı yüzey", 2),
    }

    /** Bir kamerayı alan yuva: çözücü [surface] üzerine yazar. */
    inner class Slot internal constructor() {
        internal var textureId = 0
        internal lateinit var texture: SurfaceTexture
        lateinit var surface: Surface
            internal set
        internal var area = Rect(0, 0, 1, 1)
        internal var videoWidth = 0
        internal var videoHeight = 0
        internal var pending = false
        internal var hasFrame = false
        internal val matrix = FloatArray(16)

        /** [rect], [designWidth]x[designHeight] boyutundaki duvar koordinatındadır. */
        fun place(rect: Rect) = post { area = rect; redraw() }

        fun videoSize(width: Int, height: Int) = post { videoWidth = width; videoHeight = height; redraw() }

        /** Yayın koptuğunda son kare ekranda kalmasın. */
        fun clear() = post { hasFrame = false; redraw() }

        fun release() = post {
            if (!slots.remove(this)) return@post
            surface.release()
            texture.release()
            GLES20.glDeleteTextures(1, intArrayOf(textureId), 0)
            redraw()
        }
    }

    private val thread = HandlerThread("izgara-gl").apply { start() }
    private val handler = Handler(thread.looper)
    private val slots = ArrayList<Slot>()
    private var display = EGL14.EGL_NO_DISPLAY
    private var eglContext = EGL14.EGL_NO_CONTEXT
    private var config: EGLConfig? = null
    private var idle: EGLSurface = EGL14.EGL_NO_SURFACE
    private val windows = Array<EGLSurface>(method.parts) { EGL14.EGL_NO_SURFACE }
    private var program = 0
    private var scheduled = false
    private var drawnAt = 0L

    /** Saniyede en çok çizim; 0 sınırsız. */
    @Volatile var maxFps = 0
    private var designWidth = 1280
    private var designHeight = 720

    private val vertices = ByteBuffer.allocateDirect(16 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
        // x, y, u, v
        put(floatArrayOf(-1f, -1f, 0f, 0f, 1f, -1f, 1f, 0f, -1f, 1f, 0f, 1f, 1f, 1f, 1f, 1f))
        position(0)
    }

    val view = LinearLayout(context).apply {
        repeat(method.parts) { index ->
            addView(surfaceView(context, index), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        }
    }

    private fun surfaceView(context: Context, index: Int) = SurfaceView(context).apply {
        holder.setFixedSize(bufferWidth / method.parts + method.extra, bufferHeight + method.extra)
        holder.setFormat(method.format)
        holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) = Unit
            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                val surface = holder.surface
                post {
                    destroyWindow(index)
                    windows[index] = EGL14.eglCreateWindowSurface(this@GridCompositor.display, this@GridCompositor.config, surface, intArrayOf(EGL14.EGL_NONE), 0)
                    redraw()
                }
            }

            // Yüzey yok edilmeden önce çizimin bırakılması beklenir.
            override fun surfaceDestroyed(holder: SurfaceHolder) {
                await { destroyWindow(index) }
            }
        })
    }

    /** OpenGL açılamadıysa false; çağıran ayrı yüzeylere döner. */
    val ready: Boolean = await { initialize() } && program != 0

    fun setDesignSize(width: Int, height: Int) = post { designWidth = width; designHeight = height }

    fun acquire(): Slot? {
        val slot = Slot()
        val ok = await {
            val ids = IntArray(1)
            GLES20.glGenTextures(1, ids, 0)
            slot.textureId = ids[0]
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, ids[0])
            for ((name, value) in listOf(
                GLES20.GL_TEXTURE_MIN_FILTER to GLES20.GL_LINEAR, GLES20.GL_TEXTURE_MAG_FILTER to GLES20.GL_LINEAR,
                GLES20.GL_TEXTURE_WRAP_S to GLES20.GL_CLAMP_TO_EDGE, GLES20.GL_TEXTURE_WRAP_T to GLES20.GL_CLAMP_TO_EDGE,
            )) GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, name, value)
            slot.texture = SurfaceTexture(ids[0])
            slot.texture.setOnFrameAvailableListener({ slot.pending = true; redraw() }, handler)
            slot.surface = Surface(slot.texture)
            slots.add(slot)
        }
        return slot.takeIf { ok }
    }

    fun release() {
        await {
            slots.forEach { it.surface.release(); it.texture.release() }
            slots.clear()
            windows.indices.forEach(::destroyWindow)
            if (display != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                EGL14.eglDestroySurface(display, idle)
                EGL14.eglDestroyContext(display, eglContext)
                display = EGL14.EGL_NO_DISPLAY
            }
        }
        thread.quitSafely()
    }

    private fun post(block: () -> Unit) {
        handler.post { if (display != EGL14.EGL_NO_DISPLAY) block() }
    }

    private fun await(block: () -> Unit): Boolean {
        if (!thread.isAlive) return false
        val done = CountDownLatch(1)
        var ok = false
        handler.post {
            ok = runCatching(block).isSuccess
            done.countDown()
        }
        return done.await(2, TimeUnit.SECONDS) && ok
    }

    private fun initialize() {
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        check(EGL14.eglInitialize(display, version, 0, version, 1))
        val configs = arrayOfNulls<EGLConfig>(64)
        val count = IntArray(1)
        val wanted = intArrayOf(
            EGL14.EGL_RED_SIZE, method.red, EGL14.EGL_GREEN_SIZE, method.green,
            EGL14.EGL_BLUE_SIZE, method.red, EGL14.EGL_ALPHA_SIZE, method.alpha,
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT or EGL14.EGL_PBUFFER_BIT, EGL14.EGL_NONE,
        )
        check(EGL14.eglChooseConfig(display, wanted, 0, configs, 0, configs.size, count, 0) && count[0] > 0)
        // "En az 8 bit" isteği 10 bitlik ayarı öne getirir; Allwinner HWC onu reddediyor (FORMAT_MISS).
        config = configs.take(count[0]).filterNotNull().first { candidate ->
            listOf(
                EGL14.EGL_RED_SIZE to method.red, EGL14.EGL_GREEN_SIZE to method.green,
                EGL14.EGL_BLUE_SIZE to method.red, EGL14.EGL_ALPHA_SIZE to method.alpha,
            ).all { (size, bits) ->
                val value = IntArray(1)
                EGL14.eglGetConfigAttrib(display, candidate, size, value, 0) && value[0] == bits
            }
        }
        eglContext = EGL14.eglCreateContext(
            display, config, EGL14.EGL_NO_CONTEXT, intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0,
        )
        idle = EGL14.eglCreatePbufferSurface(display, config, intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0)
        check(EGL14.eglMakeCurrent(display, idle, idle, eglContext))
        program = link(
            """
            attribute vec2 position; attribute vec2 coordinate; uniform mat4 transform; varying vec2 at;
            void main() { gl_Position = vec4(position, 0.0, 1.0); at = (transform * vec4(coordinate, 0.0, 1.0)).xy; }
            """,
            """
            #extension GL_OES_EGL_image_external : require
            precision mediump float; uniform samplerExternalOES frame; varying vec2 at;
            void main() { gl_FragColor = texture2D(frame, at); }
            """,
        )
    }

    private fun link(vertex: String, fragment: String): Int {
        fun compile(type: Int, source: String): Int {
            val shader = GLES20.glCreateShader(type)
            GLES20.glShaderSource(shader, source.trimIndent())
            GLES20.glCompileShader(shader)
            val status = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
            check(status[0] != 0) { GLES20.glGetShaderInfoLog(shader) }
            return shader
        }
        val linked = GLES20.glCreateProgram()
        GLES20.glAttachShader(linked, compile(GLES20.GL_VERTEX_SHADER, vertex))
        GLES20.glAttachShader(linked, compile(GLES20.GL_FRAGMENT_SHADER, fragment))
        GLES20.glLinkProgram(linked)
        val status = IntArray(1)
        GLES20.glGetProgramiv(linked, GLES20.GL_LINK_STATUS, status, 0)
        check(status[0] != 0) { GLES20.glGetProgramInfoLog(linked) }
        return linked
    }

    private fun destroyWindow(index: Int) {
        val window = windows[index]
        if (window == EGL14.EGL_NO_SURFACE) return
        EGL14.eglMakeCurrent(display, idle, idle, eglContext)
        EGL14.eglDestroySurface(display, window)
        windows[index] = EGL14.EGL_NO_SURFACE
    }

    // Dört yayının kareleri art arda gelir; hepsi tek çizimde toplanır.
    private fun redraw() {
        if (scheduled) return
        scheduled = true
        val fps = maxFps
        val wait = if (fps > 0) (drawnAt + 1000 / fps - SystemClock.uptimeMillis()).coerceAtLeast(4) else 4
        handler.postDelayed({
            scheduled = false
            drawnAt = SystemClock.uptimeMillis()
            draw()
        }, wait)
    }

    private fun draw() {
        if (display == EGL14.EGL_NO_DISPLAY) return
        if (!EGL14.eglMakeCurrent(display, idle, idle, eglContext)) return
        // Ekran yokken de kareler tüketilir; yoksa çözücü bekler.
        slots.forEach { slot ->
            if (!slot.pending) return@forEach
            slot.pending = false
            runCatching {
                slot.texture.updateTexImage()
                slot.texture.getTransformMatrix(slot.matrix)
                slot.hasFrame = true
            }
        }
        windows.forEachIndexed { index, window ->
            if (window != EGL14.EGL_NO_SURFACE) paint(window, index * (bufferWidth / method.parts))
        }
    }

    /** Ortak resmin [left] pikselinden başlayan parçasını [window] yüzeyine çizer. */
    private fun paint(window: EGLSurface, left: Int) {
        if (!EGL14.eglMakeCurrent(display, window, window, eglContext)) return
        GLES20.glViewport(0, 0, bufferWidth / method.parts + method.extra, bufferHeight + method.extra)
        GLES20.glClearColor(0f, 0f, 0f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        GLES20.glUseProgram(program)
        val position = GLES20.glGetAttribLocation(program, "position")
        val coordinate = GLES20.glGetAttribLocation(program, "coordinate")
        val transform = GLES20.glGetUniformLocation(program, "transform")
        vertices.position(0)
        GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 16, vertices)
        GLES20.glEnableVertexAttribArray(position)
        vertices.position(2)
        GLES20.glVertexAttribPointer(coordinate, 2, GLES20.GL_FLOAT, false, 16, vertices)
        GLES20.glEnableVertexAttribArray(coordinate)
        slots.forEach { slot ->
            if (!slot.hasFrame) return@forEach
            val fit = Layouts.fit(slot.area, slot.videoWidth, slot.videoHeight)
            val x = fit.x * bufferWidth / designWidth
            val y = fit.y * bufferHeight / designHeight
            val width = (fit.x + fit.width) * bufferWidth / designWidth - x
            val height = (fit.y + fit.height) * bufferHeight / designHeight - y
            // OpenGL'de başlangıç sol alttadır.
            GLES20.glViewport(x - left, bufferHeight + method.extra - y - height, width, height)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, slot.textureId)
            GLES20.glUniformMatrix4fv(transform, 1, false, slot.matrix, 0)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        }
        EGL14.eglSwapBuffers(display, window)
    }
}
