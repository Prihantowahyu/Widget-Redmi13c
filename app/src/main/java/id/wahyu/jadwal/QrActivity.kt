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
    private val navy = 0xFF0D1117.toInt()
    private val hijau = 0xFF39D353.toInt()
    private val sian = 0xFF58D5F7.toInt()
    private val abu = 0xFF8B949E.toInt()

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()

    private fun kotak(radius: Int, vararg warna: Int) =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, if (warna.size > 1) warna else intArrayOf(warna[0], warna[0]))
            .apply { cornerRadius = dp(radius).toFloat() }

    private fun teks(isi: String, ukuran: Float, warna: Int, tengah: Boolean = false) = TextView(this).apply {
        text = isi
        textSize = ukuran
        setTextColor(warna)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        if (tengah) gravity = Gravity.CENTER
    }

    private fun tombol(isi: String, latar: Int, warna: Int, aksi: () -> Unit) =
        teks(isi, 15f, warna, true).apply {
            background = kotak(8, latar).apply { setStroke(dp(1), hijau) }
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

        val penuh = LinearLayout.LayoutParams.MATCH_PARENT
        val pas = LinearLayout.LayoutParams.WRAP_CONTENT
        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = kotak(14, 0xCC0D1117.toInt()).apply { setStroke(dp(2), hijau) }
            setPadding(dp(18), dp(12), dp(18), dp(18))
            isClickable = true
        }
        fun tambah(v: View, lebar: Int = penuh, tinggi: Int = pas, atas: Int = 0) =
            kartu.addView(v, LinearLayout.LayoutParams(lebar, tinggi).apply { topMargin = dp(atas) })

        // Bilah judul jendela terminal
        val bilah = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        intArrayOf(0xFFFF5F56.toInt(), 0xFFFFBD2E.toInt(), 0xFF27C93F.toInt()).forEach {
            bilah.addView(View(this).apply { background = kotak(6, it) },
                LinearLayout.LayoutParams(dp(11), dp(11)).apply { marginEnd = dp(6) })
        }
        bilah.addView(teks("wahyu@tkj: ~", 12f, abu), LinearLayout.LayoutParams(pas, pas).apply { marginStart = dp(8) })
        tambah(bilah)

        tambah(teks("$ whoami", 13f, hijau), atas = 14)
        tambah(teks("Wahyu Prihanto", 20f, Color.WHITE), atas = 2)
        tambah(teks("$ cat kontak.txt", 13f, hijau), atas = 12)
        tambah(teks(nomor, 27f, sian), atas = 2)

        val bingkai = ImageView(this).apply {
            setImageBitmap(qr("https://wa.me/$wa", 720))
            background = kotak(8, Color.WHITE)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            contentDescription = "QR WhatsApp $nomor"
        }
        tambah(bingkai, dp(224), dp(224), 14)

        tambah(teks("$ ping wahyu", 13f, hijau), atas = 14)
        // Balasan ping muncul satu per satu; tempatnya sudah disiapkan agar kartu tidak bergeser
        for (i in 1..3) {
            val baris = teks("Reply from wahyu: time=${i}ms TTL=64", 12f, abu).apply { visibility = View.INVISIBLE }
            tambah(baris, atas = 2)
            baris.postDelayed({ baris.visibility = View.VISIBLE }, i * 500L)
        }

        tambah(tombol("Chat WhatsApp", hijau, navy) {
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$wa"))) }
                .onFailure { Toast.makeText(this, "Tidak ada aplikasi pembuka tautan", Toast.LENGTH_SHORT).show() }
            finish()
        }, atas = 14)
        tambah(tombol("Salin nomor", Color.TRANSPARENT, hijau) {
            startActivity(Intent(this, SalinActivity::class.java).putExtra("label", "TELP"))
            finish()
        }, atas = 8)
        tambah(tombol("Tutup", Color.TRANSPARENT, abu) { finish() }, atas = 8)

        val wadah = FrameLayout(this).apply {
            setPadding(dp(16), dp(24), dp(16), dp(24))
            addView(kartu, FrameLayout.LayoutParams(dp(300), FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
            setOnClickListener { finish() }
        }
        setContentView(ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(0x55000000)
            addView(wadah)
        })
    }
}
