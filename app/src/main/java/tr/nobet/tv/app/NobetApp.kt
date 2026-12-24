package tr.nobet.tv.app

import kotlinx.coroutines.delay
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Debug
import android.os.SystemClock
import android.provider.Settings
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import tr.nobet.tv.player.Relay
import tr.nobet.tv.BuildConfig
import tr.nobet.tv.core.ConfigStore
import tr.nobet.tv.core.CrashGuard
import tr.nobet.tv.core.LogBuffer
import tr.nobet.tv.core.SecretBox
import tr.nobet.tv.core.StatusBoard
import tr.nobet.tv.core.rtsp.RtspProbe
import tr.nobet.tv.device.DeviceProfile
import tr.nobet.tv.tv.WallActivity
import tr.nobet.tv.web.AdminContext
import tr.nobet.tv.web.SystemInfo
import java.io.File
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/** Süreç boyunca tek olan nesneler. */
class NobetApp : Application() {

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val board = StatusBoard()
    /** Oynatılırken öğrenilen ana akış boyutları (adres → genişlik, yükseklik); ana iş parçacığı. */
    val mainSizes = HashMap<String, Pair<Int, Int>>()
    lateinit var log: LogBuffer
        private set
    val secrets = SecretBox(::keystoreKey)
    lateinit var store: ConfigStore
        private set
    lateinit var guard: CrashGuard
        private set
    private val startedAt = SystemClock.elapsedRealtime()

    override fun onCreate() {
        super.onCreate()
        log = LogBuffer(file = File(filesDir, "gunluk.txt")) { Log.i("Nobet", it) }
        store = ConfigStore(File(filesDir, "config.json"), scope)
        guard = CrashGuard(File(filesDir, "crash-marks"))
        rememberCrashes()
        // Dil, Activity açılırken eşzamanlı okunabilsin diye yansılanır.
        scope.launch {
            store.config.map { it.settings.language }.distinctUntilChanged().collect {
                prefs().edit().putString("language", it).apply()
            }
        }
        log.add("---- Nöbet ${BuildConfig.VERSION_NAME} başladı ----")
        log.add("Cihaz: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), " +
            "kutu ${SystemClock.elapsedRealtime() / 1000} sn önce açıldı, üzerinde gösterme izni ${if (overlayAllowed()) "var" else "YOK"}")
        scope.launch {
            while (true) {
                delay(HEALTH_MS)
                runCatching { log.add(health()) }
            }
        }
        runCatching { File(filesDir, CRASH_FILE).takeIf { it.exists() }?.readText() }.getOrNull()
            ?.let { log.add("Önceki çökme:\n$it") }
    }

    /** Düzenli sağlık satırı: sorun öncesinde neyin değiştiği buradan görülür. */
    private suspend fun health(): String {
        val info = systemInfo()
        val names = store.current().cameras.associate { it.id to it.name }
        val streams = board.cameras.value.entries.joinToString("; ") { (id, s) ->
            "${names[id] ?: id}=${s.state} ${s.fps}fps düşen=${s.dropped} yeniden=${s.reconnects}"
        }
        return "Sağlık: çalışma ${info.uptimeSeconds / 60} dk, sıcaklık ${info.temperature ?: "?"} °C, " +
            "uygulama ${info.appMemoryMb} MB, boş ${info.freeMemoryMb} MB, " +
            "ağ ${info.network}${info.wifiRssi?.let { " $it dBm" } ?: ""}, işlemci (uygulama) ${info.appCpuPercent ?: "?"}%, " +
            "TV ${if (board.tv.value.foreground) "açık" else "kapalı"}${if (streams.isEmpty()) "" else " | $streams"}"
    }

    fun language(): String = prefs().getString("language", "tr") ?: "tr"

    private fun prefs() = getSharedPreferences("ui", Context.MODE_PRIVATE)

    fun overlayAllowed(): Boolean = Build.VERSION.SDK_INT < 29 || Settings.canDrawOverlays(this)

    /** Android 10'da arka plandan ekran açmak "üzerinde göster" izni ister. */
    fun openWall(): Boolean {
        if (!overlayAllowed() && !board.tv.value.foreground) return false
        return runCatching {
            startActivity(Intent(this, WallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { log.add("Ekran açılamadı: ${it.javaClass.simpleName}") }.isSuccess
    }

    fun adminContext() = AdminContext(
        store = store,
        secrets = secrets,
        board = board,
        log = log,
        asset = { name -> runCatching { assets.open("web/$name").use { it.readBytes() } }.getOrNull() },
        system = ::systemInfo,
        probe = { url, user, password -> RtspProbe().probe(url, user, password) },
        canDecode = DeviceProfile::canDecode,
        clearSafeMode = { guard.stable() },
        openWall = ::openWall,
        live = Relay(applicationInfo.nativeLibraryDir)::open,
    )

    private val stats by lazy { SystemStats(this) }

    private fun systemInfo(): SystemInfo {
        val load = stats.load()
        val link = stats.link()
        val memory = ActivityManager.MemoryInfo()
        getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        return SystemInfo(
            version = BuildConfig.VERSION_NAME,
            uptimeSeconds = (SystemClock.elapsedRealtime() - startedAt) / 1000,
            appMemoryMb = Debug.getPss() / 1024,
            freeMemoryMb = memory.availMem / (1024 * 1024),
            temperature = DeviceProfile.temperature(),
            screen = DeviceProfile.screenDescription(this),
            safeMode = guard.safeMode,
            overlayAllowed = overlayAllowed(),
            bootSeconds = SystemClock.elapsedRealtime() / 1000,
            freeStorageMb = stats.freeStorageMb(),
            network = link.type,
            ip = link.ip,
            wifiRssi = link.rssi,
            wifiMbps = link.mbps,
            wifiMhz = link.mhz,
            rxRate = load.rxRate,
            txRate = load.txRate,
            rxTotal = load.rxTotal,
            txTotal = load.txTotal,
            appRx = load.appRx,
            appTx = load.appTx,
            cpuPercent = load.cpuPercent,
            appCpuPercent = load.appCpuPercent,
            cpuMhz = stats.cpuMhz(),
        )
    }

    private fun rememberCrashes() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                guard.starting()
                File(filesDir, CRASH_FILE).writeText(tr.nobet.tv.core.Mask.text(Log.getStackTraceString(error)).take(8000))
            }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun keystoreKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build(),
            )
        }.generateKey()
    }

    private companion object {
        private const val HEALTH_MS = 10 * 60_000L
        const val KEY_ALIAS = "nobet-camera"
        const val CRASH_FILE = "last-crash.txt"
    }
}
