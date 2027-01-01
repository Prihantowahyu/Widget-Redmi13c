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

// Panduan praktis MC / Pembawa Acara / Pemateri Tunggal + Doa Penutup & Kaffaratul Majelis
// 100% teks offline, ringan, nol beban baterai.
class McActivity : Activity() {
    private data class ItemMc(val judul: String, val arab: String = "", val latin: String = "", val isi: String)

    private lateinit var wadah: LinearLayout
    private lateinit var tombolTab: List<Button>
    private lateinit var scroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val kategori = listOf("Islami", "Umum", "Jawa", "Doa")
        val konten = mapOf(
            0 to listOf(
                ItemMc(
                    "1. Salam & Mukadimah Pembuka",
                    "اَلسَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللّٰهِ وَبَرَكَاتُهُ\nاَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى أَشْرَفِ الْأَنْبِيَاءِ وَالْمُرْسَلِيْنَ، سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ. أَمَّا بَعْدُ.",
                    "Assalamu'alaikum warahmatullahi wabarakatuh. Alhamdulillaahi rabbil 'aalamiin, wash-shalaatu was-salaamu 'alaa asyrafil anbiyaa-i wal mursaliin, sayyidinaa Muhammadin wa 'alaa aalihii wa shahbihii ajma'iin. Amma ba'du.",
                    "Segala puji bagi Allah SWT, shalawat serta salam semoga tercurah kepada Nabi Muhammad SAW, keluarga, sahabat, dan kita semua selaku umatnya."
                ),
                ItemMc(
                    "2. Sapaan Penghormatan",
                    isi = "• Yang kami hormati para Alim Ulama, Kyai, dan Ustadz.\n• Yang kami hormati Bapak/Ibu tokoh masyarakat & pimpinan lembaga.\n• Yang kami hormati jajaran panitia serta seluruh hadirin yang dirahmati Allah."
                ),
                ItemMc(
                    "3. Susunan Acara Keagamaan",
                    isi = "1. Pembukaan (Ummul Qur'an / Al-Fatihah)\n2. Pembacaan ayat suci Al-Qur'an / Shalawat\n3. Sambutan Ketua Panitia\n4. Sambutan Tokoh / Tuan Rumah\n5. Acara Inti: Mauidhoh Hasanah / Kajian / Materi\n6. Doa Penutup & Kaffaratul Majelis\n7. Ramah Tamah & Penutup"
                ),
                ItemMc(
                    "4. Contoh Kalimat Transisi / Pemateri Tunggal",
                    isi = "• Membuka: \"Marilah kita awali acara hari ini dengan membaca Ummul Qur'an (Al-Fatihah) bersama-sama.\"\n• Jika menjadi pemateri tunggal: \"Izinkan saya selaku pemandu sekaligus penyampai materi menyampaikan beberapa poin utama…\"\n• Sesi tanya jawab: \"Kami buka sesi diskusi/tanya jawab, dipersilakan bagi hadirin yang ingin bertanya.\""
                ),
                ItemMc(
                    "5. Penutup Acara",
                    isi = "\"Atas nama panitia, kami mohon maaf apabila terdapat tutur kata maupun pelayanan yang kurang berkenan. Marilah kita tutup dengan Doa Kaffaratul Majelis. Wassalamu'alaikum warahmatullahi wabarakatuh.\""
                )
            ),
            1 to listOf(
                ItemMc(
                    "1. Pembuka Resmi (Formal)",
                    isi = "\"Assalamu'alaikum warahmatullahi wabarakatuh. Selamat pagi/siang/sore/malam, salam sejahtera bagi kita semua. Yang terhormat [Jabatan/Nama], yang kami hormati para tamu undangan, rekan-rekan panitia, serta seluruh peserta yang berbahagia.\""
                ),
                ItemMc(
                    "2. Susunan Acara Umum / Formal",
                    isi = "1. Pembukaan & doa bersama\n2. Menyanyikan lagu Indonesia Raya (bila acara resmi)\n3. Laporan / Sambutan Ketua Panitia\n4. Sambutan Pimpinan / Perwakilan Lembaga\n5. Acara Inti: Pemaparan Materi / Rapat / Diskusi\n6. Sesi Tanya Jawab & Kesimpulan\n7. Foto Bersama, Ramah Tamah & Penutup"
                ),
                ItemMc(
                    "3. Versi Santai / Tidak Resmi (Masyarakat)",
                    isi = "• Sapaan hangat: \"Halo Bapak/Ibu, Mas, Mbak, dan teman-teman semua, terima kasih sudah menyempatkan hadir.\"\n• Jaga tempo ceria, singkat, dan jangan terlalu kaku.\n• Selipkan sapaan ringan agar suasana cair namun tetap sopan."
                ),
                ItemMc(
                    "4. Tips Ketua Panitia / Pemateri Tunggal",
                    isi = "• Siapkan 3 poin utama agar materi tidak melebar.\n• Perhatikan waktu (infokan sisa waktu bila ada sesi diskusi).\n• Tutup dengan ucapan terima kasih, kesimpulan 1 kalimat, dan permohonan maaf."
                )
            ),
            2 to listOf(
                ItemMc(
                    "1. Atur Pambuka (Basa Jawa Krama Alus)",
                    isi = "\"Assalamu'alaikum warahmatullahi wabarakatuh.\nNuwun, dhumateng panjenenganipun para alim ulama, para kyai, saha para ustadz ingkang tansah kawula hormati.\nPara sepuh, pinisepuh, saha sesepuh ingkang kinabekten.\nBapak/Ibu para rawuh kakung miwah putri ingkang bagya mulya.\""
                ),
                ItemMc(
                    "2. Reroncening Adicara",
                    isi = "1. Pambuka (maos suroh Al-Fatihah sesarengan)\n2. Waosan ayat suci Al-Qur'an / Shalawat\n3. Atur pambagya harja saking Ketua Panitia\n4. Sambutan / Pangandikan sesepuh utawi pimpinan\n5. Acara inti: Mauidhoh hasanah / Andharan materi\n6. Donga panutup & Kaffaratul Majelis\n7. Panutup"
                ),
                ItemMc(
                    "3. Transisi Singkat Jawa Alus",
                    isi = "• \"Mekaten kalawau sampun paripurna adicara ingkang kapisan. Salajengipun, dhumateng panjenenganipun [Asma], wekdal saha panggenan kasumanggakaken.\"\n• \"Mugi-mugi sedaya ingkang sampun dipun andharaken saged dados ngelmu ingkang manfaat saha barokah.\""
                ),
                ItemMc(
                    "4. Atur Panutup",
                    isi = "\"Minangka panutuping adicara, saking kula pribadi tuwin saking para panitia, mbok bilih wonten kalepatan atur saha tindak tanduk ingkang kirang mranani penggalih, nyuwun agunging pangaksami. Wassalamu'alaikum warahmatullahi wabarakatuh.\""
                )
            ),
            3 to listOf(
                ItemMc(
                    "1. Doa Pembuka Sambutan / Materi",
                    "رَبِّ اشْرَحْ لِيْ صَدْرِيْ وَيَسِّرْ لِيْ أَمْرِيْ وَاحْلُلْ عُقْدَةً مِنْ لِسَانِيْ يَفْقَهُوْا قَوْلِيْ",
                    "Rabbisyrah lii shadrii wa yassir lii amrii wahlul 'uqdatan min lisaanii yafqahuu qaulii.",
                    "Ya Tuhanku, lapangkanlah dadaku, mudahkanlah urusanku, dan lepaskanlah kekakuan lidahku agar mereka mengerti perkataanku."
                ),
                ItemMc(
                    "2. Doa Penutup Acara (Ringkas & Umum)",
                    "اللّٰهُمَّ انْفَعْنَا بِمَا عَلَّمْتَنَا، وَعَلِّمْنَا مَا يَنْفَعُنَا، وَزِدْنَا عِلْمًا. رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ. وَصَلَّى اللّٰهُ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ وَسَلَّمَ، وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ.",
                    "Allaahummanfa'naa bimaa 'allamtanaa, wa 'allimnaa maa yanfa'unaa, wa zidnaa 'ilmaa. Rabbanaa aatinaa fid-dunyaa hasanatan wa fil-aakhirati hasanatan wa qinaa 'adzaaban-naar. Wa shallallaahu 'alaa sayyidinaa Muhammadin wa 'alaa aalihii wa shahbihii wa sallam, walhamdulillaahi rabbil 'aalamiin.",
                    "Ya Allah, berilah manfaat pada ilmu yang Engkau ajarkan kepada kami, ajarkanlah kami ilmu yang bermanfaat, dan tambahkanlah ilmu kepada kami. Berilah kami kebaikan di dunia dan di akhirat serta peliharalah kami dari siksa neraka. Semoga shalawat tercurah kepada Nabi Muhammad beserta keluarga dan sahabatnya. Segala puji bagi Allah Tuhan semesta alam."
                ),
                ItemMc(
                    "3. Doa Kaffaratul Majelis (Penutup)",
                    "سُبْحَانَكَ اللّٰهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوْبُ إِلَيْكَ",
                    "Subhaanaka Allaahumma wa bihamdika, asyhadu an laa ilaaha illaa anta, astaghfiruka wa atuubu ilaik.",
                    "Maha Suci Engkau ya Allah, dengan memuji-Mu aku bersaksi bahwa tiada Tuhan selain Engkau. Aku memohon ampun kepada-Mu dan bertaubat kepada-Mu."
                )
            )
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 40)
            setBackgroundColor(0xFF0A1428.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Panduan MC & Acara"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFFFCD34D.toInt())
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Islami • Umum • Basa Jawa • Doa Penutup"
            textSize = 13f
            setTextColor(0xFF5EEAD4.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 18)
        })

        val barTab = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
        }
        tombolTab = kategori.mapIndexed { idx, label ->
            Button(this).apply {
                text = label
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = if (idx < kategori.lastIndex) 6 else 0
                }
                setOnClickListener { tampilkanTab(idx, konten[idx].orEmpty()) }
            }
        }
        tombolTab.forEach { barTab.addView(it) }
        root.addView(barTab)

        wadah = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(wadah)
        }
        root.addView(scroll)

        root.addView(Button(this).apply {
            text = "Tutup"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 14 }
            setOnClickListener { finish() }
        })

        setContentView(root)
        tampilkanTab(0, konten[0].orEmpty())
    }

    private fun tampilkanTab(aktif: Int, daftar: List<ItemMc>) {
        tombolTab.forEachIndexed { i, b ->
            val on = i == aktif
            b.setTextColor(if (on) 0xFF0A1428.toInt() else 0xFFDCEBFF.toInt())
            b.background = GradientDrawable().apply {
                setColor(if (on) 0xFFFCD34D.toInt() else 0xFF102240.toInt())
                setStroke(1, 0x667DD3FC.toInt())
                cornerRadius = 14f
            }
        }
        wadah.removeAllViews()
        daftar.forEach { item ->
            val kartu = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(26, 20, 26, 20)
                background = GradientDrawable().apply {
                    setColor(0xFF102240.toInt())
                    setStroke(2, 0x557DD3FC.toInt())
                    cornerRadius = 22f
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 14 }
            }
            kartu.addView(TextView(this).apply {
                text = item.judul
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(0xFF7DD3FC.toInt())
                setPadding(0, 0, 0, 10)
            })
            if (item.arab.isNotEmpty()) {
                kartu.addView(TextView(this).apply {
                    text = item.arab
                    textSize = 31f
                    typeface = Typeface.createFromAsset(assets, "amiri.ttf")
                    setTextColor(0xFFFFFFFF.toInt())
                    gravity = Gravity.END
                    setLineSpacing(0f, 1.05f)
                    setPadding(0, 0, 0, 10)
                })
            }
            if (item.latin.isNotEmpty()) {
                kartu.addView(TextView(this).apply {
                    text = item.latin
                    textSize = 13f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                    setTextColor(0xFFFCD34D.toInt())
                    setLineSpacing(2f, 1.2f)
                    setPadding(0, 0, 0, 8)
                })
            }
            kartu.addView(TextView(this).apply {
                text = item.isi
                textSize = 14f
                setTextColor(0xFFDCEBFF.toInt())
                setLineSpacing(3f, 1.25f)
            })
            wadah.addView(kartu)
        }
        scroll.scrollTo(0, 0)
    }
}
