package tr.nobet.tv.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Kutu açılınca (ve Android arayüzü yeniden başlayınca) ekranı açar. Uygulama güncellenince
 * yalnızca yönetim sayfası geri gelir; ekran kendiliğinden öne gelmez.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            (context.applicationContext as NobetApp).log.add(
                if (intent.action == Intent.ACTION_BOOT_COMPLETED) "Kutu açılışı bildirimi alındı" else "Uygulama güncellendi",
            )
            AdminService.start(context, boot = intent.action == Intent.ACTION_BOOT_COMPLETED)
        }
    }
}

