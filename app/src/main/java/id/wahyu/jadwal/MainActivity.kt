package id.wahyu.jadwal

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.ImageDecoder
import android.widget.Toast
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout

class MainActivity : Activity() {
    private lateinit var isi: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pref = getSharedPreferences("w", 0)
        isi = EditText(this).apply { setText(pref.getString("note", AWAL)); minLines = 6 }
        val tombol = Button(this).apply { text = "Simpan & pasang widget" }
        val nama = arrayOf("Bening", "Sedang", "Pekat")
        var level = pref.getInt("bg", 1)
        val pilih = Button(this).apply { text = "Transparansi: ${nama[level]}" }
        pilih.setOnClickListener { level = (level + 1) % 3; pilih.text = "Transparansi: ${nama[level]}" }
        var koreksi = pref.getInt("hijri", 0)
        fun teksKoreksi() = "Koreksi Hijriah: ${if (koreksi > 0) "+$koreksi" else "$koreksi"} hari"
        val hijri = Button(this).apply { text = teksKoreksi() }
        hijri.setOnClickListener { koreksi = if (koreksi >= 1) -1 else koreksi + 1; hijri.text = teksKoreksi() }
        val kolom = arrayOf("NIM", "KEY", "PRODI", "TELP").map { label ->
            EditText(this).apply { hint = label; setText(pref.getString(label, if (label == "TELP") TELP else "")) }
        }
        val had = EditText(this).apply { setText(pref.getString("kutipan", HADITS)); maxLines = 6 }
        setContentView(android.widget.ScrollView(this).apply { addView(LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL; setPadding(32, 64, 32, 32)
            kolom.forEach { addView(it) }
            addView(isi); addView(pilih); addView(hijri)
            addView(Button(this@MainActivity).apply {
                text = "Pilih foto"
                setOnClickListener {
                    startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 1)
                }
            })
            addView(tombol)
            addView(Button(this@MainActivity).apply {
                text = "Unduh jadwal sholat Kemenag"
                setOnClickListener { unduhSekarang(this) }
            })
            arrayOf("Impor jadwal (.txt)" to 2, "Impor tugas (.txt)" to 3).forEach { (judul, kode) ->
                addView(Button(this@MainActivity).apply {
                    text = judul
                    setOnClickListener {
                        startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("*/*"), kode)
                    }
                })
            }
            addView(had)
            addView(Button(this@MainActivity).apply {
                text = "Simpan kutipan"
                setOnClickListener {
                    pref.edit().putString("kutipan", had.text.toString()).apply()
                    val m = AppWidgetManager.getInstance(this@MainActivity)
                    JadwalWidget().onUpdate(this@MainActivity, m,
                        m.getAppWidgetIds(ComponentName(this@MainActivity, JadwalWidget::class.java)))
                }
            })
        }) })
        tombol.setOnClickListener {
            pref.edit().putString("note", isi.text.toString()).putInt("bg", level).putInt("hijri", koreksi)
                .also { e -> kolom.forEach { e.putString(it.hint.toString(), it.text.toString().trim()) } }.apply()
            val m = AppWidgetManager.getInstance(this)
            val c = ComponentName(this, JadwalWidget::class.java)
            val ids = m.getAppWidgetIds(c)
            if (ids.isEmpty()) m.requestPinAppWidget(c, null, null)
            else JadwalWidget().onUpdate(this, m, ids)
            Toast.makeText(this, "Tersimpan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val uri = data?.data ?: return
        if (resultCode != RESULT_OK) return
        if (requestCode == 2 || requestCode == 3) return impor(requestCode, uri)
        if (requestCode != 1) return
        try {
            val asli = ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { d, _, _ ->
                d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
            val sisi = minOf(asli.width, asli.height)
            val hasil = Bitmap.createBitmap(220, 220, Bitmap.Config.ARGB_8888)
            val c = Canvas(hasil)
            val cat = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            c.drawCircle(110f, 110f, 106f, cat)
            cat.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            val x = (asli.width - sisi) / 2
            val y = (asli.height - sisi) / 2
            c.drawBitmap(asli, Rect(x, y, x + sisi, y + sisi), Rect(0, 0, 220, 220), cat)
            cat.xfermode = null
            cat.style = Paint.Style.STROKE
            cat.strokeWidth = 6f
            cat.color = 0xFF5EEAD4.toInt()
            c.drawCircle(110f, 110f, 106f, cat)
            openFileOutput("foto.png", MODE_PRIVATE).use { hasil.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val m = AppWidgetManager.getInstance(this)
            JadwalWidget().onUpdate(this, m, m.getAppWidgetIds(ComponentName(this, JadwalWidget::class.java)))
            Toast.makeText(this, "Foto tersimpan", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Foto gagal dibaca", Toast.LENGTH_SHORT).show()
        }
    }

    private fun unduhSekarang(b: Button) {
        b.isEnabled = false
        Toast.makeText(this, "Mengunduh jadwal...", Toast.LENGTH_SHORT).show()
        kotlin.concurrent.thread {
            val pesan = try {
                "${unduhJadwal(applicationContext)} hari diunduh"
            } catch (e: Exception) {
                "Gagal: ${e.javaClass.simpleName} ${e.message.orEmpty().take(80)}"
            }
            runOnUiThread {
                b.isEnabled = true
                segarkanWidget(this)
                Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun impor(kode: Int, uri: android.net.Uri) {
        val teks = try {
            contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Toast.makeText(this, "File gagal dibaca", Toast.LENGTH_SHORT).show()
            return
        }
        val pref = getSharedPreferences("w", 0)
        val pesan: String
        if (kode == 2) {
            val jumlah = bacaJadwal(teks).values.sumOf { it.size }
            if (jumlah == 0) {
                Toast.makeText(this, "Tidak ada jadwal yang terbaca, jadwal lama tetap dipakai", Toast.LENGTH_LONG).show()
                return
            }
            pref.edit().putString("jadwal", teks).apply()
            pesan = "$jumlah jadwal diimpor"
        } else {
            val tugas = bacaTugas(teks)
            // Cegah salah pilih file jadwal
            if (tugas.isEmpty() || bacaJadwal(teks).isNotEmpty()) {
                Toast.makeText(this, "Bukan file tugas, catatan lama tetap dipakai", Toast.LENGTH_LONG).show()
                return
            }
            pref.edit().putString("note", tugas).apply()
            isi.setText(tugas)
            pesan = "${tugas.lines().size} tugas diimpor"
        }
        val m = AppWidgetManager.getInstance(this)
        JadwalWidget().onUpdate(this, m, m.getAppWidgetIds(ComponentName(this, JadwalWidget::class.java)))
        Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
    }
}
