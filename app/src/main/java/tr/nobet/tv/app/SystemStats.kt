package tr.nobet.tv.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.Process
import android.os.StatFs
import android.os.SystemClock
import android.system.Os
import android.system.OsConstants
import java.io.File
import java.net.Inet4Address

/** Ağ bağlantısı; okunamayan değer null kalır. */
data class Link(val type: String, val ip: String, val rssi: Int?, val mbps: Int?, val mhz: Int?)

/** Sayaçlar ve son iki ölçümden hesaplanan hızlar. */
data class Load(
    val rxRate: Long?, val txRate: Long?,
    val rxTotal: Long?, val txTotal: Long?,
    val appRx: Long?, val appTx: Long?,
    val cpuPercent: Int?, val appCpuPercent: Int?,
)

/**
 * Cihazın izin verdiği ölçümler. Root kullanılmaz: Android'in uygulamaya kapattığı bir değer
 * uydurulmaz, null döner ve sayfada gösterilmez.
 */
class SystemStats(private val context: Context) {
    private var at = 0L
    private var rx = 0L
    private var tx = 0L
    private var appTicks = 0L
    private var cpu: Pair<Long, Long>? = null
    private var last: Load? = null

    @Synchronized
    fun load(): Load {
        val now = SystemClock.elapsedRealtime()
        last?.takeIf { now - at < MIN_INTERVAL_MS }?.let { return it }
        val rxNow = TrafficStats.getTotalRxBytes().takeIf { it >= 0 }
        val txNow = TrafficStats.getTotalTxBytes().takeIf { it >= 0 }
        val ticksNow = ownTicks()
        val cpuNow = totalCpu()
        val passed = now - at
        val first = last == null
        fun rate(value: Long?, before: Long) =
            if (first || value == null) null else ((value - before).coerceAtLeast(0) * 1000 / passed)
        val appCpu = if (first) null else {
            val perSecond = Os.sysconf(OsConstants._SC_CLK_TCK)
            val cores = Runtime.getRuntime().availableProcessors()
            ((ticksNow - appTicks).coerceAtLeast(0) * 100_000 / (perSecond * passed * cores)).toInt().coerceAtMost(100)
        }
        val before = cpu
        val total = if (first || cpuNow == null || before == null || cpuNow.second <= before.second) null else {
            ((cpuNow.first - before.first) * 100 / (cpuNow.second - before.second)).toInt().coerceIn(0, 100)
        }
        val uid = Process.myUid()
        val result = Load(
            rate(rxNow, rx), rate(txNow, tx), rxNow, txNow,
            TrafficStats.getUidRxBytes(uid).takeIf { it >= 0 }, TrafficStats.getUidTxBytes(uid).takeIf { it >= 0 },
            total, appCpu,
        )
        at = now
        rx = rxNow ?: 0
        tx = txNow ?: 0
        appTicks = ticksNow
        cpu = cpuNow
        last = result
        return result
    }

    /** Uygulamanın ve alt işlemlerinin (aktarıcı) harcadığı işlemci süresi. /proc yalnızca kendimizinkileri gösterir. */
    private fun ownTicks(): Long = File("/proc").listFiles().orEmpty()
        .filter { it.name.all(Char::isDigit) }
        .sumOf { dir ->
            runCatching {
                if (Os.stat(dir.path).st_uid != Process.myUid()) return@runCatching 0L
                // İşlem adı boşluk içerebilir; alanlar son ")" işaretinden sonra sayılır.
                val fields = File(dir, "stat").readText().substringAfterLast(')').trim().split(' ')
                fields[11].toLong() + fields[12].toLong()
            }.getOrDefault(0L)
        }

    /** (meşgul, toplam) sayaçları. Android 8'den beri çoğu cihazda uygulamalara kapalıdır. */
    private fun totalCpu(): Pair<Long, Long>? = runCatching {
        val values = File("/proc/stat").useLines { it.first() }.split(' ').drop(1).filter { it.isNotBlank() }.map(String::toLong)
        val idle = values[3] + values.getOrElse(4) { 0 }
        val all = values.take(8).sum()
        (all - idle) to all
    }.getOrNull()

    fun cpuMhz(): List<Int> = (0 until Runtime.getRuntime().availableProcessors()).mapNotNull { core ->
        runCatching {
            File("/sys/devices/system/cpu/cpu$core/cpufreq/scaling_cur_freq").readText().trim().toInt() / 1000
        }.getOrNull()
    }

    fun freeStorageMb(): Long = runCatching { StatFs(context.filesDir.path).availableBytes / (1024 * 1024) }.getOrDefault(0)

    @Suppress("DEPRECATION") // connectionInfo: Android 10'da tek ve izinsiz konumsuz yol.
    fun link(): Link = runCatching {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val network = manager.activeNetwork ?: return Link("none", "", null, null, null)
        val capabilities = manager.getNetworkCapabilities(network)
        val ip = manager.getLinkProperties(network)?.linkAddresses
            ?.firstOrNull { it.address is Inet4Address }?.address?.hostAddress.orEmpty()
        when {
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> Link("ethernet", ip, null, null, null)
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> {
                val info = context.applicationContext.getSystemService(WifiManager::class.java).connectionInfo
                Link(
                    "wifi", ip,
                    info?.rssi?.takeIf { it in -126..-1 },
                    info?.linkSpeed?.takeIf { it > 0 },
                    info?.frequency?.takeIf { it > 0 },
                )
            }
            else -> Link("other", ip, null, null, null)
        }
    }.getOrDefault(Link("none", "", null, null, null))

    private companion object {
        const val MIN_INTERVAL_MS = 900L
    }
}
