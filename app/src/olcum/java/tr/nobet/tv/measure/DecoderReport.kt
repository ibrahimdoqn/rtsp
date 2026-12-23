package tr.nobet.tv.measure

import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.os.Build
import org.json.JSONObject

/** MediaCodecList'in bildirdiği video çözücü kapasitesi. Kodek adı varsayılmaz. */
object DecoderReport {
    private val types = listOf("video/avc", "video/hevc")
    private val cases = listOf(
        Triple(640, 360, 25), Triple(1920, 1080, 25), Triple(2560, 1440, 20),
        Triple(3840, 2160, 15), Triple(3840, 2160, 25),
    )

    fun entries(): List<JSONObject> =
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
            .filter { !it.isEncoder }
            .flatMap { info -> types.mapNotNull { type -> describe(info, type) } }

    private fun describe(info: MediaCodecInfo, type: String): JSONObject? {
        if (info.supportedTypes.none { it.equals(type, ignoreCase = true) }) return null
        val caps = info.getCapabilitiesForType(type)
        val video = caps.videoCapabilities ?: return null
        val result = JSONObject()
            .put("kind", "decoder")
            .put("name", info.name)
            .put("type", type)
            .put("maxInstances", caps.maxSupportedInstances)
            .put("widths", video.supportedWidths.toString())
            .put("heights", video.supportedHeights.toString())
        if (Build.VERSION.SDK_INT >= 29) result.put("hardware", info.isHardwareAccelerated)
        for ((w, h, fps) in cases) {
            result.put("${w}x${h}@$fps", video.isSizeSupported(w, h) && video.areSizeAndRateSupported(w, h, fps.toDouble()))
        }
        return result
    }
}
