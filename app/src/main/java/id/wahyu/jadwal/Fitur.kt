package id.wahyu.jadwal

import android.app.Activity
import android.app.ActivityManager
import android.app.AlarmManager
import android.app.AlertDialog
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.DocumentsContract
import android.provider.Settings
import android.widget.Toast
import java.time.LocalDate
import kotlin.concurrent.thread

const val REPO_DEFAULT = "Prihantowahyu/Widget-Redmi13c"
const val URL_ABSEN_DEFAULT = "https://script.google.com/macros/s/AKfycbx-Y7wBNNncEf9c9S4Za9CELbz6bDuh2s9O76l2KHM/dev"

// ---------- Catatan: gabungkan isian layar dengan perubahan dari widget ----------

// awal = isi saat layar dimuat, layar = isi kotak sekarang, tersimpan = isi simpanan sekarang
fun gabungCatatan(awal: String, layar: String, tersimpan: String): String {
    if (layar == awal) return tersimpan
    fun baris(s: String) = s.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val lama = baris(awal)
    val baru = baris(tersimpan)
    val dihapus = lama.filter { it !in baru }.toSet()
    val hasil = baris(layar).filter { it !in dihapus }
    val ditambah = baru.filter { it !in lama && it !in hasil }
    return (hasil + ditambah).joinToString("\n")
}

// ---------- Riwayat tugas selesai ----------

// Format tiap baris: yyyy-mm-dd|isi tugas (tanggal = saat ditandai selesai)
fun riwayatTugas(pref: SharedPreferences): List<String> =
    pref.getString("tugas_selesai", "").orEmpty().lines().filter { it.contains("|") }

fun catatSelesai(pref: SharedPreferences, tugas: List<String>, hariIni: LocalDate = LocalDate.now()) {
    val gabungan = (riwayatTugas(pref) + tugas.map { "$hariIni|$it" }).takeLast(200)
    pref.edit().putString("tugas_selesai", gabungan.joinToString("\n")).apply()
}

fun dialogRiwayatTugas(act: Activity, sesudahPulih: () -> Unit) {
    val pref = act.getSharedPreferences("w", 0)
    val daftar = riwayatTugas(pref).asReversed()
    if (daftar.isEmpty()) {
        Toast.makeText(act, "Belum ada tugas yang ditandai selesai", Toast.LENGTH_SHORT).show()
        return
    }
    val label = daftar.map { "✓ ${it.substringAfter("|")}\n   selesai ${it.substringBefore("|")}" }.toTypedArray()
    AlertDialog.Builder(act)
        .setTitle("Riwayat tugas (ketuk untuk kembalikan)")
        .setItems(label) { _, i ->
            val entri = daftar[i]
            val sisa = riwayatTugas(pref).toMutableList().apply { remove(entri) }
            val note = pref.getString("note", AWAL).orEmpty().trim()
            val tugas = entri.substringAfter("|")
            pref.edit()
                .putString("tugas_selesai", sisa.joinToString("\n"))
                .putString("note", if (note.isEmpty()) tugas else "$note\n$tugas")
                .apply()
            sesudahPulih()
            Toast.makeText(act, "Tugas dikembalikan", Toast.LENGTH_SHORT).show()
        }
        .setNegativeButton("Tutup", null)
        .show()
}

// ---------- Rekap 7 hari ----------

fun dialogRekap(act: Activity) {
    val app = act.applicationContext
    thread {
        val pref = app.getSharedPreferences("w", 0)
        val hariIni = LocalDate.now()
        val izin = punyaIzinPemakaian(app)
        val selesai = riwayatTugas(pref)
        var totalSunnah = 0
        var totalTasbih = 0
        var totalTugas = 0
        val baris = (6L downTo 0L).map { mundur ->
            val tgl = hariIni.minusDays(mundur)
            val sunnah = maxOf((0..5).count { pref.getBoolean("$tgl-cek$it", false) }, pref.getInt("riwayat_$tgl", 0))
            val tasbih = pref.getInt("tasbih_hari_$tgl", 0)
            val tugas = selesai.count { it.startsWith("$tgl|") }
            val terhitung = if (izin) runCatching { lamaLayar(app, tgl) / 60000L }.getOrDefault(0L) else 0L
            val menit = maxOf(terhitung, pref.getLong("pakai_$tgl", 0L))
            totalSunnah += sunnah
            totalTasbih += tasbih
            totalTugas += tugas
            val hp = if (menit > 0) "${menit / 60}j ${menit % 60}m" else "-"
            "${namaHariIndonesia(tgl)} ${tgl.dayOfMonth}/${tgl.monthValue}\n  Sunnah $sunnah/6 • Tasbih $tasbih • Tugas $tugas • HP $hp"
        }
        val ringkas = "Total: sunnah $totalSunnah/42 • tasbih $totalTasbih • tugas selesai $totalTugas"
        act.runOnUiThread {
            if (act.isFinishing || act.isDestroyed) return@runOnUiThread
            AlertDialog.Builder(act)
                .setTitle("Rekap 7 Hari")
                .setMessage(baris.joinToString("\n") + "\n\n" + ringkas)
                .setPositiveButton("Tutup", null)
                .show()
        }
    }
}

