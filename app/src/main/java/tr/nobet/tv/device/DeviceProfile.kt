package tr.nobet.tv.device

import android.content.Context
import android.hardware.display.DisplayManager
import android.media.MediaCodecList
import android.os.Build
import android.view.Display
import tr.nobet.tv.core.Layouts
import tr.nobet.tv.core.Rect
import java.io.File
import kotlin.math.roundToInt

/**
 * Video katmanı ne kadar küçültülebilir. [maxRatio]: kaynak alanının, arayüz birimindeki hedef
 * alana bölümü bu değere ulaşırsa kutucuk çok küçük sayılır; null ise sınır yoktur.
 */
data class ScaleRule(val maxRatio: Float?) {

    /** [width]x[height] görüntü, [tile] kutucuğuna sığdırılınca sınıra ulaşıyor mu. */
    fun tooSmall(width: Int, height: Int, tile: Rect): Boolean {
        val limit = maxRatio ?: return false
        if (width <= 0 || height <= 0) return false
        val shown = Layouts.fit(tile, width, height)
        if (shown.width <= 0 || shown.height <= 0) return false
        return width.toLong() * height >= limit.toDouble() * shown.width * shown.height
    }

    companion object {
        /**
         * Allwinner HWC (H313, Android 10, 720p arayüz) oran 16 ve üstünde katmanı reddedip
         * görüntüyü GPU'ya çizdiriyor (SCALE_OUT, CLIENT). Pay bırakılarak 14 alındı.
         */
        val ALLWINNER = ScaleRule(14f)
        val UNLIMITED = ScaleRule(null)
    }
}

/** Cihaza özgü davranışların toplandığı yer. */
object DeviceProfile {

    /**
     * Allwinner TV kutularında Android her zaman 1280x720 arayüz bildirir; HDMI çıkışı
     * buradan öğrenilemez.
     */
    private val displayModeIsMisleading =
        Build.HARDWARE.startsWith("sun", ignoreCase = true)

    val scaleRule =
        if (Build.HARDWARE.startsWith("sun", ignoreCase = true)) ScaleRule.ALLWINNER else ScaleRule.UNLIMITED

    /**
     * Izgara birleştiricinin yüzey boyutu. Allwinner kutuda HDMI çıkışı okunamadığı için
     * 2K panele göre seçildi; diğer cihazlarda arayüz boyutu yeterlidir.
     */
    val compositeSize: Pair<Int, Int> =
        if (Build.HARDWARE.startsWith("sun", ignoreCase = true)) 2560 to 1440 else 1280 to 720

    /** HDMI çıkışı, güvenilir değilse boş metin. */
    fun screenDescription(context: Context): String {
        if (displayModeIsMisleading) return ""
        val display = context.getSystemService(DisplayManager::class.java)
            .getDisplay(Display.DEFAULT_DISPLAY) ?: return ""
        val mode = display.mode
        return "${mode.physicalWidth}x${mode.physicalHeight}, ${mode.refreshRate.roundToInt()} Hz"
    }

    /** En sıcak bölge (°C); okunamıyorsa null. */
    fun temperature(): Float? = runCatching {
        File("/sys/class/thermal").listFiles { f -> f.name.startsWith("thermal_zone") }
            ?.mapNotNull { zone -> runCatching { File(zone, "temp").readText().trim().toFloat() }.getOrNull() }
            ?.map { if (it > 1000) it / 1000 else it }
            ?.filter { it in 1f..150f }
            ?.maxOrNull()
    }.getOrNull()

    /** Kodek adı varsaymadan: bu boyut için uygun bir çözücü var mı. */
    fun canDecode(codec: String, width: Int, height: Int): Boolean {
        val mime = if (codec == "H.265") "video/hevc" else "video/avc"
        val beyondFullHd = width.toLong() * height > 1920L * 1088
        return MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.any { info ->
            !info.isEncoder &&
                (!beyondFullHd || Build.VERSION.SDK_INT < 29 || info.isHardwareAccelerated) &&
                info.supportedTypes.any { it.equals(mime, true) } &&
                info.getCapabilitiesForType(mime).videoCapabilities?.isSizeSupported(width, height) == true
        }
    }
}
