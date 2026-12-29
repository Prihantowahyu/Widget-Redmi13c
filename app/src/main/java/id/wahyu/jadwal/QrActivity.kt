package id.wahyu.jadwal

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

// Kartu kontak melayang: nomor telepon dan QR WhatsApp
class QrActivity : Activity() {
    private val navy = 0xFF0B1F3A.toInt()
    private val emas = 0xFFFCD34D.toInt()

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()

    private fun kotak(radius: Int, vararg warna: Int) =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, if (warna.size > 1) warna else intArrayOf(warna[0], warna[0]))
            .apply { cornerRadius = dp(radius).toFloat() }

    private fun teks(isi: String, ukuran: Float, warna: Int, tebal: Boolean = false) = TextView(this).apply {
        text = isi
        textSize = ukuran
        setTextColor(warna)
        gravity = Gravity.CENTER
        if (tebal) typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
    }

    private fun tombol(isi: String, latar: Int, warna: Int, aksi: () -> Unit) =
        teks(isi, 15f, warna, true).apply {
            background = kotak(24, latar)
            minHeight = dp(48)
            setOnClickListener { aksi() }
        }

    // 087... atau +62... menjadi 62...
    private fun internasional(nomor: String): String {
        val angka = nomor.filter { it.isDigit() }
        return if (angka.startsWith("0")) "62" + angka.drop(1) else angka
    }

    private fun qr(isi: String, sisi: Int): Bitmap {
        val petunjuk = mapOf(EncodeHintType.MARGIN to 1, EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M)
        val m = QRCodeWriter().encode(isi, BarcodeFormat.QR_CODE, sisi, sisi, petunjuk)
        val piksel = IntArray(sisi * sisi) { if (m.get(it % sisi, it / sisi)) navy else Color.WHITE }
        return Bitmap.createBitmap(piksel, sisi, sisi, Bitmap.Config.ARGB_8888)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val nomor = getSharedPreferences("w", 0).getString("TELP", TELP).orEmpty()
        val wa = internasional(nomor)
        if (wa.isEmpty()) {
            Toast.makeText(this, "Isi dulu TELP di aplikasi", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = kotak(28, 0xFF123B66.toInt(), navy).apply { setStroke(dp(2), emas) }
            setPadding(dp(24), dp(24), dp(24), dp(20))
            isClickable = true
        }
        fun tambah(v: View, lebar: Int, tinggi: Int, atas: Int = 0) =
            kartu.addView(v, LinearLayout.LayoutParams(lebar, tinggi).apply { topMargin = dp(atas) })
        val penuh = LinearLayout.LayoutParams.MATCH_PARENT
        val pas = LinearLayout.LayoutParams.WRAP_CONTENT

        tambah(teks("Wahyu Prihanto", 20f, Color.WHITE, true), penuh, pas)
        tambah(teks(nomor, 28f, emas, true).apply { letterSpacing = 0.04f }, penuh, pas, 4)

        val bingkai = ImageView(this).apply {
            setImageBitmap(qr("https://wa.me/$wa", 720))
            background = kotak(20, Color.WHITE)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            contentDescription = "QR WhatsApp $nomor"
        }
        tambah(bingkai, dp(236), dp(236), 18)
        tambah(teks("Pindai untuk chat WhatsApp", 13f, 0xFFB6C7E0.toInt()), penuh, pas, 10)

        tambah(tombol("Chat WhatsApp", 0xFF25D366.toInt(), navy) {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$wa"))) }
                .onFailure { Toast.makeText(this, "Tidak ada aplikasi pembuka tautan", Toast.LENGTH_SHORT).show() }
            finish()
        }, penuh, pas, 18)
        tambah(tombol("Salin nomor", 0x33FFFFFF, Color.WHITE) {
            startActivity(Intent(this, SalinActivity::class.java).putExtra("label", "TELP"))
            finish()
        }, penuh, pas, 8)
        tambah(tombol("Tutup", Color.TRANSPARENT, 0xFFB6C7E0.toInt()) { finish() }, penuh, pas, 4)

        val wadah = FrameLayout(this).apply {
            setPadding(dp(16), dp(24), dp(16), dp(24))
            addView(kartu, FrameLayout.LayoutParams(dp(300), FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
            setOnClickListener { finish() }
        }
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(0xB3000000.toInt())
            addView(wadah)
        })
    }
}
