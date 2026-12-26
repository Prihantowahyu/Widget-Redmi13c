package id.wahyu.jadwal

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import android.graphics.BitmapFactory
import android.text.Html
import android.text.TextUtils
import android.app.ActivityManager
import android.app.AlarmManager
import android.os.BatteryManager
import android.os.StatFs
import android.os.SystemClock
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import java.util.Calendar
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.LocalDate

const val AWAL = "26/12 Presentasi Sholat Jenazah & Fardhu\n26/12 Presentasi kegiatan Kemuhammadiyahan\nSelasa: Mengajar XI TKJ 3 + Imam Dzuhur"

const val TELP = "087775600462"

class JadwalWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        val data = context.getSharedPreferences("w", 0)
        when (intent.action) {
            "salin" -> {
                val label = intent.getStringExtra("label") ?: return
                val isi = data.getString(label, if (label == "TELP") TELP else "").orEmpty()
                if (isi.isEmpty()) {
                    Toast.makeText(context, "Isi dulu $label di aplikasi", Toast.LENGTH_SHORT).show()
                    return
                }
                context.getSystemService(ClipboardManager::class.java)
                    .setPrimaryClip(ClipData.newPlainText(label, isi))
                Toast.makeText(context, "$label disalin", Toast.LENGTH_SHORT).show()
            }
            "profil" -> {
                data.edit().putBoolean("tampil", !data.getBoolean("tampil", true)).apply()
                val m = AppWidgetManager.getInstance(context)
                onUpdate(context, m, m.getAppWidgetIds(ComponentName(context, JadwalWidget::class.java)))
            }
            "tab0", "tab1", "tab2" -> {
                data.edit().putInt("tab", intent.action!!.last().digitToInt()).apply()
                val m = AppWidgetManager.getInstance(context)
                onUpdate(context, m, m.getAppWidgetIds(ComponentName(context, JadwalWidget::class.java)))
            }
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val now = Calendar.getInstance()
        val day = now.get(Calendar.DAY_OF_WEEK)
        val menit = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val hari = arrayOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
        val bulan = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        val hb = arrayOf("Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir", "Jumadil Awal", "Jumadil Akhir", "Rajab", "Syaban", "Ramadhan", "Syawal", "Dzulqadah", "Dzulhijjah")
        val v = RemoteViews(context.packageName, R.layout.widget)
        val foto = BitmapFactory.decodeFile(java.io.File(context.filesDir, "foto.png").path)
        if (foto != null) {
            v.setImageViewBitmap(R.id.foto, foto)
            v.setViewVisibility(R.id.foto, View.VISIBLE)
        }
        val h = HijrahDate.now()
        v.setTextViewText(R.id.judul, "${hari[day - 1]}, ${now.get(Calendar.DAY_OF_MONTH)} ${bulan[now.get(Calendar.MONTH)]} ${now.get(Calendar.YEAR)} • ${h.get(ChronoField.DAY_OF_MONTH)} ${hb[h.get(ChronoField.MONTH_OF_YEAR) - 1]} ${h.get(ChronoField.YEAR)} H")
        val sapa = when (menit / 60) { in 4..10 -> "pagi"; in 11..14 -> "siang"; in 15..17 -> "sore"; else -> "malam" }
        v.setTextViewText(R.id.salam, "Selamat $sapa, Pak Wahyu")

        val nama = arrayOf("Subuh", "Dhuha", "Dzuhur", "Ashar", "Maghrib", "Isya")
        val s = sholat(now)
        var n = s.indexOfFirst { it > menit }
        val target: Int
        if (n < 0) {
            n = 0
            target = sholat((now.clone() as Calendar).apply { add(Calendar.DATE, 1) })[0] + 1440
        } else target = s[n]
        val sisa = (target - menit) * 60000L - now.get(Calendar.SECOND) * 1000L
        v.setChronometerCountDown(R.id.hitung, true)
        v.setChronometer(R.id.hitung, SystemClock.elapsedRealtime() + sisa, "Menuju ${nama[n]}  %s", true)
        intArrayOf(R.id.p0, R.id.p1, R.id.p2, R.id.p3, R.id.p4, R.id.p5).forEachIndexed { i, id ->
            v.setTextViewText(id, "${nama[i]}\n%02d.%02d".format(s[i] / 60, s[i] % 60))
            v.setTextColor(id, if (i == n) 0xFFFCD34D.toInt() else 0xFFAFC6E8.toInt())
        }

        fun m(t: String) = t.substring(0, 2).toInt() * 60 + t.substring(3).toInt()
        val list = JADWAL[day].orEmpty()
        val isi = if (list.isEmpty()) "Tidak ada kuliah" else list.joinToString("<br>") {
            val teks = "${it.mulai}&nbsp;&nbsp;${TextUtils.htmlEncode(it.nama)}"
            if (menit >= m(it.selesai)) "<font color='#94A3B8'>✓ $teks</font>"
            else if (menit >= m(it.mulai)) "<font color='#5EEAD4'><b>▶ $teks</b></font>"
            else "• $teks"
        }
        v.setTextViewText(R.id.jadwal, Html.fromHtml("<font color='#7DD3FC'><b>JADWAL HARI INI</b></font><br>$isi", Html.FROM_HTML_MODE_LEGACY))
        val pref = context.getSharedPreferences("w", 0)
        val note = TextUtils.htmlEncode(pref.getString("note", AWAL)).replace("\n", "<br>")
        v.setTextViewText(R.id.catatan, Html.fromHtml("<font color='#FCA5A5'><b>DEADLINE &amp; CATATAN</b></font><br>$note", Html.FROM_HTML_MODE_LEGACY))
        val latar = intArrayOf(R.drawable.bg0, R.drawable.bg1, R.drawable.bg2)
        v.setInt(R.id.root, "setBackgroundResource", latar[pref.getInt("bg", 1)])

        val puasa = (1L..14L).map { LocalDate.now().plusDays(it) }.first {
            val x = HijrahDate.from(it)
            val tgl = x.get(ChronoField.DAY_OF_MONTH)
            val bln = x.get(ChronoField.MONTH_OF_YEAR)
            val larangan = (bln == 12 && tgl in 10..13) || (bln == 10 && tgl == 1)
            bln != 9 && !larangan && (it.dayOfWeek.value == 1 || it.dayOfWeek.value == 4 || tgl in 13..15)
        }
        v.setTextViewText(R.id.puasa, "Puasa sunnah terdekat: ${hari[puasa.dayOfWeek.value % 7]}, ${puasa.dayOfMonth} ${bulan[puasa.monthValue - 1]}")

        val mem = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(mem)
        val disk = StatFs(context.filesDir.path)
        val nilai = intArrayOf(
            context.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY),
            (100 - mem.availMem * 100 / mem.totalMem).toInt(),
            (100 - disk.availableBytes * 100 / disk.totalBytes).toInt())
        val lab = arrayOf("Baterai", "RAM", "Memori")
        val tid = intArrayOf(R.id.t0, R.id.t1, R.id.t2)
        val bid = intArrayOf(R.id.b0, R.id.b1, R.id.b2)
        for (i in 0..2) {
            v.setTextViewText(tid[i], "${lab[i]} ${nilai[i]}%")
            v.setProgressBar(bid[i], 100, nilai[i], false)
        }

        val tap = Intent(context, JadwalWidget::class.java)
            .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,
                manager.getAppWidgetIds(ComponentName(context, JadwalWidget::class.java)))
        val pi = PendingIntent.getBroadcast(context, 0, tap, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        v.setOnClickPendingIntent(R.id.root, pi)
        context.getSystemService(AlarmManager::class.java)
            .setAndAllowWhileIdle(AlarmManager.RTC, System.currentTimeMillis() + sisa + 1000, pi)
        val data = context.getSharedPreferences("w", 0)
        val tampil = data.getBoolean("tampil", true)
        v.setTextViewText(R.id.profil, "PROFIL AKADEMIK  [ ${if (tampil) "SEMBUNYIKAN" else "TAMPILKAN"} ]")
        v.setViewVisibility(R.id.kotak, if (tampil) View.VISIBLE else View.GONE)
        v.setViewVisibility(R.id.k3, if (tampil) View.VISIBLE else View.GONE)
        fun aksi(kode: Int, i: Intent) = PendingIntent.getBroadcast(context, kode, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        v.setOnClickPendingIntent(R.id.profil, aksi(1, Intent(context, JadwalWidget::class.java).setAction("profil")))
        val kotak = intArrayOf(R.id.k0, R.id.k1, R.id.k2, R.id.k3)
        arrayOf("NIM", "KEY", "PRODI", "TELP").forEachIndexed { n, label ->
            val isi = data.getString(label, if (label == "TELP") TELP else "").orEmpty()
            v.setTextViewText(kotak[n], "$label\n${isi.ifEmpty { "-" }}")
            val salin = Intent(context, JadwalWidget::class.java).setAction("salin").putExtra("label", label)
            v.setOnClickPendingIntent(kotak[n], aksi(2 + n, salin))
        }
        SunnahWidget().isi(context, v)
        val aktifTab = data.getInt("tab", 0)
        val halaman = intArrayOf(R.id.page0, R.id.page1, R.id.page2)
        intArrayOf(R.id.tab0, R.id.tab1, R.id.tab2).forEachIndexed { i, id ->
            v.setViewVisibility(halaman[i], if (i == aktifTab) View.VISIBLE else View.GONE)
            v.setTextColor(id, if (i == aktifTab) 0xFFFCD34D.toInt() else 0xFF94A3B8.toInt())
            v.setOnClickPendingIntent(id, aksi(30 + i, Intent(context, JadwalWidget::class.java).setAction("tab$i")))
        }
        ids.forEach { manager.updateAppWidget(it, v) }
    }
}
