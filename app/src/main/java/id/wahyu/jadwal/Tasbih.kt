package id.wahyu.jadwal

private val DZIKIR = arrayOf("Subhanallah", "Alhamdulillah", "Allahu Akbar")
val NAMA_MODE_TASBIH = arrayOf("33-33-33", "Istighfar 100x", "Bebas", "Jalalah 100x")

// Hitungan disimpan terpisah per mode, jadi ganti mode tidak menghapus hitungan
fun kunciTasbih(mode: Int): String = if (mode == 0) "tasbih" else "tasbih_$mode"

// Reset harian: saat ganti hari, total hari sebelumnya dicatat lalu hitungan kembali 0.
// Mengembalikan total yang baru dicatat, atau 0 kalau tidak ada.
fun cekHariTasbih(pref: android.content.SharedPreferences): Int {
    val hariIni = java.time.LocalDate.now().toString()
    val tercatat = pref.getString("tasbih_tgl", null)
    if (tercatat == hariIni) return 0
    val edit = pref.edit().putString("tasbih_tgl", hariIni)
    var total = 0
    // Pemakaian pertama setelah pembaruan: hitungan lama dibiarkan
    if (tercatat != null) {
        for (mode in NAMA_MODE_TASBIH.indices) {
            total += pref.getInt(kunciTasbih(mode), 0)
            edit.remove(kunciTasbih(mode)).remove("tasbih_undo_$mode")
        }
        if (total > 0) edit.putInt("tasbih_total_lalu", total).putString("tasbih_tgl_lalu", tercatat)
    }
    edit.apply()
    return total
}

fun teksTasbih(n: Int, mode: Int = 0): String = when (mode) {
    1 -> "Istighfar  ${n % 100}/100\nTotal $n"
    2 -> "Dzikir Bebas\nTotal $n"
    3 -> "لَا إِلٰهَ إِلَّا اللّٰهُ\nJalalah  ${n % 100}/100  •  Total $n"
    else -> "${DZIKIR[n / 33 % 3]}  ${n % 33}/33\nTotal $n"
}

fun selesaiTasbih(n: Int, mode: Int = 0): String? = when (mode) {
    1 -> if (n > 0 && n % 100 == 0) "Istighfar 100x selesai" else null
    2 -> null
    3 -> if (n > 0 && n % 100 == 0) "Dzikir Jalalah 100x selesai" else null
    else -> if (n > 0 && n % 33 == 0) "${DZIKIR[(n / 33 - 1) % 3]} 33x selesai" else null
}
