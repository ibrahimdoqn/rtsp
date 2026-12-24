package tr.nobet.tv.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import io.ktor.server.engine.EmbeddedServer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import tr.nobet.tv.R
import tr.nobet.tv.web.AdminServer

/** Yönetim sunucusunu ön planda tutar. */
class AdminService : Service() {

    private var serverJob: Job? = null
    private var bootJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        foreground()
        val app = application as NobetApp
        running = this
        val server = AdminServer(app.adminContext())
        serverJob = app.scope.launch {
            var first = true
            app.store.config.map { it.settings.port }.distinctUntilChanged().collectLatest { port ->
                // Port değişikliğinin yanıtı eski bağlantıdan gidebilsin.
                if (!first) delay(1_500)
                first = false
                var engine: EmbeddedServer<*, *>? = null
                try {
                    while (engine == null) {
                        engine = runCatching {
                            server.create(port).also {
                                it.start(wait = false)
                                it.engine.resolvedConnectors()
                            }
                        }.onFailure {
                            app.log.add("Sunucu $port portunda açılamadı: ${it.message}")
                            delay(5_000)
                        }.getOrNull()
                    }
                    app.log.add("Yönetim sayfası $port portunda")
                    kotlinx.coroutines.awaitCancellation()
                } finally {
                    engine?.stop(200, 1_000)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.getBooleanExtra(EXTRA_BOOT, false) == true) openAfterBoot()
        return START_STICKY
    }

    /** Açılışta başlatıcı sonradan öne geçebilir; birkaç kez denenir. */
    private fun openAfterBoot() {
        val app = application as NobetApp
        bootJob?.cancel()
        bootJob = app.scope.launch {
            if (!app.store.config.first().settings.autostart) return@launch
            for (wait in longArrayOf(0, 15_000, 30_000)) {
                delay(wait)
                if (!app.board.tv.value.foreground) {
                    app.log.add("Açılış: TV ekranı açılıyor")
                    app.openWall()
                }
            }
        }
    }

    private fun cancelBootRetries() {
        bootJob?.cancel()
    }

    private fun foreground() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW),
        )
        val notification = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.service_running))
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notification)
        }
    }

    override fun onDestroy() {
        running = null
        serverJob?.cancel()
        bootJob?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "admin"
        private const val EXTRA_BOOT = "boot"
        private var running: AdminService? = null

        /** Kullanıcı ekrandan bilerek çıktı: açılış denemeleri onu geri getirmesin. */
        fun userLeft() {
            running?.cancelBootRetries()
        }

        fun start(context: Context, boot: Boolean = false) {
            context.startForegroundService(Intent(context, AdminService::class.java).putExtra(EXTRA_BOOT, boot))
        }
    }
}
