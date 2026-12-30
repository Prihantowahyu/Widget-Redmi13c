package id.wahyu.jadwal

import android.app.Activity
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

// Tampilan baca lengkap Dzikir Jalalah (Penguat Iman) dengan teks Arab besar, Latin, dan artinya
class JalalahActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bagian = listOf(
            "1. Rangkaian Kalimat Tauhid" to listOf(
                Triple(
                    "لَا إِلٰهَ إِلَّا اللّٰهُ الْمَوْجُوْدُ فِيْ كُلِّ زَمَانٍ",
                    "Laa ilaaha illallah al-maujuud fii kulli zamaan",
                    "Tiada Tuhan selain Allah yang ada di setiap waktu."
                ),
                Triple(
                    "لَا إِلٰهَ إِلَّا اللّٰهُ الْمَعْبُوْدُ فِيْ كُلِّ مَكَانٍ",
                    "Laa ilaaha illallah al-ma'buud fii kulli makaan",
                    "Tiada Tuhan selain Allah yang disembah di setiap tempat."
                ),
                Triple(
                    "لَا إِلٰهَ إِلَّا اللّٰهُ الْمَذْكُوْرُ بِكُلِّ لِسَانٍ",
                    "Laa ilaaha illallah al-madzkuur bi kulli lisaan",
                    "Tiada Tuhan selain Allah yang disebut di setiap lisan."
                ),
                Triple(
                    "لَا إِلٰهَ إِلَّا اللّٰهُ الْمَعْرُوْفُ بِالْإِحْسَانِ",
                    "Laa ilaaha illallah al-ma'ruuf bil ihsaan",
                    "Tiada Tuhan selain Allah yang dikenal dengan kebaikan."
                ),
                Triple(
                    "لَا إِلٰهَ إِلَّا اللّٰهُ كُلَّ يَوْمٍ هُوَ فِيْ شَأْنٍ",
                    "Laa ilaaha illallah kulla yaumin huwa fii syaan",
                    "Tiada Tuhan selain Allah, Dzat yang setiap hari berada dalam kekuasaan/kehendak-Nya."
                ),
                Triple(
                    "لَا إِلٰهَ إِلَّا اللّٰهُ الْأَمَانَ الْأَمَانَ مِنْ زَوَالِ الْإِيْمَانِ وَمِنْ فِتْنَةِ الشَّيْطَانِ",
                    "Laa ilaaha illallah al-amaan al-amaan min zawalil iiman wa min fitnatis syaithan",
                    "Tiada Tuhan selain Allah, mohon keamanan dan keselamatan dari hilangnya iman serta godaan setan."
                )
            ),
            "2. Doa Permohonan Kebaikan & Ampunan" to listOf(
                Triple(
                    "يَا قَدِيْمَ الْإِحْسَانِ، كَمْ لَكَ عَلَيْنَا مِنْ إِحْسَانٍ إِحْسَانُكَ الْقَدِيْمُ",
                    "Yaa qadiimal ihsaan, kam laka 'alainaa min ihsaan, ihsaanukal qadiim",
                    "Wahai Dzat yang kebaikannya tanpa permulaan, betapa banyak kebaikan-Mu kepada kami."
                ),
                Triple(
                    "يَا حَنَّانُ يَا مَنَّانُ، يَا رَحِيْمُ يَا رَحْمٰنُ، يَا غَفُوْرُ يَا غَفَّارُ",
                    "Yaa hannaan yaa mannaan, yaa rahiim yaa rahmaan, yaa ghafuur yaa ghaffaar",
                    "Wahai Yang Maha Penyayang, Maha Pemberi Nikmat, Maha Pengasih, dan Maha Pengampun."
                ),
                Triple(
                    "اِغْفِرْ لَنَا وَارْحَمْنَا وَأَنْتَ خَيْرُ الرَّاحِمِيْنَ",
                    "Ighfirlanaa warhamnaa wa anta khairur raahimiin",
                    "Ampunilah dan rahmatilah kami, Engkaulah sebaik-baik pemberi rahmat."
                )
            ),
            "3. Penutup" to listOf(
                Triple(
                    "وَصَلَّى اللّٰهُ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ وَسَلَّمَ، وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
                    "Wa shallallaahu 'alaa sayyidinaa Muhammadin wa 'alaa aalihii wa shahbihii wa sallam, walhamdulillaahi rabbil 'aalamiin",
                    "Semoga shalawat dan salam tercurah kepada Nabi Muhammad beserta keluarga dan sahabatnya, dan segala puji bagi Allah Tuhan semesta alam."
                )
            )
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 56, 36, 48)
            setBackgroundColor(0xFF0A1428.toInt())
        }

        root.addView(TextView(this).apply {
            text = "Dzikir Jalalah"
            textSize = 24f
            setTextColor(0xFFFCD34D.toInt())
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Penguat Iman & Penenang Hati"
            textSize = 14f
            setTextColor(0xFF5EEAD4.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 28)
        })

        for ((judulBagian, daftar) in bagian) {
            root.addView(TextView(this).apply {
                text = judulBagian
                textSize = 16f
                setTextColor(0xFF7DD3FC.toInt())
                typeface = Typeface.DEFAULT_BOLD
                setPadding(4, 20, 4, 10)
            })
            for ((arab, latin, arti) in daftar) {
                val kartu = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(28, 22, 28, 22)
                    background = GradientDrawable().apply {
                        setColor(0xFF102240.toInt())
                        setStroke(2, 0x667DD3FC.toInt())
                        cornerRadius = 24f
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 16 }
                }
                kartu.addView(TextView(this).apply {
                    text = arab
                    textSize = 31f
                    typeface = Typeface.createFromAsset(assets, "amiri.ttf")
                    setTextColor(0xFFFFFFFF.toInt())
                    gravity = Gravity.END
                    setLineSpacing(0f, 1.05f)
                })
                kartu.addView(TextView(this).apply {
                    text = latin
                    textSize = 14f
                    setTextColor(0xFFFCD34D.toInt())
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                    setPadding(0, 14, 0, 6)
                    setLineSpacing(2f, 1.15f)
                })
                kartu.addView(TextView(this).apply {
                    text = arti
                    textSize = 14f
                    setTextColor(0xFFDCEBFF.toInt())
                    setLineSpacing(2f, 1.15f)
                })
                root.addView(kartu)
            }
        }

        root.addView(Button(this).apply {
            text = "Tutup"
            setOnClickListener { finish() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 20 }
        })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(0xFF0A1428.toInt())
            addView(root)
        })
    }
}
