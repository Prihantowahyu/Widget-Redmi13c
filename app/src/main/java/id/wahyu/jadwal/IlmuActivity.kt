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

// Tampilan baca lengkap Niat & Doa Menuntut Ilmu (sumber: github.com/Prihantowahyu/Yarosul)
class IlmuActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val daftar = listOf(
            Triple(
                "1. Niat Menuntut Ilmu\nIjazah Al-Habib Abdullah bin Alawi Al-Haddad (Rahimahullah)",
                "نَوَيْتُ التَّعَلُّمَ وَالتَّعْلِيمَ وَالتَّذَكُّرَ وَالتَّذْكِيرَ وَالنَّفْعَ وَالِانْتِفَاعَ وَالْإِفَادَةَ وَالِاسْتِفَادَةَ وَالْحَثَّ عَلَى التَّمَسُّكِ بِكِتَابِ اللَّهِ وَسُنَّةِ رَسُولِهِ وَالدُّعَاءَ إِلَى الْهُدَى وَالدِّلَالَةَ عَلَى الْخَيْرِ ابْتِغَاءَ مَرْضَاتِهِ وَقُرْبِهِ وَثَوَابِهِ سُبْحَانَهُ وَتَعَالَى",
                "Nawaitut-ta'alluma wat-ta'liima wat-tadzakkura wat-tadzkiira wan-naf'a wal-intifaa'a wal-ifaadata wal-istifaadata wal-hatstsa 'alat-tamassuki bikitaabillaahi wa sunnati rasuulihii wad-du'aa-a ilal-hudaa wad-dalaalata 'alal-khairi, ibtighaa-a mardhaatihii wa qurbihii wa tsawaabihii subhaanahuu wa ta'aalaa."
            ) to "Aku berniat belajar, mengajar, mengambil peringatan, memberi peringatan, memberi manfaat, mengambil manfaat, memberi faedah, mengambil faedah, dan memotivasi untuk berpegang teguh pada kitab suci Al-Qur'an dan sunnah Rasul-Nya, mengajak kepada petunjuk (Allah), serta mengarahkan kepada kebajikan; semata-mata mengharap ridha, kedekatan, dan pahala dari Allah Subhanahu Wa Ta'ala.",
            Triple(
                "2. Doa Menuntut Ilmu\nSesuai Riwayat Hadits Nabi ﷺ",
                "رَبِّ زِدْنِي عِلْمًا وَوَسِّعْ لِي فِي رِزْقِي وَبَارِكْ لِي فِيمَا رَزَقْتَنِي وَاجْعَلْنِي مَحْبُوبًا فِي قُلُوبِ عِبَادِكَ وَعَزِيزًا فِي عُيُونِهِمْ وَاجْعَلْنِي وَجِيهًا فِي الدُّنْيَا وَالْآخِرَةِ وَمِنَ الْمُقَرَّبِينَ ۞ يَا كَثِيرَ النَّوَالِ وَيَا حَسَنَ الْفِعَالِ يَا قَائِمًا بِلَا زَوَالٍ يَا مُبْدِئًا بِلَا مِثَالٍ فَلَكَ الْحَمْدُ وَلَكَ الْمِنَّةُ وَلَكَ الشَّرَفُ عَلَى كُلِّ حَالٍ",
                "Rabbi zidnii 'ilman wa wassi' lii fii rizqii wa baarik lii fiimaa razaqtanii, waj'alnii mahbuuban fii quluubi 'ibaadika wa 'aziizan fii 'uyuunihim, waj'alnii wajiihan fid-dunyaa wal-aakhirati wa minal-muqarrabiin. Yaa katsiiran-nawaali wa yaa hasanal-fi'aali, yaa qaa-iman bilaa zawaalin, yaa mubdi-an bilaa mitsaaalin, falakal-hamdu wa lakal-minnatu wa lakasy-syarafu 'alaa kulli haal."
            ) to "Ya Allah, tambahkanlah ilmuku, luaskanlah rezekiku, dan berkahilah rezeki yang telah Engkau berikan kepadaku. Jadikanlah aku orang yang dicintai di dalam hati para hamba-Mu serta mulia dalam pandangan mereka. Jadikanlah aku orang yang terhormat di dunia dan di akhirat, serta termasuk orang-orang yang dekat dengan-Mu.\n\nWahai Dzat yang banyak pemberian-Nya, wahai Dzat yang baik perbuatan-Nya, wahai Dzat yang berdiri tegak tanpa pernah sirna, wahai Dzat yang memulai penciptaan tanpa contoh; maka hanya milik-Mu segala puji, milik-Mu segala karunia, dan milik-Mu segala kemuliaan atas segala keadaan."
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 56, 36, 48)
            setBackgroundColor(0xFF0A1428.toInt())
        }

        root.addView(TextView(this).apply {
            text = "Niat & Doa Menuntut Ilmu"
            textSize = 23f
            setTextColor(0xFFFCD34D.toInt())
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Tholabul Ilmi • Teks Arab, Latin & Arti"
            textSize = 14f
            setTextColor(0xFF5EEAD4.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 28)
        })

        for ((header, arti) in daftar) {
            val (judul, arab, latin) = header
            val parts = judul.split("\n")
            root.addView(TextView(this).apply {
                text = parts[0]
                textSize = 17f
                setTextColor(0xFF7DD3FC.toInt())
                typeface = Typeface.DEFAULT_BOLD
                setPadding(4, 16, 4, 2)
            })
            if (parts.size > 1) {
                root.addView(TextView(this).apply {
                    text = parts[1]
                    textSize = 13f
                    setTextColor(0xFF94A3B8.toInt())
                    setPadding(4, 0, 4, 10)
                })
            }

            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(28, 24, 28, 24)
                background = GradientDrawable().apply {
                    setColor(0xFF102240.toInt())
                    setStroke(2, 0x667DD3FC.toInt())
                    cornerRadius = 24f
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 20 }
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
                setPadding(0, 18, 0, 10)
                setLineSpacing(3f, 1.2f)
            })
            kartu.addView(TextView(this).apply {
                text = arti
                textSize = 14f
                setTextColor(0xFFDCEBFF.toInt())
                setLineSpacing(3f, 1.2f)
            })
            root.addView(kartu)
        }

        root.addView(Button(this).apply {
            text = "Tutup"
            setOnClickListener { finish() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 12 }
        })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(0xFF0A1428.toInt())
            addView(root)
        })
    }
}
