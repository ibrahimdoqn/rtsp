package tr.nobet.tv.device

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import tr.nobet.tv.core.Layouts
import tr.nobet.tv.core.Rect
import tr.nobet.tv.core.WallLayout

class ScaleRuleTest {

    private val rule = ScaleRule.ALLWINNER

    /** TV'deki gibi: kutucukların arasında birer piksel boşluk. */
    private fun tiles(layout: WallLayout) = Layouts.tiles(layout, 1280, 720).map {
        val gap = if (layout == WallLayout.SINGLE) 0 else 1
        Rect(it.x + gap, it.y + gap, it.width - 2 * gap, it.height - 2 * gap)
    }

    @Test fun measuredQuadTileWithMainStreamIsTooSmall() =
        assertTrue(rule.tooSmall(2560, 1440, tiles(WallLayout.QUAD).first()))

    @Test fun subStreamAndFullHdFitTheQuadTile() {
        val tile = tiles(WallLayout.QUAD).first()
        assertFalse(rule.tooSmall(640, 360, tile))
        assertFalse(rule.tooSmall(1920, 1080, tile))
    }

    @Test fun fullScreenKeepsTheMainStream() {
        val screen = tiles(WallLayout.SINGLE).first()
        assertFalse(rule.tooSmall(2560, 1440, screen))
        assertFalse(rule.tooSmall(3840, 2160, screen))
    }

    @Test fun dualAndSmallTilesAreCovered() {
        assertTrue(rule.tooSmall(2560, 1440, tiles(WallLayout.DUAL).first()))
        val corner = tiles(WallLayout.ONE_PLUS_THREE)
        assertFalse(rule.tooSmall(2560, 1440, corner[0]))
        assertTrue(rule.tooSmall(1920, 1080, corner[1]))
    }

    @Test fun limitIsInclusive() {
        // 100x100 hedefte 374² / 10000 = 13,99 ve 375² / 10000 = 14,06.
        assertTrue(rule.tooSmall(375, 375, Rect(0, 0, 100, 100)))
        assertFalse(rule.tooSmall(374, 374, Rect(0, 0, 100, 100)))
    }

    @Test fun otherDevicesHaveNoLimit() {
        assertFalse(ScaleRule.UNLIMITED.tooSmall(3840, 2160, Rect(0, 0, 100, 100)))
        assertFalse(rule.tooSmall(0, 0, Rect(0, 0, 100, 100)))
    }
}
