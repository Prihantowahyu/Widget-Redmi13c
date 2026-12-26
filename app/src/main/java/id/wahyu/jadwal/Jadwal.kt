package id.wahyu.jadwal

import java.util.Calendar

// Ubah jadwal di sini. Format jam HH.mm
data class Kuliah(val mulai: String, val selesai: String, val nama: String)

val JADWAL = mapOf(
    Calendar.TUESDAY to listOf(Kuliah("12.10", "14.20", "Mengajar XI TKJ 3, jam 7-9 + Imam Dzuhur"), Kuliah("18.30", "21.00", "Sistem Operasi (3L)")),
    Calendar.WEDNESDAY to listOf(Kuliah("12.10", "14.20", "Mengajar XI TKJ 3, jam 7-9"), Kuliah("18.30", "21.00", "Kewirausahaan (5L)")),
    Calendar.THURSDAY to listOf(Kuliah("11.00", "14.20", "Mengajar XI TKJ 2, jam 5-9")),
    Calendar.FRIDAY to listOf(Kuliah("07.10", "10.50", "Mengajar XI TKJ 1, jam 1-6"), Kuliah("18.30", "20.10", "Kriptografi & Keamanan Informasi (3L)")),
    Calendar.SATURDAY to listOf(
        Kuliah("07.50", "09.30", "Ibadah-Akhlaq (3L)"),
        Kuliah("09.30", "11.10", "Manajemen Proyek (5L)"),
        Kuliah("13.00", "14.40", "Kemuhammadiyahan (5L)"),
        Kuliah("14.40", "16.20", "Pemodelan dan Simulasi (5L)"),
        Kuliah("16.20", "18.00", "Teori Bahasa Automata & Kompilasi (3L)")
    )
)

