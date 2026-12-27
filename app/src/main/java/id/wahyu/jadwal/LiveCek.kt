package id.wahyu.jadwal

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class ChannelLive(val nama: String, val handle: String, val url: String, val platform: String = "yt")

val DAFTAR_CHANNEL_LIVE = listOf(
    ChannelLive("Masjid Besar Gondanglegi", "@masjidbesargondanglegi6031", "https://www.youtube.com/@masjidbesargondanglegi6031/live", "yt"),
    ChannelLive("Muhammad Ali Rahbini", "@muhammadalirahbiniofficial", "https://www.youtube.com/@muhammadalirahbiniofficial/live", "yt"),
    ChannelLive("Rihabuna", "@rihabuna2586", "https://www.youtube.com/@rihabuna2586/live", "yt"),
    ChannelLive("Prihantowhy", "@prihantowhy", "https://www.youtube.com/@prihantowhy/live", "yt"),
    ChannelLive("MAJ Malang", "@majmalang", "https://www.youtube.com/@majmalang/live", "yt"),
    ChannelLive("Ust. Halimah (TikTok)", "@ustadzahhalimahfans.id", "https://www.tiktok.com/@ustadzahhalimahfans.id/live", "tt")
)

fun formatChannelLive(list: List<ChannelLive>): String =
    list.joinToString("\n") { "${it.nama}|${it.url}" }

fun bacaChannelLive(teks: String): List<ChannelLive> = teks.removePrefix("\uFEFF").lines()
    .map { it.trim() }
    .filter { it.isNotEmpty() && !it.startsWith("#") }
    .mapNotNull { baris ->
        val p = baris.split("|", limit = 2).map { it.trim() }
        val rawUrl = if (p.size >= 2) p[1] else p[0]
        if (rawUrl.isEmpty()) return@mapNotNull null
        var url = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) rawUrl else "https://$rawUrl"
        val isTt = url.contains("tiktok.com", ignoreCase = true)
        val bersih = url.substringBefore("?").trimEnd('/')
        if (bersih.contains("youtube.com/@", ignoreCase = true) && !bersih.endsWith("/live") && !bersih.endsWith("/streams")) {
            url = "$bersih/live"
        } else if (isTt && bersih.contains("tiktok.com/@", ignoreCase = true) && !bersih.endsWith("/live")) {
            url = "$bersih/live"
        }
        val handle = Regex("""(@[\w.\-]+)""").find(url)?.groupValues?.getOrNull(1).orEmpty()
        val nama = if (p.size >= 2 && p[0].isNotEmpty()) p[0] else handle.removePrefix("@").ifEmpty { url }
        ChannelLive(nama, handle, url, if (isTt) "tt" else "yt")
    }

fun daftarChannelAktif(context: Context): List<ChannelLive> {
    val raw = context.getSharedPreferences("w", 0).getString("live_channels", null)
    if (raw.isNullOrBlank()) return DAFTAR_CHANNEL_LIVE
    return bacaChannelLive(raw).ifEmpty { DAFTAR_CHANNEL_LIVE }
}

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

private fun notifLive(context: Context, nama: String, url: String, notifId: Int) {
    val izin = Build.VERSION.SDK_INT < 33 ||
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    if (!izin) return
    val nm = context.getSystemService(NotificationManager::class.java)
    val ch = "live_kajian"
    if (nm.getNotificationChannel(ch) == null) {
        nm.createNotificationChannel(NotificationChannel(ch, "Siaran Live Kajian", NotificationManager.IMPORTANCE_HIGH))
    }
    val bukaLive = PendingIntent.getActivity(
        context, notifId,
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notif = Notification.Builder(context, ch)
        .setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle("🔴 LIVE: $nama")
        .setContentText("Ketuk untuk langsung membuka siaran live")
        .setContentIntent(bukaLive)
        .setAutoCancel(true)
        .build()
    nm.notify(notifId, notif)
}

// Cek semua channel YouTube/TikTok; simpan hasil "Nama|URL" per baris di SharedPreferences("w").
// Kirim notifikasi sekali saat channel baru berubah dari tidak live -> sedang live.
fun cekSemuaLiveYoutube(context: Context): Boolean {
    val hasil = daftarChannelAktif(context).mapNotNull { cekSatuChannelLive(it) }
    val teksBaru = hasil.joinToString("\n") { "${it.first}|${it.second}" }
    val pref = context.getSharedPreferences("w", 0)
    val teksLama = pref.getString("yt_live", "").orEmpty()
    val sudahNotif = pref.getString("yt_live_notified", "").orEmpty()
        .lines().filter { it.isNotBlank() }.toSet()

    val namaAktif = hasil.map { it.first }.toSet()
    hasil.forEachIndexed { idx, (nama, url) ->
        if (nama !in sudahNotif) {
            notifLive(context, nama, url, 900 + idx)
        }
    }
    pref.edit().putString("yt_live_notified", namaAktif.joinToString("\n")).apply()

    if (teksBaru != teksLama) {
        pref.edit().putString("yt_live", teksBaru).apply()
        return true
    }
    return false
}

// Berjalan berkala saat ada internet saja (hemat baterai & tanpa polling saat offline)
class LiveJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        val pref = getSharedPreferences("w", 0)
        if (!pref.getBoolean("live_aktif", true)) {
            jobFinished(params, false)
            return false
        }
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

        fun pasang(context: Context, paksaUlang: Boolean = false) {
            val pref = context.getSharedPreferences("w", 0)
            val s = context.getSystemService(JobScheduler::class.java)
            if (!pref.getBoolean("live_aktif", true)) {
                s.cancel(JOB_ID)
                return
            }
            if (!paksaUlang && s.getPendingJob(JOB_ID) != null) return
            val intervalMnt = pref.getInt("live_interval", 15).coerceAtLeast(15)
            s.schedule(
                JobInfo.Builder(JOB_ID, ComponentName(context, LiveJob::class.java))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(intervalMnt * 60 * 1000L)
                    .build()
            )
        }

        fun batal(context: Context) {
            context.getSystemService(JobScheduler::class.java).cancel(JOB_ID)
        }
    }
}
