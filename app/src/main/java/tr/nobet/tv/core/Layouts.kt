package tr.nobet.tv.core

data class Rect(val x: Int, val y: Int, val width: Int, val height: Int)

@kotlinx.serialization.Serializable
enum class WallLayout(val slots: Int) { SINGLE(1), DUAL(2), QUAD(4), ONE_PLUS_THREE(4) }

/** Kutucukların ekrandaki yerleri. Piksel artıkları son satır ve sütuna verilir. */
object Layouts {
    fun tiles(layout: WallLayout, width: Int, height: Int): List<Rect> {
        val halfW = width / 2
        val halfH = height / 2
        return when (layout) {
            WallLayout.SINGLE -> listOf(Rect(0, 0, width, height))
            WallLayout.DUAL -> listOf(
                Rect(0, 0, halfW, height),
                Rect(halfW, 0, width - halfW, height),
            )
            WallLayout.QUAD -> listOf(
                Rect(0, 0, halfW, halfH),
                Rect(halfW, 0, width - halfW, halfH),
                Rect(0, halfH, halfW, height - halfH),
                Rect(halfW, halfH, width - halfW, height - halfH),
            )
            WallLayout.ONE_PLUS_THREE -> {
                val bigW = width * 3 / 4
                val smallH = height / 3
                listOf(
                    Rect(0, 0, bigW, height),
                    Rect(bigW, 0, width - bigW, smallH),
                    Rect(bigW, smallH, width - bigW, smallH),
                    Rect(bigW, 2 * smallH, width - bigW, height - 2 * smallH),
                )
            }
        }
    }

    /** Görüntüyü en-boy oranını koruyarak kutucuğun ortasına sığdırır. */
    fun fit(area: Rect, videoWidth: Int, videoHeight: Int): Rect {
        if (videoWidth <= 0 || videoHeight <= 0) return area
        var w = area.width
        var h = (w.toLong() * videoHeight / videoWidth).toInt()
        if (h > area.height) {
            h = area.height
            w = (h.toLong() * videoWidth / videoHeight).toInt()
        }
        return Rect(area.x + (area.width - w) / 2, area.y + (area.height - h) / 2, w, h)
    }
}
