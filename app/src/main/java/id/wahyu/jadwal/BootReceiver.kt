package id.wahyu.jadwal

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Menjadwalkan ulang alarm widget, pengingat, dan unduhan otomatis setelah HP selesai restart atau aplikasi di-update
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val aksi = intent.action
        if (aksi == Intent.ACTION_BOOT_COMPLETED || aksi == Intent.ACTION_MY_PACKAGE_REPLACED) {
            segarkanWidget(context)
            PengingatReceiver.jadwalkan(context)
            runCatching { UnduhJob.pasang(context) }
        }
    }
}
