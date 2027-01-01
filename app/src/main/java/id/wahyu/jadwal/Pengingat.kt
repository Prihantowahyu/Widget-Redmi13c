package id.wahyu.jadwal

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

class PengingatReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val judul = intent.getStringExtra("judul").orEmpty()
        val pesan = intent.getStringExtra("pesan").orEmpty()
        val notifId = intent.getIntExtra("notif_id", 100)
        val waktu = intent.getLongExtra("waktu", 0L)
        if (waktu > 0L) context.getSharedPreferences("w", 0).edit().putLong("ingat_terakhir", waktu).apply()
        if (judul.isNotEmpty() && punyaIzinNotifikasi(context)) {
            val nm = context.getSystemService(NotificationManager::class.java)
            buatChannel(nm)
            val bukaApp = PendingIntent.getActivity(
                context, if (notifId >= 500 && notifId < 510) notifId else 0, Intent(context, if (notifId >= 500 && notifId < 510) DoaActivity::class.java else MainActivity::class.java).putExtra("waktu", notifId - 500).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
                .setContentTitle(judul)
                .setContentText(pesan)
                .setStyle(Notification.BigTextStyle().bigText(pesan))
                .setContentIntent(bukaApp)
                .setAutoCancel(true)
                .build()
            nm.notify(notifId, notif)
        }
        // Jadwalkan pengingat berikutnya setelah yang sekarang muncul
        jadwalkan(context)
    }

    companion object {
        private const val CHANNEL_ID = "pengingat"
        private const val REQ_CODE = 777

        private fun punyaIzinNotifikasi(context: Context): Boolean =
            Build.VERSION.SDK_INT < 33 ||
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        private fun buatChannel(nm: NotificationManager) {
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Pengingat Jadwal & Sholat", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }
        }

        private data class Acara(val waktuMillis: Long, val notifId: Int, val judul: String, val pesan: String)

        fun jadwalkan(context: Context) {
            val pref = context.getSharedPreferences("w", 0)
            val ingatSholat = pref.getBoolean("ingat_sholat", false)
            val ingatJadwal = pref.getBoolean("ingat_jadwal", false)
            val ingatDeadline = pref.getBoolean("ingat_deadline", false)
            val ingatDoa = pref.getBoolean("ingat_doa", true)
            if (!ingatSholat && !ingatJadwal && !ingatDeadline && !ingatDoa) {
                batalkan(context)
                return
            }

            // Acara yang baru lewat tapi alarmnya belum sempat jalan tidak boleh tergeser
            val batas = maxOf(pref.getLong("ingat_terakhir", 0L), System.currentTimeMillis() - 5 * 60000L)
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val calon = mutableListOf<Acara>()
            val kota = kotaAktif(pref)
            val simpanan = pref.getString("online", "").orEmpty()
            val jadwalMap = pref.getString("jadwal", null)?.let { bacaJadwal(it) } ?: JADWAL
            val jadwalHarian = bacaJadwalHarian(pref.getString("jadwal_harian", "").orEmpty())
            val namaSholat = arrayOf("Subuh", "Dhuha", "Dzuhur", "Ashar", "Maghrib", "Isya")

            fun keMillis(tgl: LocalDate, menitDariNol: Int): Long {
                val c = Calendar.getInstance().apply {
                    set(tgl.year, tgl.monthValue - 1, tgl.dayOfMonth, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.MINUTE, menitDariNol)
                }
                return c.timeInMillis
            }

            for (offset in 0L..1L) {
                val tgl = today.plusDays(offset)
                val cal = Calendar.getInstance().apply {
                    set(tgl.year, tgl.monthValue - 1, tgl.dayOfMonth, 12, 0, 0)
                }

                if (ingatSholat) {
                    val (waktu, _) = pilihWaktu(simpanan, tgl.toString(), sholat(cal, kota.lat, kota.lon, kota.tz))
                    // Indeks 0,2,3,4,5 = Subuh, Dzuhur, Ashar, Maghrib, Isya (skip Dhuha)
                    intArrayOf(0, 2, 3, 4, 5).forEach { i ->
                        val tAcara = keMillis(tgl, waktu[i] - 10)
                        if (tAcara > batas) {
                            val jamStr = "%02d.%02d".format(waktu[i] / 60, waktu[i] % 60)
                            calon.add(
                                Acara(tAcara, 200 + i, "10 menit menuju ${namaSholat[i]}", "Waktu ${namaSholat[i]} (${kota.nama}) pukul $jamStr")
                            )
                        }
                    }
                }

                if (ingatDoa) {
                    val (waktuDoa, _) = pilihWaktu(simpanan, tgl.toString(), sholat(cal, kota.lat, kota.lon, kota.tz))
                    listOf(
                        Triple(0, "Setelah Subuh", "Doa Galau dan Susah, Perlindungan dari Bencana"),
                        Triple(2, "Setelah Dzuhur", "Doa Terhindar dari Kezaliman"),
                        Triple(4, "Setelah Maghrib", "Doa Selamat Dunia Akhirat, Selamat dan Tolak Bala"),
                        Triple(5, "Setelah Isya", "Doa Keselamatan Anak Keturunan")
                    ).forEach { (i, kapan, isi) ->
                        val tAcara = keMillis(tgl, waktuDoa[i] + 20)
                        if (tAcara > batas) calon.add(Acara(tAcara, 500 + i, "Waktunya baca doa ($kapan)", isi))
                    }
                }

                if (ingatJadwal) {
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    gabungJadwalTanggal(jadwalMap, jadwalHarian, tgl, dow).forEachIndexed { idx, k ->
                        val mMulai = menitJam(k.mulai)
                        if (mMulai >= 0) {
                            val tAcara = keMillis(tgl, mMulai - 15)
                            if (tAcara > batas) {
                                calon.add(
                                    Acara(tAcara, 300 + idx, "15 menit lagi: ${k.nama}", "Mulai pukul ${k.mulai} - ${k.selesai}")
                                )
                            }
                        }
                    }
                }

                if (ingatDeadline) {
                    val besok = tgl.plusDays(1)
                    val tugasBesok = pref.getString("note", AWAL).orEmpty().lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() && tanggalBarisPublik(it, today) == besok }
                    if (tugasBesok.isNotEmpty()) {
                        val tAcara = keMillis(tgl, 7 * 60)
                        if (tAcara > batas) {
                            calon.add(
                                Acara(tAcara, 400, "Pengingat Deadline Besok", tugasBesok.joinToString("\n"))
                            )
                        }
                    }
                }
            }

            // Semua acara di waktu yang sama digabung dalam satu alarm
            val waktuBerikut = calon.minOfOrNull { it.waktuMillis } ?: return
            val serentak = calon.filter { it.waktuMillis == waktuBerikut }
            val satu = serentak.singleOrNull()
            val i = Intent(context, PengingatReceiver::class.java)
                .putExtra("judul", satu?.judul ?: "${serentak.size} pengingat")
                .putExtra("pesan", satu?.pesan ?: serentak.joinToString("\n") { "${it.judul}: ${it.pesan}" })
                .putExtra("notif_id", serentak.first().notifId)
                .putExtra("waktu", waktuBerikut)
            val pi = PendingIntent.getBroadcast(
                context, REQ_CODE, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val am = context.getSystemService(AlarmManager::class.java)
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktuBerikut, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, waktuBerikut, pi)
        }

        fun batalkan(context: Context) {
            val pi = PendingIntent.getBroadcast(
                context, REQ_CODE, Intent(context, PengingatReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            context.getSystemService(AlarmManager::class.java).cancel(pi)
        }
    }
}
