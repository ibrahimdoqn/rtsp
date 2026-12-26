package tr.nobet.tv.core

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class RemovedOptionTest {
    @Test fun storedVlcChoiceFallsBackWithoutLosingCameras() {
        val stored = """{"schema":${AppConfig.SCHEMA},"cameras":[{"id":"1","name":"Kapı","mainUrl":"rtsp://kamera/1"}],""" +
            """"settings":{"playback":"VLC_LOWEST","maxZoom":4}}"""
        val config = runBlocking { ConfigSerializer().readFrom(stored.byteInputStream()) }
        assertEquals("Kapı", config.cameras.single().name)
        assertEquals(PlaybackMode.IMMEDIATE, config.settings.playback)
        assertEquals(4, config.settings.maxZoom)
    }
}
