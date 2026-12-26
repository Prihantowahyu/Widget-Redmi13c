package id.wahyu.jadwal

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.time.LocalDate

// Tampilan penuh jadwal pengajian seminggu (Senin - Ahad) Masjid Besar Gondanglegi
class PengajianActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pref = getSharedPreferences("w", 0)
        val raw = pref.getString("pengajian", null)
        val teks = if (raw.isNullOrBlank()) PENGAJIAN_DEFAULT else raw
        val today = LocalDate.now()
        val hariIni = namaHariIndonesia(today)
        val pasaranIni = pasaranJawa(today)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 56, 36, 48)
            setBackgroundColor(0xFF0A1428.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Jadwal Pengajian"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFFFCD34D.toInt())
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Masjid Besar Gondanglegi • $hariIni $pasaranIni"
            textSize = 14f
            setTextColor(0xFF5EEAD4.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 24)
        })

        teks.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { baris ->
            val cocok = saringPengajianHariIni(baris, today).isNotEmpty()
            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 18, 24, 18)
                background = GradientDrawable().apply {
                    setColor(if (cocok) 0xFF1A365D.toInt() else 0xFF102240.toInt())
                    setStroke(2, if (cocok) 0xFFFCD34D.toInt() else 0x4D7DD3FC.toInt())
                    cornerRadius = 20f
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 12 }
            }
            kartu.addView(TextView(this).apply {
                text = (if (cocok) "★ " else "") + baris.trimStart('•', ' ')
                textSize = 15f
                typeface = if (cocok) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(if (cocok) 0xFFFCD34D.toInt() else 0xFFFFFFFF.toInt())
                setLineSpacing(3f, 1.2f)
            })
            root.addView(kartu)
        }

        val barisBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
        }
        barisBtn.addView(Button(this).apply {
            text = "Edit / Impor"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                startActivity(Intent(this@PengajianActivity, MainActivity::class.java))
                finish()
            }
        })
        barisBtn.addView(Button(this).apply {
            text = "Tutup"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { finish() }
        })
        root.addView(barisBtn)

        setContentView(ScrollView(this).apply {
            setBackgroundColor(0xFF0A1428.toInt())
            addView(root)
        })
    }
}
