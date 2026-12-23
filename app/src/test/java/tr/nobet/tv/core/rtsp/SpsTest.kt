package tr.nobet.tv.core.rtsp

import org.junit.Assert.assertEquals
import org.junit.Test

private fun bytes(hex: String) = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

/** Örnekler FFmpeg (libx264, libx265) çıktısından alındı. */
class SpsTest {
    @Test fun h264() {
        assertEquals(640 to 360, Sps.h264(bytes("6764001eacd940a02ff97011000003000100000300320f162d96")))
        assertEquals(2560 to 1440, Sps.h264(bytes("67640032acd9402800b5b011000003000100000300320f183196")))
        assertEquals(1920 to 1080, Sps.h264(bytes("67640028acd940780227e5c044000003000400000300c83c60c658")))
    }

    @Test fun h265() {
        assertEquals(640 to 360, Sps.h265(bytes("42010101600000030090000003000003003fa00502016965959a4932bc05a02000000300200000030321")))
        assertEquals(3840 to 2160, Sps.h265(bytes("420101016000000300900000030000030096a001e020021c596566924caf016808000003000800000300c840")))
        assertEquals(1920 to 1080, Sps.h265(bytes("420101016000000300900000030000030078a003c08010e596566924caf0168080000003008000000c84")))
    }
}
