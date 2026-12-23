package tr.nobet.tv.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WallModelTest {
    private val wall = WallState().update(WallLayout.QUAD, listOf("a", "b", "c", "d", "e", "f"))

    @Test fun pagesAndFocus() {
        assertEquals(2, wall.pageCount)
        assertEquals(listOf("a", "b", "c", "d"), wall.visible)
        val d = wall.move(Direction.RIGHT).move(Direction.DOWN)
        assertEquals("d", d.open().fullscreen)
        assertEquals(listOf("e", "f"), d.move(Direction.RIGHT).visible)
        assertEquals(listOf("e", "f"), wall.move(Direction.LEFT).visible)
    }

    @Test fun fullscreenStepsThroughAllCamerasAndReturnsToTheirPage() {
        var s = wall.showFullscreen("d").move(Direction.RIGHT)
        assertEquals("e", s.fullscreen)
        s = s.close()
        assertEquals(1, s.page)
        assertEquals("e", s.visible[s.focus])
        assertEquals("f", wall.showFullscreen("a").move(Direction.LEFT).fullscreen)
    }

    @Test fun survivesCameraChanges() {
        val s = wall.showFullscreen("e")
        assertEquals("e", s.update(WallLayout.QUAD, listOf("e", "a")).fullscreen)
        assertNull(s.update(WallLayout.QUAD, listOf("a")).fullscreen)
        assertEquals(0, s.update(WallLayout.QUAD, emptyList()).page)
    }

    @Test fun bigPlusThreeNavigation() {
        val s = WallState().update(WallLayout.ONE_PLUS_THREE, listOf("a", "b", "c", "d"))
        val right = s.move(Direction.RIGHT)
        assertEquals(1, right.focus)
        assertEquals(2, right.move(Direction.DOWN).focus)
        assertEquals(0, right.move(Direction.LEFT).focus)
    }

    @Test
    fun secilenKamerayaTekAdimdaGecilir() {
        val ids = listOf("a", "b", "c", "d", "e")
        val single = WallState(WallLayout.SINGLE, ids).show("d")
        assertEquals(listOf("d"), single.visible)
        assertEquals(null, single.fullscreen)
        assertEquals("c", WallState(WallLayout.QUAD, ids).show("c").fullscreen)
    }
}
