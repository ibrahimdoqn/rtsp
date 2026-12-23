package tr.nobet.tv.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MaskTest {
    @Test fun hidesUserAndPassword() =
        assertEquals("rtsp://***@10.0.0.2:554/s1", Mask.text("rtsp://admin:gizli@10.0.0.2:554/s1"))

    @Test fun hidesPasswordWithSpecialCharacters() {
        for (password in listOf("a@b", "a:b", "a/b", "a#b", "a%b", "@:/#%", "%40%3A")) {
            val masked = Mask.text("Hata: rtsp://admin:Zq$password@10.0.0.2/s1 açılamadı")
            assertEquals("Hata: rtsp://***@10.0.0.2/s1 açılamadı", masked)
        }
    }

    @Test fun hidesQueryCredentialsAndHeaders() {
        val masked = Mask.text("RTSPS://h/x?user=ali&password=1234&channel=1\nAuthorization: Basic YWJj")
        assertFalse(masked.contains("ali"))
        assertFalse(masked.contains("1234"))
        assertFalse(masked.contains("YWJj"))
        assert(masked.contains("channel=1"))
    }

    @Test fun leavesPlainTextAlone() {
        assertEquals("rtsp://10.0.0.2/s1", Mask.text("rtsp://10.0.0.2/s1"))
        assertEquals("", Mask.text(null))
    }
}
