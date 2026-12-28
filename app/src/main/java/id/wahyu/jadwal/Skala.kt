package id.wahyu.jadwal

import android.content.SharedPreferences

// Pilihan ukuran widget (persen). Layout widget_sNNN.xml dibuat oleh tools/buat_layout.py
val PILIHAN_SKALA = intArrayOf(100, 110, 120, 130, 140)

fun skalaWidget(pref: SharedPreferences): Int =
    pref.getInt("skala", 100).takeIf { it in PILIHAN_SKALA } ?: 100

fun layoutWidget(pref: SharedPreferences): Int = when (skalaWidget(pref)) {
    110 -> R.layout.widget_s110
    120 -> R.layout.widget_s120
    130 -> R.layout.widget_s130
    140 -> R.layout.widget_s140
    else -> R.layout.widget
}
