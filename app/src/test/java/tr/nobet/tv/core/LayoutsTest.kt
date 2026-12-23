package tr.nobet.tv.core

import org.junit.Assert.assertEquals
import org.junit.Test

class LayoutsTest {
    @Test fun tilesCoverTheScreenWithoutOverlap() {
        for (layout in listOf(WallLayout.SINGLE, WallLayout.DUAL, WallLayout.QUAD, WallLayout.ONE_PLUS_THREE)) {
            for ((w, h) in listOf(1280 to 720, 1281 to 721, 1920 to 1080)) {
                val tiles = Layouts.tiles(layout, w, h)
                assertEquals(layout.slots, tiles.size)
                assertEquals(w * h, tiles.sumOf { it.width * it.height })
                for (a in tiles) for (b in tiles) if (a !== b) {
                    val overlap = a.x < b.x + b.width && b.x < a.x + a.width &&
                        a.y < b.y + b.height && b.y < a.y + a.height
                    assertEquals("$layout $a $b", false, overlap)
                }
            }
        }
    }

    @Test fun fitKeepsAspectRatio() {
        val screen = Rect(0, 0, 1280, 720)
        assertEquals(screen, Layouts.fit(screen, 2560, 1440))
        assertEquals(Rect(160, 0, 960, 720), Layouts.fit(screen, 640, 480))
        assertEquals(Rect(0, 90, 640, 180), Layouts.fit(Rect(0, 0, 640, 360), 1280, 360))
        assertEquals(screen, Layouts.fit(screen, 0, 0))
    }
}
