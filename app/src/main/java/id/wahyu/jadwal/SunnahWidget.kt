package id.wahyu.jadwal

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

// Format tiap baris: teks | sumber
const val HADITS = "Pada hari Jumat ada satu waktu; doa hamba yang bertepatan dengannya akan dikabulkan. | HR. Bukhari 935\nBacalah Ayat Kursi ketika hendak tidur, engkau akan dijaga sampai pagi. | HR. Bukhari 2311\nSesungguhnya amal itu tergantung niatnya. | HR. Bukhari 1\nSebaik-baik kalian adalah yang belajar Al-Qur'an dan mengajarkannya. | HR. Bukhari 5027\nSiapa menempuh jalan untuk mencari ilmu, Allah mudahkan baginya jalan ke surga. | HR. Muslim 2699"

val SUNNAH = listOf("2 rakaat sebelum Subuh (Muslim 725)", "Dhuha 2 rakaat (Muslim 720)", "Rawatib 12 rakaat (Muslim 728)",
    "Istighfar 100x (Muslim 2702)", "Witir penutup malam (Bukhari 998)", "Ayat Kursi sebelum tidur (Bukhari 2311)")

class SunnahWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        val d = context.getSharedPreferences("w", 0)
        val a = intent.action.orEmpty()
        if (a == "prev" || a == "next") d.edit().putInt("h", d.getInt("h", 0) + if (a == "next") 1 else -1).apply()
        else if (a.startsWith("cek")) {
            val key = "${LocalDate.now()}-$a"
            d.edit().putBoolean(key, !d.getBoolean(key, false)).apply()
        } else return super.onReceive(context, intent)
        val m = AppWidgetManager.getInstance(context)
        JadwalWidget().onUpdate(context, m, m.getAppWidgetIds(ComponentName(context, JadwalWidget::class.java)))
    }

    fun isi(context: Context, v: RemoteViews) {
        val d = context.getSharedPreferences("w", 0)
        fun klik(id: Int, kode: Int, aksi: String) = v.setOnClickPendingIntent(id, PendingIntent.getBroadcast(context, kode,
            Intent(context, SunnahWidget::class.java).setAction(aksi), PendingIntent.FLAG_IMMUTABLE))

        val list = d.getString("hadits", HADITS).orEmpty().lines().filter { it.isNotBlank() }.ifEmpty { HADITS.lines() }
        val n = d.getInt("h", 0).mod(list.size)
        val bagian = list[n].split("|")
        v.setTextViewText(R.id.hadits, "\"${bagian[0].trim()}\"\n${bagian.getOrElse(1) { "" }.trim()}  •  ${n + 1}/${list.size}")
        klik(R.id.prev, 10, "prev")
        klik(R.id.next, 11, "next")

        var selesai = 0
        intArrayOf(R.id.s0, R.id.s1, R.id.s2, R.id.s3, R.id.s4, R.id.s5).forEachIndexed { i, id ->
            val ok = d.getBoolean("${LocalDate.now()}-cek$i", false)
            if (ok) selesai++
            v.setTextViewText(id, "${if (ok) "✓" else "◇"}  ${SUNNAH[i]}")
            v.setTextColor(id, if (ok) 0xFF5EEAD4.toInt() else 0xFFFFFFFF.toInt())
            klik(id, 20 + i, "cek$i")
        }
        v.setTextViewText(R.id.judulcek, "Sunnah hari ini  •  $selesai dari 6 selesai")

        val hari = arrayOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        val bulan = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        val puasa = (1L..200L).mapNotNull { off ->
            val t = LocalDate.now().plusDays(off)
            val h = HijrahDate.from(t)
            val tgl = h.get(ChronoField.DAY_OF_MONTH)
            val bln = h.get(ChronoField.MONTH_OF_YEAR)
            val sk = t.dayOfWeek.value == 1 || t.dayOfWeek.value == 4
            val bidh = tgl in 13..15
            val nh = hari[t.dayOfWeek.value - 1]
            if (bln == 9 || (bln == 10 && tgl == 1) || (bln == 12 && tgl in 10..13) || !(sk || bidh)) null
            else (if (sk && bidh) "$nh + Ayyamul Bidh $tgl*" else if (bidh) "Ayyamul Bidh $tgl*" else "Puasa $nh") to
                "$nh, ${t.dayOfMonth} ${bulan[t.monthValue - 1]}"
        }.take(9)
        v.setTextViewText(R.id.pnama, puasa.joinToString("\n") { it.first })
        v.setTextViewText(R.id.ptgl, puasa.joinToString("\n") { it.second })
    }
}
