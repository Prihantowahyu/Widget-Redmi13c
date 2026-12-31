package id.wahyu.jadwal

import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Suppress("DEPRECATION")
fun punyaIzinPemakaian(context: Context): Boolean =
    context.getSystemService(AppOpsManager::class.java).checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
    ) == AppOpsManager.MODE_ALLOWED

// Total waktu layar menyala pada satu tanggal (milidetik)
fun lamaLayar(context: Context, tanggal: LocalDate): Long {
    val zona = ZoneId.systemDefault()
    val awal = tanggal.atStartOfDay(zona).toInstant().toEpochMilli()
    val sekarang = minOf(System.currentTimeMillis(), tanggal.plusDays(1).atStartOfDay(zona).toInstant().toEpochMilli())
    val events = context.getSystemService(UsageStatsManager::class.java)
        .queryEvents(awal - 12 * 3600_000L, sekarang) ?: return 0L
    val e = UsageEvents.Event()
    var nyalaSejak = -1L
    var total = 0L
    while (events.hasNextEvent()) {
        events.getNextEvent(e)
        when (e.eventType) {
            UsageEvents.Event.SCREEN_INTERACTIVE -> nyalaSejak = e.timeStamp
            UsageEvents.Event.SCREEN_NON_INTERACTIVE, UsageEvents.Event.DEVICE_SHUTDOWN -> if (nyalaSejak >= 0) {
                total += (e.timeStamp - maxOf(nyalaSejak, awal)).coerceAtLeast(0L)
                nyalaSejak = -1L
            }
        }
    }
    if (nyalaSejak >= 0) total += sekarang - maxOf(nyalaSejak, awal)
    return total
}

// Alarm widget tidak boleh melewati 00:00 supaya hitungan hari baru langsung tampil
fun batasiTengahMalam(kapan: Long): Long = minOf(
    kapan,
    LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 1000
)

// Pilihan batas harian dalam jam; 0 = tanpa pengingat
val PILIHAN_BATAS_HP = intArrayOf(0, 3, 4, 5, 6, 8)

fun batasHp(pref: SharedPreferences): Int =
    pref.getInt("batas_hp", 6).takeIf { it in PILIHAN_BATAS_HP } ?: 6

// Antrean tunggal supaya perhitungan tidak membebani thread utama
val antreanPemakaian: ExecutorService = Executors.newSingleThreadExecutor()

// Hanya membaca hasil hitungan terakhir; hitungan baru dikerjakan perbaruiLamaPakai
fun teksLamaPakai(context: Context): String {
    if (!punyaIzinPemakaian(context)) return "📱 Lama pakai HP: izinkan di ⚙"
    val pref = context.getSharedPreferences("w", 0)
    val menit = pref.getLong("pakai_${LocalDate.now()}", -1L)
    if (menit < 0) return "📱 Lama pakai HP: menghitung…"
    val batas = batasHp(pref) * 60L
    val lama = "📱 HP hari ini ${menit / 60} j ${menit % 60} m"
    val sayang = if (pref.getBoolean("mode_istri", false)) ", sayang 💗" else " 😊"
    if (batas == 0L) return lama
    return when {
        menit >= batas -> "$lama\nJaga mata dan badan ya$sayang"
        menit >= batas / 2 -> "$lama\nIstirahatkan mata sebentar ya 😊"
        else -> "$lama 🌿"
    }
}

// Hitung ulang di latar; `sesudah` dipanggil hanya bila angkanya berubah
fun perbaruiLamaPakai(context: Context, sesudah: () -> Unit) {
    val app = context.applicationContext
    antreanPemakaian.execute {
        runCatching {
            if (!punyaIzinPemakaian(app)) return@runCatching
            val hariIni = LocalDate.now()
            val menit = lamaLayar(app, hariIni) / 60000L
            val pref = app.getSharedPreferences("w", 0)
            val lama = pref.getLong("pakai_$hariIni", -1L)
            if (menit != lama) pref.edit().putLong("pakai_$hariIni", menit).apply()
            val batas = batasHp(pref) * 60L
            val sayang = if (pref.getBoolean("mode_istri", false)) ", sayang 💗" else " 😊"
            if (batas > 0 && menit >= batas) ingatkanBatas(app, pref, sayang)
            if (menit != lama) sesudah()
        }
    }
}

// Notifikasi lembut, cukup sekali sehari
private fun ingatkanBatas(context: Context, pref: SharedPreferences, sayang: String) {
    val hariIni = LocalDate.now().toString()
    if (pref.getString("batas_hp_tgl", "") == hariIni) return
    if (Build.VERSION.SDK_INT >= 33 &&
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) return
    val nm = context.getSystemService(NotificationManager::class.java)
    nm.createNotificationChannel(
        NotificationChannel("pemakaian", "Pengingat Istirahat HP", NotificationManager.IMPORTANCE_DEFAULT)
    )
    val pesan = "Hari ini sudah cukup lama bersama HP. Kalau sempat, istirahat sebentar, minum air, dan regangkan badan ya$sayang"
    nm.notify(
        700,
        Notification.Builder(context, "pemakaian")
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("Waktunya rehat sejenak 🌿")
            .setContentText(pesan)
            .setStyle(Notification.BigTextStyle().bigText(pesan))
            .setAutoCancel(true)
            .build()
    )
    pref.edit().putString("batas_hp_tgl", hariIni).apply()
}
