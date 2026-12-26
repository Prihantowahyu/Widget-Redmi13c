package id.wahyu.jadwal

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class ChannelLive(val nama: String, val handle: String, val url: String, val platform: String = "yt")

val DAFTAR_CHANNEL_LIVE = listOf(
    ChannelLive("Masjid Besar Gondanglegi", "@masjidbesargondanglegi6031", "https://www.youtube.com/@masjidbesargondanglegi6031/live", "yt"),
    ChannelLive("Muhammad Ali Rahbini", "@muhammadalirahbiniofficial", "https://www.youtube.com/@muhammadalirahbiniofficial/live", "yt"),
    ChannelLive("Rihabuna", "@rihabuna2586", "https://www.youtube.com/@rihabuna2586/live", "yt"),
    ChannelLive("Prihantowhy", "@prihantowhy", "https://www.youtube.com/@prihantowhy/live", "yt"),
    ChannelLive("Ust. Halimah (TikTok)", "@ustadzahhalimahfans.id", "https://www.tiktok.com/@ustadzahhalimahfans.id/live", "tt")
)

private fun ambilHtmlRingkas(alamat: String): String {
    val c = URL(alamat).openConnection() as HttpURLConnection
    c.instanceFollowRedirects = true
    c.connectTimeout = 8000
    c.readTimeout = 8000
    c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36")
    c.setRequestProperty("Accept-Language", "id-ID,id;q=0.9,en;q=0.8")
    return try {
        if (c.responseCode !in 200..299) ""
        else c.inputStream.bufferedReader().use { r ->
            val sb = StringBuilder()
            val buf = CharArray(8192)
            var total = 0
            while (total < 1_000_000) {
                val n = r.read(buf)
                if (n <= 0) break
                sb.append(buf, 0, n)
                total += n
            }
            sb.toString()
        }
    } finally {
        c.disconnect()
    }
}

private fun cekSatuChannelLive(ch: ChannelLive): Pair<String, String>? {
    val html = runCatching { ambilHtmlRingkas(ch.url) }.getOrDefault("")
    if (html.isEmpty()) return null
    if (ch.platform == "tt") {
        // Cek status live TikTok dari data JSON halaman /live (status 2 = sedang live).
        // Bila TikTok menampilkan halaman verifikasi/tanpa data room, kembalikan null dengan aman.
        val sedangLiveTt = html.contains("\"liveRoomInfo\"") &&
            Regex(""""status"\s*:\s*2\b""").containsMatchIn(html)
        return if (sedangLiveTt) ch.nama to ch.url else null
    }
    val sedangLive = html.contains("\"isLiveNow\":true")
    if (!sedangLive) return null
    val canonical = Regex("""<link rel="canonical" href="(https://www\.youtube\.com/watch\?v=[^"]+)"""")
        .find(html)?.groupValues?.getOrNull(1)
    return ch.nama to (canonical ?: ch.url)
}

// Cek semua channel YouTube; simpan hasil "Nama|URL" per baris di SharedPreferences("w"). Kosong jika tidak ada live.
fun cekSemuaLiveYoutube(context: Context): Boolean {
    val hasil = DAFTAR_CHANNEL_LIVE.mapNotNull { cekSatuChannelLive(it) }
    val teksBaru = hasil.joinToString("\n") { "${it.first}|${it.second}" }
    val pref = context.getSharedPreferences("w", 0)
    val teksLama = pref.getString("yt_live", "").orEmpty()
    if (teksBaru != teksLama) {
        pref.edit().putString("yt_live", teksBaru).apply()
        return true
    }
    return false
}

// Berjalan tiap 15 menit saat ada internet saja (hemat baterai & tanpa polling saat offline)
class LiveJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        thread {
            val berubah = runCatching { cekSemuaLiveYoutube(this) }.getOrDefault(false)
            if (berubah) segarkanWidget(this)
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters) = false

    companion object {
        private const val JOB_ID = 2

        fun pasang(context: Context) {
            val s = context.getSystemService(JobScheduler::class.java)
            if (s.getPendingJob(JOB_ID) != null) return
            s.schedule(
                JobInfo.Builder(JOB_ID, ComponentName(context, LiveJob::class.java))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(15 * 60 * 1000L)
                    .build()
            )
        }

        fun batal(context: Context) {
            context.getSystemService(JobScheduler::class.java).cancel(JOB_ID)
        }
    }
}
