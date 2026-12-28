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
import android.text.Html
import android.os.Build
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class ChannelLive(val nama: String, val handle: String, val url: String, val platform: String = "yt") {
    val masjid get() = nama.contains("masjid", true) || handle.contains("masjid", true)
}

val DAFTAR_CHANNEL_LIVE = listOf(
    ChannelLive("Masjid Besar Gondanglegi", "@masjidbesargondanglegi6031", "https://www.youtube.com/@masjidbesargondanglegi6031/streams", "yt"),
    ChannelLive("Muhammad Ali Rahbini", "@muhammadalirahbiniofficial", "https://www.youtube.com/@muhammadalirahbiniofficial/streams", "yt"),
    ChannelLive("Rihabuna", "@rihabuna2586", "https://www.youtube.com/@rihabuna2586/streams", "yt"),
    ChannelLive("Prihantowhy", "@prihantowhy", "https://www.youtube.com/@prihantowhy/streams", "yt"),
    ChannelLive("MAJ Malang", "@majmalang", "https://www.youtube.com/@majmalang/streams", "yt"),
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
        if (Regex("""youtube\.com/@[^/]+$""", RegexOption.IGNORE_CASE).containsMatchIn(bersih)) {
            // /streams hanya ditambahkan bila belum ada akhiran; /live, /streams, dll. dibiarkan
            url = "$bersih/streams"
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

private fun ambilHtmlRingkas(alamat: String): Pair<Int, String> {
    val c = URL(alamat).openConnection() as HttpURLConnection
    c.instanceFollowRedirects = true
    c.connectTimeout = 10000
    c.readTimeout = 12000
    c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36")
    c.setRequestProperty("Accept-Language", "id-ID,id;q=0.9,en;q=0.8")
    return try {
        val code = c.responseCode
        if (code !in 200..299) code to ""
        else code to c.inputStream.bufferedReader().use { r ->
            val sb = StringBuilder()
            val buf = CharArray(8192)
            var total = 0
            while (total < 2_000_000) {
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

data class StatusChannelLive(val nama: String, val url: String, val status: String, val isLive: Boolean, val judul: String = "", val gagal: Boolean = false)

// Judul disimpan satu baris tanpa "|" karena "|" dipakai sebagai pemisah simpanan
private fun rapikanJudul(mentah: String): String =
    Html.fromHtml(mentah, Html.FROM_HTML_MODE_LEGACY).toString()
        .replace('|', '-').replace(Regex("""\s+"""), " ").trim()

private fun judulYoutube(html: String): String =
    Regex("""<meta (?:name="title"|property="og:title") content="([^"]*)"""")
        .find(html)?.groupValues?.get(1)?.let(::rapikanJudul).orEmpty()

private fun judulTiktok(html: String): String {
    val awal = html.indexOf("\"liveRoomInfo\"").coerceAtLeast(html.indexOf("\"liveRoom\""))
    if (awal < 0) return ""
    val m = Regex(""""title"\s*:\s*("(?:[^"\\]|\\.)*")""").find(html, awal) ?: return ""
    // JSONArray dipakai untuk menerjemahkan escape seperti \u0026
    return runCatching { rapikanJudul(JSONArray("[${m.groupValues[1]}]").getString(0)) }.getOrDefault("")
}

private fun barisLive(s: StatusChannelLive) = "${s.nama}|${s.url}|${s.judul}"

private fun periksaSatuChannel(ch: ChannelLive): StatusChannelLive {
    val (code, html) = runCatching { ambilHtmlRingkas(
            // Deteksi live YouTube hanya akurat di halaman /live; link yang disimpan tetap /streams
            if (ch.platform == "yt" && ch.url.substringBefore("?").endsWith("/streams")) ch.url.substringBefore("?").removeSuffix("/streams") + "/live" else ch.url
        ) }.getOrElse {
        return StatusChannelLive(ch.nama, ch.url, "Gagal koneksi (${it.javaClass.simpleName})", false, gagal = true)
    }
    if (code !in 200..299 || html.isEmpty()) {
        return StatusChannelLive(ch.nama, ch.url, "HTTP $code / kosong", false, gagal = true)
    }
    if (ch.platform == "tt") {
        val sedangLiveTt = html.contains("\"liveRoomInfo\"") &&
            Regex(""""status"\s*:\s*2\b""").containsMatchIn(html)
        if (sedangLiveTt) return StatusChannelLive(ch.nama, ch.url, "🔴 LIVE", true, judulTiktok(html))
        val adaVerif = html.contains("captcha", true) || !html.contains("\"liveRoomInfo\"")
        return StatusChannelLive(ch.nama, ch.url, if (adaVerif) "Tidak bisa dibaca / dibatasi TikTok" else "Offline", false)
    }
    val sedangLive = Regex(""""isLiveNow"\s*:\s*true""").containsMatchIn(html)
    if (!sedangLive) {
        val jadwal = html.contains("\"isUpcoming\":true")
        return StatusChannelLive(ch.nama, ch.url, if (jadwal) "Terjadwal (belum live)" else "Offline", false)
    }
    val canonical = Regex("""<link rel="canonical" href="(https://www\.youtube\.com/watch\?v=[^"]+)"""")
        .find(html)?.groupValues?.getOrNull(1)
    return StatusChannelLive(ch.nama, canonical ?: ch.url, "🔴 LIVE", true, judulYoutube(html))
}

// Semua channel dicek serentak supaya satu koneksi lambat tidak menahan yang lain
private fun periksaSemua(list: List<ChannelLive>): List<StatusChannelLive> {
    val hasil = arrayOfNulls<StatusChannelLive>(list.size)
    list.mapIndexed { i, ch -> thread { hasil[i] = periksaSatuChannel(ch) } }.forEach { it.join() }
    return hasil.filterNotNull()
}

// Diagnostik lengkap untuk tombol "Tes Cek Live Sekarang" di MainActivity
fun tesSemuaLiveYoutube(context: Context): List<StatusChannelLive> {
    val semua = periksaSemua(daftarChannelAktif(context))
    val live = semua.filter { it.isLive }
    val pref = context.getSharedPreferences("w", 0)
    val teksBaru = live.joinToString("\n", transform = ::barisLive)
    pref.edit()
        .putString("yt_live", teksBaru)
        .putString("yt_live_notified", live.joinToString("\n") { it.nama })
        .apply()
    live.forEachIndexed { idx, s -> notifLive(context, s.nama, s.url, s.judul, 900 + idx) }
    segarkanWidget(context)
    return semua
}

private fun notifLive(context: Context, nama: String, url: String, judul: String, notifId: Int) {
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
        .setContentText(judul.ifEmpty { "Ketuk untuk langsung membuka siaran live" })
        .setContentIntent(bukaLive)
        .setAutoCancel(true)
        .build()
    nm.notify(notifId, notif)
}

// Cek channel yang lolos saringan `perlu`; simpan hasil "Nama|URL|Judul" per baris di SharedPreferences("w").
// Channel yang tidak dicek atau gagal dicek mempertahankan status terakhirnya.
// Kirim notifikasi sekali saat channel baru berubah dari tidak live -> sedang live.
@Synchronized
fun cekSemuaLiveYoutube(context: Context, perlu: (ChannelLive, Boolean) -> Boolean = { _, _ -> true }): Boolean {
    val pref = context.getSharedPreferences("w", 0)
    val teksLama = pref.getString("yt_live", "").orEmpty()
    val lama = teksLama.lines().filter { it.isNotBlank() }.associateBy { it.substringBefore("|") }
    val sudahNotif = pref.getString("yt_live_notified", "").orEmpty()
        .lines().filter { it.isNotBlank() }.toSet()

    val daftar = daftarChannelAktif(context)
    val hasil = periksaSemua(daftar.filter { perlu(it, it.nama in lama) }).associateBy { it.nama }

    val baris = mutableListOf<String>()
    daftar.forEachIndexed { i, ch ->
        val s = hasil[ch.nama]
        if (s == null || s.gagal) {
            lama[ch.nama]?.let { baris.add(it) }
        } else if (s.isLive) {
            baris.add(barisLive(s))
            if (s.nama !in sudahNotif) notifLive(context, s.nama, s.url, s.judul, 900 + i)
        }
    }
    val teksBaru = baris.joinToString("\n")
    pref.edit()
        .putString("yt_live", teksBaru)
        .putString("yt_live_notified", baris.joinToString("\n") { it.substringBefore("|") })
        .apply()
    return teksBaru != teksLama
}

// Berjalan berkala saat ada internet saja (hemat baterai & tanpa polling saat offline)
class LiveJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        val pref = getSharedPreferences("w", 0)
        if (params.jobId == JOB_SEGARKAN) {
            thread {
                if (pref.getBoolean("live_aktif", true)) runCatching { cekSemuaLiveYoutube(this) }
                runCatching { cekPostinganBlog(this) }
                segarkanWidget(this)
                jobFinished(params, false)
            }
            return true
        }
        if (!pref.getBoolean("live_aktif", true)) {
            jobFinished(params, false)
            return false
        }
        thread {
            val dariSholat = params.jobId == JOB_LIVE_SHOLAT
            val berubah = runCatching {
                cekSemuaLiveYoutube(this) { ch, sedangLive ->
                    // Alarm sholat: channel masjid saja. Berkala: channel lain, plus masjid
                    // yang masih tercatat live supaya tanda LIVE hilang setelah siaran selesai.
                    if (dariSholat) ch.masjid else !ch.masjid || sedangLive
                }
            }.getOrDefault(false)
            if (berubah) segarkanWidget(this)
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters) = false

    companion object {
        private const val JOB_ID = 2
        private const val JOB_SEGARKAN = 4

        // Dipanggil dari tombol segarkan di widget
        fun segarkanSekarang(context: Context) {
            val s = context.getSystemService(JobScheduler::class.java)
            fun dasar() = JobInfo.Builder(JOB_SEGARKAN, ComponentName(context, LiveJob::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            if (Build.VERSION.SDK_INT >= 31 &&
                s.schedule(dasar().setExpedited(true).build()) == JobScheduler.RESULT_SUCCESS) return
            s.schedule(dasar().setOverrideDeadline(0).build())
        }

        fun pasang(context: Context, paksaUlang: Boolean = false) {
            JadwalLiveReceiver.jadwalkan(context)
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
            JadwalLiveReceiver.batalkan(context)
        }
    }
}
