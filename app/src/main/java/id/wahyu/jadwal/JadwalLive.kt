package id.wahyu.jadwal

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

// Channel masjid hanya dicek di sekitar waktu sholat (sebelum, saat, dan sesudahnya).
// Angka = menit relatif terhadap waktu sholat. Jarak dibuat >= 10 menit karena saat HP
// tidur (Doze) Android membatasi alarm kira-kira 1x per 9 menit.
private val TITIK_CEK = intArrayOf(-10, 0, 10, 25, 40, 60)
// Subuh, Dzuhur, Ashar, Maghrib, Isya (Dhuha dilewati)
private val SHOLAT_DICEK = intArrayOf(0, 2, 3, 4, 5)

private const val REQ_LIVE = 778
const val JOB_LIVE_SHOLAT = 3

class JadwalLiveReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pref = context.getSharedPreferences("w", 0)
        pref.edit().putLong("live_slot_terakhir", intent.getLongExtra("slot", 0L)).apply()
        if (pref.getBoolean("live_aktif", true)) cekSekarang(context)
        jadwalkan(context)
    }

    // Pengecekan dijalankan sebagai job karena waktu hidup BroadcastReceiver terlalu pendek
    private fun cekSekarang(context: Context) {
        val s = context.getSystemService(JobScheduler::class.java)
        fun dasar() = JobInfo.Builder(JOB_LIVE_SHOLAT, ComponentName(context, LiveJob::class.java))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
        if (Build.VERSION.SDK_INT >= 31 &&
            s.schedule(dasar().setExpedited(true).build()) == JobScheduler.RESULT_SUCCESS) return
        s.schedule(dasar().setOverrideDeadline(0).build())
    }

    companion object {
        private fun pending(context: Context, slot: Long) = PendingIntent.getBroadcast(
            context, REQ_LIVE, Intent(context, JadwalLiveReceiver::class.java).putExtra("slot", slot),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun jadwalkan(context: Context) {
            val pref = context.getSharedPreferences("w", 0)
            if (!pref.getBoolean("live_aktif", true) || daftarChannelAktif(context).none { it.masjid }) {
                batalkan(context)
                return
            }
            val kota = kotaAktif(pref)
            val simpanan = pref.getString("online", "").orEmpty()
            // Slot yang baru saja lewat tapi belum dijalankan tidak boleh tergeser oleh update widget
            val batas = maxOf(pref.getLong("live_slot_terakhir", 0L), System.currentTimeMillis() - 5 * 60000L)
            val calon = mutableListOf<Long>()
            for (offset in 0..1) {
                val hari = Calendar.getInstance().apply { add(Calendar.DATE, offset) }
                val tanggal = "%04d-%02d-%02d".format(
                    java.util.Locale.US,
                    hari.get(Calendar.YEAR), hari.get(Calendar.MONTH) + 1, hari.get(Calendar.DAY_OF_MONTH)
                )
                val waktu = pilihWaktu(simpanan, tanggal, sholat(hari, kota.lat, kota.lon, kota.tz)).first
                for (i in SHOLAT_DICEK) for (geser in TITIK_CEK) {
                    val c = (hari.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                        add(Calendar.MINUTE, waktu[i] + geser)
                    }
                    if (c.timeInMillis > batas) calon.add(c.timeInMillis)
                }
            }
            val berikut = calon.minOrNull() ?: return
            val am = context.getSystemService(AlarmManager::class.java)
            val pi = pending(context, berikut)
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, berikut, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, berikut, pi)
        }

        fun batalkan(context: Context) {
            context.getSystemService(AlarmManager::class.java).cancel(pending(context, 0L))
            context.getSystemService(JobScheduler::class.java).cancel(JOB_LIVE_SHOLAT)
        }
    }
}
