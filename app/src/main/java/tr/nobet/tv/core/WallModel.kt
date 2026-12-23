package tr.nobet.tv.core

enum class Direction { LEFT, RIGHT, UP, DOWN }

/** Duvarın ne gösterdiği: sayfa, seçili kutucuk ve tam ekran kamera. */
data class WallState(
    val layout: WallLayout = WallLayout.QUAD,
    val ids: List<String> = emptyList(),
    val page: Int = 0,
    val focus: Int = 0,
    val fullscreen: String? = null,
) {
    val pageCount: Int get() = if (ids.isEmpty()) 1 else (ids.size + layout.slots - 1) / layout.slots

    /** Bu sayfadaki kameralar, kutucuk sırasıyla. */
    val visible: List<String> get() = ids.drop(page * layout.slots).take(layout.slots)

    fun update(layout: WallLayout, ids: List<String>): WallState {
        val selected = visible.getOrNull(focus)
        val next = copy(layout = layout, ids = ids, fullscreen = fullscreen?.takeIf { it in ids })
        val index = ids.indexOf(selected)
        return if (index >= 0) next.select(index) else {
            val p = page.coerceIn(0, next.pageCount - 1)
            val shown = next.copy(page = p)
            shown.copy(focus = focus.coerceIn(0, (shown.visible.size - 1).coerceAtLeast(0)))
        }
    }

    private fun select(index: Int) = copy(page = index / layout.slots, focus = index % layout.slots)

    fun showFullscreen(id: String): WallState {
        val index = ids.indexOf(id)
        return if (index < 0) this else select(index).copy(fullscreen = id)
    }

    /** İstenen kamerayı gösterir. Tek kamera düzeninde o sayfaya geçilir; sırayla gezme sürer. */
    fun show(id: String): WallState {
        val index = ids.indexOf(id)
        return when {
            index < 0 -> this
            layout == WallLayout.SINGLE -> select(index).copy(fullscreen = null)
            else -> showFullscreen(id)
        }
    }

    fun open(): WallState = visible.getOrNull(focus)?.let { copy(fullscreen = it) } ?: this

    fun close(): WallState = copy(fullscreen = null)

    fun nextPage(step: Int = 1): WallState = copy(page = Math.floorMod(page + step, pageCount), focus = 0)

    fun move(direction: Direction): WallState {
        if (ids.isEmpty()) return this
        val current = fullscreen
        if (current != null) {
            val step = when (direction) {
                Direction.LEFT -> -1
                Direction.RIGHT -> 1
                else -> return this
            }
            return showFullscreen(ids[Math.floorMod(ids.indexOf(current) + step, ids.size)])
        }
        val tiles = Layouts.tiles(layout, 1200, 720).take(visible.size)
        val from = tiles.getOrNull(focus) ?: return copy(focus = 0)
        val candidates = tiles.indices.filter { i ->
            val t = tiles[i]
            when (direction) {
                Direction.LEFT -> t.x + t.width <= from.x && overlaps(t.y, t.height, from.y, from.height)
                Direction.RIGHT -> t.x >= from.x + from.width && overlaps(t.y, t.height, from.y, from.height)
                Direction.UP -> t.y + t.height <= from.y && overlaps(t.x, t.width, from.x, from.width)
                Direction.DOWN -> t.y >= from.y + from.height && overlaps(t.x, t.width, from.x, from.width)
            }
        }
        if (candidates.isNotEmpty()) return copy(focus = candidates.first())
        return when {
            pageCount == 1 -> this
            direction == Direction.RIGHT -> nextPage(1)
            direction == Direction.LEFT -> nextPage(-1)
            else -> this
        }
    }

    private fun overlaps(a: Int, aLength: Int, b: Int, bLength: Int) = a < b + bLength && b < a + aLength
}
