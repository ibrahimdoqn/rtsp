package tr.nobet.tv.core

/**
 * Canlı yayında birikmiş gecikmeyi kapatmak için oynatma hızı. [bufferedMs] oynatıcıda henüz
 * gösterilmemiş görüntünün süresidir; hedefin üstündeyse yayın hızlandırılır.
 */
object CatchUp {
    fun target(latency: LatencyProfile): Long = when (latency) {
        LatencyProfile.LOW -> 300
        LatencyProfile.BALANCED -> 700
        LatencyProfile.STABLE -> 4_000
    }

    fun speed(bufferedMs: Long, latency: LatencyProfile): Float {
        val target = target(latency)
        return when {
            bufferedMs > target + 1_500 -> 1.5f
            bufferedMs > target -> 1.15f
            else -> 1f
        }
    }
}
