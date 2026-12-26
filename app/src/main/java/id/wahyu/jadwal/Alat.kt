package id.wahyu.jadwal

import java.time.LocalDate
import kotlin.math.abs

// Buang baris bertanggal yang sudah lewat. Dikenali: dd/mm, dd/mm/yyyy, yyyy-mm-dd di awal baris.
// Tanpa tahun, dipakai tahun yang paling dekat dengan hari ini.
fun catatanAktif(note: String, hariIni: LocalDate): String = note.lines().filter { baris ->
    val tanggal = tanggalBaris(baris, hariIni)
    tanggal == null || !tanggal.isBefore(hariIni)
}.joinToString("\n").trim()

private fun tanggalBaris(baris: String, hariIni: LocalDate): LocalDate? {
    fun buat(y: Int, m: String, d: String) = runCatching { LocalDate.of(y, m.toInt(), d.toInt()) }.getOrNull()
    Regex("""^\s*(\d{4})-(\d{1,2})-(\d{1,2})(?!\d)""").find(baris)?.destructured?.let { (y, m, d) ->
        return buat(y.toInt(), m, d)
    }
    val (d, m, y) = Regex("""^\s*(\d{1,2})/(\d{1,2})(?:/(\d{4}))?(?![\d/])""").find(baris)?.destructured
        ?: return null
    if (y.isNotEmpty()) return buat(y.toInt(), m, d)
    return (-1..1).mapNotNull { buat(hariIni.year + it, m, d) }
        .minByOrNull { abs(it.toEpochDay() - hariIni.toEpochDay()) }
}

// Isi tugas.txt: "2026-12-31|Nama tugas". Baris kosong dan baris # dilewati.
fun bacaTugas(teks: String): String = teks.removePrefix("\uFEFF").lines().map { it.trim() }
    .filter { it.isNotEmpty() && !it.startsWith("#") }
    .joinToString("\n") { baris ->
        val c = Regex("""^(\d{4})-(\d{2})-(\d{2})\s*\|\s*(.*)$""").find(baris)
        if (c == null) baris else c.destructured.let { (y, m, d, nama) -> "$d/$m/$y $nama" }
    }

// Isi jadwal.txt: "Hari|07.50-09.30|Nama". Baris yang formatnya salah dilewati.
fun bacaJadwal(teks: String): Map<Int, List<Kuliah>> {
    val hari = listOf("minggu", "senin", "selasa", "rabu", "kamis", "jumat", "sabtu")
    val pola = Regex("""^(\p{L}+)\s*\|\s*(\d{1,2})[.:](\d{2})\s*-\s*(\d{1,2})[.:](\d{2})\s*\|\s*(.+)$""")
    return teks.removePrefix("\uFEFF").lines().mapNotNull { baris ->
        val c = pola.find(baris.trim()) ?: return@mapNotNull null
        val (nh, j1, m1, j2, m2, nama) = c.destructured
        val h = hari.indexOf(nh.lowercase())
        val sah = j1.toInt() < 24 && j2.toInt() < 24 && m1.toInt() < 60 && m2.toInt() < 60
        if (h < 0 || !sah) null
        else (h + 1) to Kuliah("${j1.padStart(2, '0')}.$m1", "${j2.padStart(2, '0')}.$m2", nama.trim())
    }.groupBy({ it.first }, { it.second }).mapValues { e -> e.value.sortedBy { it.mulai } }
}

// Menit berikutnya saat tampilan harus berubah: waktu sholat, mulai/selesai kuliah, atau ganti hari
fun menitBerikut(menit: Int, sholat: Int, kuliah: List<Kuliah>): Int {
    fun m(t: String) = t.substring(0, 2).toInt() * 60 + t.substring(3).toInt()
    val batas = kuliah.flatMap { listOf(m(it.mulai), m(it.selesai)) } + sholat + 1440
    return batas.filter { it > menit }.min()
}