// ---------- Cek kesehatan aplikasi ----------

private class Periksa(val nama: String, val aman: Boolean?, val tujuan: List<Intent>)

private fun daftarPeriksa(c: Context): List<Periksa> {
    val paket = Uri.parse("package:${c.packageName}")
    val detail = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, paket)
    val notif = c.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    val alarm = Build.VERSION.SDK_INT < 31 || c.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    val baterai = c.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(c.packageName)
    val latar = !c.getSystemService(ActivityManager::class.java).isBackgroundRestricted
    val m = AppWidgetManager.getInstance(c)
    val widget = listOf(JadwalWidget::class.java, MiniWidget::class.java)
        .any { m.getAppWidgetIds(ComponentName(c, it)).isNotEmpty() }
    val autostart = Intent().setComponent(
        ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
    )
    return listOf(
        Periksa("Izin notifikasi", notif, listOf(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName))),
        Periksa("Alarm tepat waktu", alarm, listOf(Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM", paket), detail)),
        Periksa("Bebas penghemat baterai", baterai, listOf(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS), detail)),
        Periksa("Boleh berjalan di latar", latar, listOf(detail)),
        Periksa("Autostart (cek manual di Xiaomi)", null, listOf(autostart, detail)),
        Periksa("Akses penggunaan (lama pakai HP)", punyaIzinPemakaian(c), listOf(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))),
        Periksa("Ubah setelan sistem (layar menyala)", Settings.System.canWrite(c), listOf(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, paket))),
        Periksa("Pasang pembaruan", c.packageManager.canRequestPackageInstalls(), listOf(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, paket))),
        Periksa("Widget terpasang", widget, emptyList())
    )
}

fun dialogKesehatan(act: Activity) {
    val daftar = daftarPeriksa(act)
    val label = daftar.map {
        val tanda = when (it.aman) { true -> "✅"; false -> "⚠️"; null -> "❔" }
        "$tanda  ${it.nama}"
    }.toTypedArray()
    AlertDialog.Builder(act)
        .setTitle("Cek Kesehatan (ketuk untuk atur)")
        .setItems(label) { _, i ->
            val tujuan = daftar[i].tujuan
            if (tujuan.isEmpty()) {
                Toast.makeText(act, "Pasang widget lewat tombol Simpan", Toast.LENGTH_SHORT).show()
            } else if (tujuan.none { runCatching { act.startActivity(it) }.isSuccess }) {
                Toast.makeText(act, "Menu tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show()
            }
        }
        .setNegativeButton("Tutup", null)
        .show()
}

// ---------- Backup otomatis mingguan ----------

private const val AWALAN_BACKUP = "jadwalwidget-otomatis-"

// Menulis ke folder pilihan pengguna. KEY (password) sengaja tidak ikut.
fun backupOtomatis(context: Context, paksa: Boolean = false): Boolean {
    val pref = context.getSharedPreferences("w", 0)
    val folder = pref.getString("backup_folder", "").orEmpty()
    if (folder.isEmpty()) return false
    val hariIni = LocalDate.now()
    val terakhir = runCatching { LocalDate.parse(pref.getString("backup_tgl", "")) }.getOrNull()
    if (!paksa && terakhir != null && hariIni.isBefore(terakhir.plusDays(7))) return false
    return runCatching {
        val cr = context.contentResolver
        val pohon = Uri.parse(folder)
        val idPohon = DocumentsContract.getTreeDocumentId(pohon)
        val induk = DocumentsContract.buildDocumentUriUsingTree(pohon, idPohon)
        // Susun isi dulu supaya kegagalan tidak meninggalkan berkas kosong
        val json = buatBackupJson(context, sertakanKey = false)
        val baru = DocumentsContract.createDocument(cr, induk, "application/json", "$AWALAN_BACKUP$hariIni.json")
            ?: return false
        val tertulis = runCatching {
            cr.openOutputStream(baru)?.bufferedWriter()?.use { it.write(json); true } ?: false
        }.getOrDefault(false)
        if (!tertulis) {
            runCatching { DocumentsContract.deleteDocument(cr, baru) }
            return false
        }
        pref.edit().putString("backup_tgl", hariIni.toString()).apply()
        // Simpan 4 berkas terbaru saja
        val anak = DocumentsContract.buildChildDocumentsUriUsingTree(pohon, idPohon)
        val lama = mutableListOf<Pair<String, String>>()
        cr.query(
            anak,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
            null, null, null
        )?.use { k ->
            while (k.moveToNext()) {
                val nama = k.getString(1).orEmpty()
                if (nama.startsWith(AWALAN_BACKUP)) lama.add(nama to k.getString(0))
            }
        }
        lama.sortedByDescending { it.first }.drop(4).forEach { (_, id) ->
            runCatching { DocumentsContract.deleteDocument(cr, DocumentsContract.buildDocumentUriUsingTree(pohon, id)) }
        }
        true
    }.getOrDefault(false)
}
