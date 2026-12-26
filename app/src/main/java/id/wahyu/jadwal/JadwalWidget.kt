package id.wahyu.jadwal

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.text.Html
import android.text.TextUtils
import android.app.ActivityManager
import android.app.AlarmManager
import android.os.BatteryManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.media.AudioAttributes
import android.widget.Toast
import android.os.Build
import android.os.StatFs
import android.os.SystemClock
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import java.util.Calendar
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.LocalDate

const val AWAL = "26/12 Presentasi Sholat Jenazah & Fardhu\n26/12 Presentasi kegiatan Kemuhammadiyahan"

const val TELP = "087775600462"

class JadwalWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        val data = context.getSharedPreferences("w", 0)
        when (intent.action) {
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
            "tasbih", "ulang" -> {
                val n = if (intent.action == "ulang") 0 else data.getInt("tasbih", 0) + 1
                data.edit().putInt("tasbih", n).apply()
                // Hanya perbarui teks tasbih supaya ketukan terasa cepat
                val v = RemoteViews(context.packageName, R.layout.widget)
                v.setTextViewText(R.id.tasbih, teksTasbih(n))
                val m = AppWidgetManager.getInstance(context)
                m.partiallyUpdateAppWidget(m.getAppWidgetIds(ComponentName(context, JadwalWidget::class.java)), v)
                selesaiTasbih(n)?.let {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    @Suppress("DEPRECATION")
                    context.getSystemService(Vibrator::class.java).vibrate(
                        VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE),
                        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
                }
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
        val koreksi = context.getSharedPreferences("w", 0).getInt("hijri", 0).toLong()
        val h = HijrahDate.from(LocalDate.now().plusDays(koreksi))
        v.setTextViewText(R.id.judul, "${hari[day - 1]}, ${now.get(Calendar.DAY_OF_MONTH)} ${bulan[now.get(Calendar.MONTH)]} ${now.get(Calendar.YEAR)}\n${h.get(ChronoField.DAY_OF_MONTH)} ${hb[h.get(ChronoField.MONTH_OF_YEAR) - 1]} ${h.get(ChronoField.YEAR)} H")
        val sapa = when (menit / 60) { in 4..10 -> "pagi"; in 11..14 -> "siang"; in 15..17 -> "sore"; else -> "malam" }
        v.setTextViewText(R.id.salam, "Selamat $sapa, Pak Wahyu")

        val nama = arrayOf("Subuh", "Dhuha", "Dzuhur", "Ashar", "Maghrib", "Isya")
        val simpanan = context.getSharedPreferences("w", 0).getString("online", "").orEmpty()
        val (waktu, resmi) = pilihWaktu(simpanan, LocalDate.now().toString(), sholat(now))
        val s = waktu.copyOf(6)
        UnduhJob.pasang(context)
        var n = s.indexOfFirst { it > menit }
        val target: Int
        if (n < 0) {
            n = 0
            val hitungBesok = sholat((now.clone() as Calendar).apply { add(Calendar.DATE, 1) })
            target = pilihWaktu(simpanan, LocalDate.now().plusDays(1).toString(), hitungBesok).first[0] + 1440
        } else target = s[n]
        val sisa = (target - menit) * 60000L - now.get(Calendar.SECOND) * 1000L
        v.setChronometerCountDown(R.id.hitung, true)
        v.setChronometer(R.id.hitung, SystemClock.elapsedRealtime() + sisa, "Menuju ${nama[n]}  %s", true)
        intArrayOf(R.id.p0, R.id.p1, R.id.p2, R.id.p3, R.id.p4, R.id.p5).forEachIndexed { i, id ->
            v.setTextViewText(id, "${nama[i]}\n%02d.%02d".format(s[i] / 60, s[i] % 60))
            v.setTextColor(id, if (i == n) 0xFFFCD34D.toInt() else 0xFFAFC6E8.toInt())
        }

        // Imsak 10 menit sebelum Subuh. Sekitar pergantian bulan Hijriah, ingatkan cek ikhbar rukyat
        val imsak = waktu[6]
        val awalBulan = h.get(ChronoField.DAY_OF_MONTH).let { it >= 29 || it == 1 }
        v.setTextViewText(R.id.imsak, "Imsak %02d.%02d".format(imsak / 60, imsak % 60) +
            (if (resmi) "  •  Kemenag" else "  •  hitungan sendiri") +
            if (awalBulan) "\nAwal bulan Hijriah: cek ikhbar LF PBNU" else "")

        fun m(t: String) = t.substring(0, 2).toInt() * 60 + t.substring(3).toInt()
        val berkas = context.getSharedPreferences("w", 0).getString("jadwal", null)
        val jadwal = berkas?.let { bacaJadwal(it) } ?: JADWAL
        val list = jadwal[day].orEmpty()
        // Semua kuliah hari ini selesai: tampilkan jadwal besok
        val besok = list.isNotEmpty() && list.all { menit >= m(it.selesai) }
        val hariBesok = day % 7 + 1
        val tampilList = if (besok) jadwal[hariBesok].orEmpty() else list
        val judulJadwal = if (besok) "JADWAL BESOK (${hari[hariBesok - 1].uppercase()})" else "JADWAL HARI INI"
        val isi = if (tampilList.isEmpty()) "Tidak ada jadwal" else tampilList.joinToString("<br>") {
            val teks = "${it.mulai}&nbsp;&nbsp;${TextUtils.htmlEncode(it.nama)}"
            if (!besok && menit >= m(it.selesai)) "<font color='#94A3B8'>✓ $teks</font>"
            else if (!besok && menit >= m(it.mulai)) "<font color='#5EEAD4'><b>▶ $teks</b></font>"
            else "• $teks"
        }
        v.setTextViewText(R.id.jadwal, Html.fromHtml("<font color='#7DD3FC'><b>$judulJadwal</b></font><br>$isi", Html.FROM_HTML_MODE_LEGACY))
        val pref = context.getSharedPreferences("w", 0)
        val aktif = catatanAktif(pref.getString("note", AWAL).orEmpty(), LocalDate.now())
        val note = TextUtils.htmlEncode(aktif.ifEmpty { "Tidak ada catatan" }).replace("\n", "<br>")
        v.setTextViewText(R.id.catatan, Html.fromHtml("<font color='#FCA5A5'><b>DEADLINE &amp; CATATAN</b></font><br>$note", Html.FROM_HTML_MODE_LEGACY))
        val latar = intArrayOf(R.drawable.bg0, R.drawable.bg1, R.drawable.bg2)
        v.setInt(R.id.root, "setBackgroundResource", latar[pref.getInt("bg", 1)])

        val puasa = (1L..14L).map { LocalDate.now().plusDays(it) }.first {
            val x = HijrahDate.from(it.plusDays(koreksi))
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
        v.setOnClickPendingIntent(R.id.clock, pi)
        val jeda = (menitBerikut(menit, target, list) - menit) * 60000L - now.get(Calendar.SECOND) * 1000L
        val alarm = context.getSystemService(AlarmManager::class.java)
        val kapan = System.currentTimeMillis() + jeda + 1000
        if (Build.VERSION.SDK_INT < 31 || alarm.canScheduleExactAlarms())
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC, kapan, pi)
        else alarm.setAndAllowWhileIdle(AlarmManager.RTC, kapan, pi)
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
            val tampilan = if (isi.isEmpty()) "-" else if (label == "KEY") "••••••" else isi
            v.setTextViewText(kotak[n], "$label\n$tampilan")
            val salin = Intent(context, SalinActivity::class.java).setData(android.net.Uri.parse("salin:$label")).putExtra("label", label)
            v.setOnClickPendingIntent(kotak[n], PendingIntent.getActivity(context, 2 + n, salin,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        }
        v.setTextViewText(R.id.tasbih, teksTasbih(data.getInt("tasbih", 0)))
        v.setOnClickPendingIntent(R.id.tasbih, aksi(40, Intent(context, JadwalWidget::class.java).setAction("tasbih")))
        v.setOnClickPendingIntent(R.id.ulang, aksi(41, Intent(context, JadwalWidget::class.java).setAction("ulang")))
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
