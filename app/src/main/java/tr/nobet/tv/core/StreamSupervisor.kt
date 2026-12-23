package tr.nobet.tv.core

import kotlin.random.Random

enum class StreamState { CONNECTING, PLAYING, WAITING }

enum class StreamError { UNREACHABLE, AUTH, UNSUPPORTED, NOT_FOUND, FROZEN, BAD_ADDRESS }

/**
 * Tek bir yayının yaşam döngüsü: ilk kare bekleme, donma algılama ve yeniden bağlanma.
 * Zaman dışarıdan verilir; oynatıcıyı bilmez.
 */
class StreamSupervisor(
    private val latency: LatencyProfile,
    private val random: Random = Random.Default,
) {
    var state = StreamState.CONNECTING
        private set
    var error: StreamError? = null
        private set
    var reconnects = 0
        private set

    private var attempt = 0
    private var startedAt = 0L
    private var retryAt = 0L
    private var lastFrames = 0
    private var lastProgressAt = 0L
    private var playingSince = 0L

    fun start(now: Long) {
        state = StreamState.CONNECTING
        startedAt = now
        lastFrames = 0
        lastProgressAt = now
    }

    fun onFirstFrame(now: Long) {
        state = StreamState.PLAYING
        error = null
        playingSince = now
        lastProgressAt = now
    }

    fun onFailure(now: Long, failure: StreamError) {
        if (state == StreamState.WAITING) return
        state = StreamState.WAITING
        error = failure
        retryAt = now + Backoff.delayMs(attempt, failure == StreamError.AUTH, random)
        attempt++
    }

    /** Ağ geri geldiğinde beklemeyi atlar. Kimlik hatasında atlamaz. */
    fun onNetworkAvailable(now: Long) {
        if (state == StreamState.WAITING && error != StreamError.AUTH) {
            retryAt = now
            attempt = 0
        }
    }

    /** @return oynatıcı şimdi yeniden başlatılmalıysa true. */
    fun tick(now: Long, renderedFrames: Int): Boolean {
        when (state) {
            StreamState.WAITING -> if (now >= retryAt) {
                reconnects++
                start(now)
                return true
            }
            StreamState.CONNECTING ->
                if (now - startedAt >= CONNECT_TIMEOUT_MS) onFailure(now, StreamError.UNREACHABLE)
            StreamState.PLAYING -> {
                if (renderedFrames != lastFrames) {
                    lastFrames = renderedFrames
                    lastProgressAt = now
                    // Kısa süre kare verip kopan yayın bekleme süresini sıfırlamasın.
                    if (now - playingSince >= STABLE_MS) attempt = 0
                } else if (now - lastProgressAt >= freezeTimeoutMs()) {
                    onFailure(now, StreamError.FROZEN)
                }
            }
        }
        return false
    }

    fun freezeTimeoutMs(): Long = when (latency) {
        LatencyProfile.LOW -> 5_000
        LatencyProfile.BALANCED -> 8_000
        LatencyProfile.STABLE -> 15_000
    }

    companion object {
        const val CONNECT_TIMEOUT_MS = 20_000L
        const val STABLE_MS = 30_000L
    }
}
