package id.wahyu.jadwal

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import java.time.LocalDate

// Dialog ringan untuk mencoret/menghapus deadline yang sudah selesai langsung dari widget
class SelesaiTugasActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pref = getSharedPreferences("w", 0)
        val aktif = catatanAktif(pref.getString("note", AWAL).orEmpty(), LocalDate.now())
        val baris = aktif.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (baris.isEmpty()) {
            Toast.makeText(this, "Tidak ada catatan aktif", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val dipilih = BooleanArray(baris.size)
        AlertDialog.Builder(this)
            .setTitle("Tandai tugas selesai")
            .setMultiChoiceItems(baris.toTypedArray(), dipilih) { _, idx, isChecked ->
                dipilih[idx] = isChecked
            }
            .setPositiveButton("Tandai selesai") { _, _ ->
                val sisa = baris.filterIndexed { i, _ -> !dipilih[i] }
                val jumlahHapus = baris.size - sisa.size
                if (jumlahHapus > 0) {
                    catatSelesai(pref, baris.filterIndexed { i, _ -> dipilih[i] })
                    // Baris yang tanggalnya sudah lewat tidak ikut dibuang
                    val selesai = baris.filterIndexed { i, _ -> dipilih[i] }.toMutableList()
                    val semua = pref.getString("note", AWAL).orEmpty().lines()
                        .filterNot { selesai.remove(it.trim()) }
                    pref.edit().putString("note", semua.joinToString("\n").trim()).apply()
                    segarkanWidget(this)
                    PengingatReceiver.jadwalkan(this)
                    Toast.makeText(this, "$jumlahHapus tugas selesai, tersimpan di riwayat", Toast.LENGTH_SHORT).show()
                }
                finish()
            }
            .setNeutralButton("Edit") { _, _ ->
                startActivity(android.content.Intent(this, MainActivity::class.java))
                finish()
            }
            .setNegativeButton("Batal") { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .show()
    }
}
