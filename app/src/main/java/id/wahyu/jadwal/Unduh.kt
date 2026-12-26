package id.wahyu.jadwal

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import kotlin.concurrent.thread

// Sumber: api.myquran.com (layanan komunitas, mengambil data Bimas Islam Kemenag)
private const val API = "https://api.myquran.com/v2/sholat"

private fun ambil(alamat: String): JSONObject {
    val c = URL(alamat).openConnection() as HttpURLConnection
    c.connectTimeout = 10000
    c.readTimeout = 10000
    try {
        return JSONObject(c.inputStream.bufferedReader().use { it.readText() })
    } finally {
        c.disconnect()
    }
}

// Unduh jadwal Kota Malang 31 hari ke depan. Gagal = lempar error, simpanan lama tidak diubah.
fun unduhJadwal(context: Context): Int {
    val kota = ambil("$API/kota/semua").getJSONArray("data")
    val id = (0 until kota.length()).map { kota.getJSONObject(it) }
        .first { it.getString("lokasi").trim().equals("KOTA MALANG", true) }.getString("id")
    val nama = arrayOf("subuh", "dhuha", "dzuhur", "ashar", "maghrib", "isya", "imsak")
    val hariIni = LocalDate.now()
    val baris = (0L..30L).map { n ->
        val t = hariIni.plusDays(n)
        val j = ambil("$API/jadwal/$id/${t.year}/${t.monthValue}/${t.dayOfMonth}")
            .getJSONObject("data").getJSONObject("jadwal")
        "$t|" + nama.joinToString("|") { j.optString(it) }
    }
    context.getSharedPreferences("w", 0).edit().putString("online", baris.joinToString("\n")).apply()
    return baris.size
}

fun segarkanWidget(context: Context) {
    val m = AppWidgetManager.getInstance(context)
    JadwalWidget().onUpdate(context, m, m.getAppWidgetIds(ComponentName(context, JadwalWidget::class.java)))
}

// Berjalan tiap 12 jam saat ada internet. Mengunduh hanya bila simpanan tinggal kurang dari 7 hari.
class UnduhJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        thread {
            val batas = LocalDate.now().plusDays(7).toString()
            val simpanan = getSharedPreferences("w", 0).getString("online", "").orEmpty()
            if (simpanan.lines().none { it.startsWith("$batas|") }) {
                try {
                    unduhJadwal(this)
                    segarkanWidget(this)
                } catch (e: Exception) {
                    // Tetap pakai hitungan sendiri, dicoba lagi pada putaran berikutnya
                }
            }
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters) = false

    companion object {
        fun pasang(context: Context) {
            val s = context.getSystemService(JobScheduler::class.java)
            if (s.getPendingJob(1) != null) return
            s.schedule(JobInfo.Builder(1, ComponentName(context, UnduhJob::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(12 * 60 * 60 * 1000L).build())
        }
    }
}
