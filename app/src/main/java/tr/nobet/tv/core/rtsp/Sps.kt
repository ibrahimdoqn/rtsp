package tr.nobet.tv.core.rtsp

/** H.264 ve H.265 SPS biriminden görüntü boyutu. */
object Sps {
    private class Bits(nal: ByteArray, skip: Int) {
        // Öykünme önleme baytlarını (00 00 03) çıkar.
        private val data: ByteArray = java.io.ByteArrayOutputStream().also { out ->
            var zeros = 0
            for (i in skip until nal.size) {
                val b = nal[i].toInt() and 0xff
                if (zeros >= 2 && b == 3) {
                    zeros = 0
                    continue
                }
                zeros = if (b == 0) zeros + 1 else 0
                out.write(b)
            }
        }.toByteArray()
        private var position = 0

        fun bit(): Int {
            val b = (data[position / 8].toInt() shr (7 - position % 8)) and 1
            position++
            return b
        }

        fun u(n: Int): Int {
            var v = 0
            repeat(n) { v = (v shl 1) or bit() }
            return v
        }

        fun skip(n: Int) {
            position += n
        }

        fun ue(): Int {
            var zeros = 0
            while (bit() == 0) {
                zeros++
                require(zeros < 31)
            }
            return (1 shl zeros) - 1 + u(zeros)
        }

        fun se(): Int {
            val v = ue()
            return if (v % 2 == 1) (v + 1) / 2 else -(v / 2)
        }
    }

    private val highProfiles = setOf(100, 110, 122, 244, 44, 83, 86, 118, 128, 138, 139, 134, 135)

    fun h264(nal: ByteArray): Pair<Int, Int>? = runCatching {
        val r = Bits(nal, 1)
        val profile = r.u(8)
        r.skip(16)
        r.ue()
        var chroma = 1
        if (profile in highProfiles) {
            chroma = r.ue()
            if (chroma == 3) r.skip(1)
            r.ue()
            r.ue()
            r.skip(1)
            if (r.bit() == 1) {
                repeat(if (chroma != 3) 8 else 12) { i ->
                    if (r.bit() == 1) {
                        var last = 8
                        var next = 8
                        repeat(if (i < 6) 16 else 64) {
                            if (next != 0) next = (last + r.se() + 256) % 256
                            if (next != 0) last = next
                        }
                    }
                }
            }
        }
        r.ue()
        when (r.ue()) {
            0 -> r.ue()
            1 -> {
                r.skip(1)
                r.se()
                r.se()
                repeat(r.ue()) { r.se() }
            }
        }
        r.ue()
        r.skip(1)
        var width = (r.ue() + 1) * 16
        val mapUnits = r.ue() + 1
        val frameOnly = r.bit()
        var height = (2 - frameOnly) * mapUnits * 16
        if (frameOnly == 0) r.skip(1)
        r.skip(1)
        if (r.bit() == 1) {
            val unitX = if (chroma == 0 || chroma == 3) 1 else 2
            val unitY = (if (chroma == 1) 2 else 1) * (2 - frameOnly)
            width -= (r.ue() + r.ue()) * unitX
            height -= (r.ue() + r.ue()) * unitY
        }
        width to height
    }.getOrNull()

    fun h265(nal: ByteArray): Pair<Int, Int>? = runCatching {
        val r = Bits(nal, 2)
        r.skip(4)
        val subLayers = r.u(3)
        r.skip(1)
        r.skip(96) // genel profile_tier_level
        val profilePresent = BooleanArray(subLayers)
        val levelPresent = BooleanArray(subLayers)
        for (i in 0 until subLayers) {
            profilePresent[i] = r.bit() == 1
            levelPresent[i] = r.bit() == 1
        }
        if (subLayers > 0) r.skip(2 * (8 - subLayers))
        for (i in 0 until subLayers) {
            if (profilePresent[i]) r.skip(88)
            if (levelPresent[i]) r.skip(8)
        }
        r.ue()
        val chroma = r.ue()
        if (chroma == 3) r.skip(1)
        var width = r.ue()
        var height = r.ue()
        if (r.bit() == 1) {
            val unitX = if (chroma == 1 || chroma == 2) 2 else 1
            val unitY = if (chroma == 1) 2 else 1
            width -= (r.ue() + r.ue()) * unitX
            height -= (r.ue() + r.ue()) * unitY
        }
        width to height
    }.getOrNull()
}
