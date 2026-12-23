package tr.nobet.tv.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RtspAddressTest {
    @Test fun parsesPlainAddress() {
        val a = RtspAddress.parse(" rtsp://192.168.1.20/Streaming/Channels/101?x=1 ")!!
        assertEquals("192.168.1.20", a.host)
        assertEquals(554, a.port)
        assertEquals("/Streaming/Channels/101?x=1", a.path)
        assertEquals("", a.username)
        assertEquals("rtsp://192.168.1.20/Streaming/Channels/101?x=1", a.bare)
    }

    @Test fun splitsCredentialsWithSpecialCharacters() {
        for (password in listOf("a@b", "a:b", "a/b", "a#b", "a%b", "p@:/#%w", "x?y", "12/34", "@@@")) {
            val a = RtspAddress.parse("rtsp://admin:$password@192.168.1.20:8554/s1")
            assertEquals(password, a?.password)
            assertEquals("admin", a?.username)
            assertEquals("rtsp://192.168.1.20:8554/s1", a?.bare)
        }
    }

    @Test fun decodesPercentEncodedCredentials() {
        val a = RtspAddress.parse("rtsp://ad%40min:p%3Ass%25@cam.local/s")!!
        assertEquals("ad@min", a.username)
        assertEquals("p:ss%", a.password)
    }

    @Test fun atSignInPathIsNotCredentials() {
        val a = RtspAddress.parse("rtsp://192.168.1.20:554/live@main")!!
        assertEquals("192.168.1.20", a.host)
        assertEquals("/live@main", a.path)
        assertEquals("", a.username)
    }

    @Test fun rejectsInvalid() {
        for (bad in listOf("", "http://1.2.3.4/", "rtsp://", "rtsp://host:99999/", "rtsp://ho st/", "1.2.3.4/s")) {
            assertNull(bad, RtspAddress.parse(bad))
        }
    }

    @Test fun ipv6AndSecure() {
        val a = RtspAddress.parse("RTSPS://[fd00::5]/s")!!
        assertEquals("fd00::5", a.host)
        assertEquals(322, a.port)
        assertEquals("rtsps://[fd00::5]/s", a.bare)
    }

    @Test fun playbackUrlEncodesCredentials() {
        val url = RtspAddress.playbackUrl("rtsp://10.0.0.2/s", "admin", "p@:/#% ü")!!
        assertEquals("rtsp://admin:p%40%3A%2F%23%25%20%C3%BC@10.0.0.2:554/s", url)
        // Media3 ayrıştırıcısının yaptığı gibi: tek '@' ve çözülünce özgün değer.
        assertEquals(1, url.count { it == '@' })
        assertEquals("p@:/#% ü", RtspAddress.parse(url)!!.password)
        assertEquals("rtsp://10.0.0.2:554/s", RtspAddress.playbackUrl("rtsp://10.0.0.2/s", "", ""))
    }
}
