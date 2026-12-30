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

// Tampilan teks murni (Arab, Latin, arti) untuk Niat Puasa Sunnah, Doa Belajar/Mengajar, dan Dzikir Pagi-Petang ringkas
class DoaActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bagian = listOf(
            "Niat Puasa Sunnah" to listOf(
                Triple(
                    "نَوَيْتُ صَوْمَ يَوْمِ الْاِثْنَيْنِ سُنَّةً لِلّٰهِ تَعَالَى",
                    "Nawaitu shauma yaumil itsnaini sunnatan lillaahi ta'aalaa",
                    "Saya niat puasa sunnah hari Senin karena Allah Ta'ala."
                ),
                Triple(
                    "نَوَيْتُ صَوْمَ يَوْمِ الْخَمِيْسِ سُنَّةً لِلّٰهِ تَعَالَى",
                    "Nawaitu shauma yaumil khamiisi sunnatan lillaahi ta'aalaa",
                    "Saya niat puasa sunnah hari Kamis karena Allah Ta'ala."
                ),
                Triple(
                    "نَوَيْتُ صَوْمَ أَيَّامِ الْبِيْضِ سُنَّةً لِلّٰهِ تَعَالَى",
                    "Nawaitu shauma ayyaamil biidhi sunnatan lillaahi ta'aalaa",
                    "Saya niat puasa sunnah Ayyamul Bidh (tgl 13, 14, 15 Hijriah) karena Allah Ta'ala."
                )
            ),
            "Doa Belajar & Mengajar" to listOf(
                Triple(
                    "رَبِّ زِدْنِيْ عِلْمًا وَارْزُقْنِيْ فَهْمًا",
                    "Rabbi zidnii 'ilmaa warzuqnii fahmaa",
                    "Ya Allah, tambahkanlah kepadaku ilmu dan berilah aku pemahaman yang baik."
                ),
                Triple(
                    "رَبِّ اشْرَحْ لِيْ صَدْرِيْ وَيَسِّرْ لِيْ أَمْرِيْ وَاحْلُلْ عُقْدَةً مِنْ لِسَانِيْ يَفْقَهُوْا قَوْلِيْ",
                    "Rabbisyrah lii shadrii wa yassir lii amrii wahlul 'uqdatan min lisaanii yafqahuu qaulii",
                    "Ya Tuhanku, lapangkanlah dadaku, mudahkanlah urusanku, dan lepaskanlah kekakuan lidahku agar mereka mengerti perkataanku."
                ),
                Triple(
                    "اللّٰهُمَّ إِنِّيْ أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
                    "Allaahumma innii as-aluka 'ilman naafi'an wa rizqan thayyiban wa 'amalan mutaqabbalan",
                    "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang baik, dan amal yang diterima."
                )
            ),
            "Dzikir Pagi & Petang Ringkas" to listOf(
                Triple(
                    "رَضِيْتُ بِاللّٰهِ رَبًّا وَبِالْإِسْلَامِ دِيْنًا وَبِمُحَمَّدٍ نَبِيًّا",
                    "Radhiitu billaahi rabbaa wa bil-islaami diinaa wa bi-muhammadin nabiyyaa (3×)",
                    "Aku ridha Allah sebagai Tuhanku, Islam sebagai agamaku, dan Muhammad sebagai Nabiku."
                ),
                Triple(
                    "بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ",
                    "Bismillaahilladzii laa yadhurru ma'asmihii syai-un fil ardhi wa laa fis samaa-i wa huwas samii'ul 'aliim (3×)",
                    "Dengan nama Allah yang bila disebut, segala sesuatu di bumi dan langit tidak berbahaya. Dialah Yang Maha Mendengar lagi Maha Mengetahui."
                ),
                Triple(
                    "يَا حَيُّ يَا قَيُّوْمُ بِرَحْمَتِكَ أَسْتَغِيْثُ، أَصْلِحْ لِيْ شَأْنِيْ كُلَّهُ وَلَا تَكِلْنِيْ إِلَى نَفْسِيْ طَرْفَةَ عَيْنٍ",
                    "Yaa hayyu yaa qayyuum bi-rahmatika astaghiits, ashlih lii sya-nii kullahuu wa laa takilnii ilaa nafsii tharfata 'ain",
                    "Wahai Yang Maha Hidup lagi Maha Berdiri Sendiri, dengan rahmat-Mu aku memohon pertolongan. Perbaikilah seluruh urusanku dan jangan serahkan aku pada diriku sendiri sekejap mata pun."
                )
            ),
            "4. Doa Keselamatan & Keadaan Tertentu" to listOf(
                Triple(
                    "اَللّٰهُمَّ بِحُرْمَةِ النَّبِيِّ وَالْحَسَنِ وَأَخِيْهِ وَأُمِّهِ وَأَبِيْهِ وَنَجِّنِيْ مِنَ الْغَمِّ الَّذِيْ فِيْهِ يَا حَيُّ يَا قَيُّوْمُ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ، وَأَسْأَلُكَ أَنْ تُحْيِيَ قَلْبِيْ بِنُوْرِ مَعْرِفَتِكَ أَبَدًا أَبَدًا يَا رَسُوْلَ اللّٰهِ يَا اَللّٰهُ، يَا اَللّٰهُ، يَا اَللّٰهُ، بِرَحْمَتِكَ يَا أَرْحَمَ الرَّاحِمِيْنَ، وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
                    "Allâhumma bi ḫurmatin nabiyyi wal Ḫasani wa akhîhi wa ummihi wa abîhi wa najjinî minal ghammil ladzî fîhi, yâ Ḫayyu yâ Qayyûmu yâ dzal jalâli wal ikrâm. Wa as’aluka an tuḫyiya qalbî bi nûri ma‘rifatika abadan abadâ. Yâ Rasûlallâh, yâ Allâh (3 kali), bi raḫmatika yâ arḫamar râḫimîn, wal ḫamdulillâhi rabbil ‘âlamîn",
                    "Doa Keselamatan Anak Keturunan: Ya Allah, demi kehormatan Nabi Muhammad SAW, Hasan, saudaranya, ibunya, dan bapaknya, selamatkanlah aku dari kebingungan yang ada di dalamnya. Wahai Zat yang hidup, wahai Zat yang maha tegak, wahai Zat yang maha besar dan mulia, aku memohon kepada-Mu agar menghidupkan hatiku dengan cahaya makrifat-Mu selamanya. Wahai Rasulullah, ya Allah (3 kali), dengan rahmat-Mu, wahai Zat yang maha pengasih. Segala puji bagi Allah, Tuhan sekalian alam."
                ),
                Triple(
                    "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْهَدْمِ وَأَعُوْذُ بِكَ مِنَ التَّرَدِّيْ وَأَعُوْذُ بِكَ مِنَ الْغَرَقِ وَالْحَرِيْقِ وَأَعُوْذُ بِكَ أَنْ يَتَخَبَّطَنِي الشَّيْطَانُ عِنْدَ الْمَوْتِ وَأَعُوْذُ بِكَ أَنْ أَمُوْتَ فِيْ سَبِيْلِكَ مُدْبِرًا وَأَعُوْذُ بِكَ أَنْ أَمُوْتَ لَدِيْغًا",
                    "Allâhumma innî a‘ûdzu bika minal hadmi, wa a‘ûdzu bika minat taraddî, wa a‘ûdzu bika minal gharqi wal ḫarîqi, wa a‘ûdzu bika an yatakhabbathanîsy syaithânu ‘indal mauti, wa a‘ûdzu bika an amûta fî sabîlika mudbiran, wa a‘ûdzu bika an amûta ladîghan",
                    "Doa Perlindungan dari Berbagai Bencana: Ya Allah, aku berlindung kepada-Mu dari tertimpa reruntuhan, jatuh dari tempat yang tinggi, tenggelam dan kebakaran, bujuk rayu setan menjelang kematian, mati di jalan-Mu dalam keadaan melarikan diri, dan mati karena sengatan binatang.\nDalil: HR Abu Dawud & An-Nasa'i"
                ),
                Triple(
                    "اَللّٰهُمَّ رَحْمَتَكَ أَرْجُوْ، فَلَا تَكِلْنِيْ إِلَى نَفْسِيْ طَرْفَةَ عَيْنٍ، أَصْلِحْ لِيْ شَأْنِيْ كُلَّهُ",
                    "Allâhumma raḫmataka arjû, falâ takilnî ilâ nafsî tharfata ‘ainin, ashliḫ lî sya’nî kullahu",
                    "Doa saat Disergap Galau dan Susah: Ya Allah, kasih sayang-Mu kuharapkan. Janganlah Kau serahkan aku kepada diriku sendiri walau sekejap. Perbaikilah bagiku seluruh urusanku.\nDalil: HR Abu Dawud"
                ),
                Triple(
                    "اَللّٰهُمَّ إِنَّا نَسْئَلُكَ سَلَامَةً فِي الدِّيْنِ وَعَافِيَةً فِي الْجَسَدِ وَزِيَادَةً فِي الْعِلْمِ وَبَرَكَةً فِي الرِّزْقِ وَتَوْبَةً قَبْلَ الْمَوْتِ وَرَحْمَةً عِنْدَ الْمَوْتِ وَمَغْفِرَةً بَعْدَ الْمَوْتِ. اَللّٰهُمَّ هَوِّنْ عَلَيْنَا فِيْ سَكَرَاتِ الْمَوْتِ وَالنَّجَاةَ مِنَ النَّارِ وَالْعَفْوَ عِنْدَ الْحِسَابِ",
                    "Allâhumma innâ nas’aluka salâmatan fid dîn, wa ‘âfiyatan fil jasad, wa ziyâdatan fil ‘ilm, wa barakatan fir rizq, wa taubatan qablal maut, wa raḫmatan ‘indal maut, wa maghfiratan ba‘dal maut. Allâhumma hawwin ‘alainâ fî sakarâtil maut, wan najâta minan nâr, wal ‘afwa ‘indal hisâb",
                    "Doa Selamat Dunia Akhirat: Ya Allah, kami memohon keselamatan dalam beragama, kesehatan raga, tambahan ilmu, keberkahan rezeki, taubat sebelum mati, rahmat ketika mati, dan ampunan setelah mati. Mudahkanlah kami menghadapi sakaratul maut, selamatkan kami dari api neraka, dan ampunilah pada saat perhitungan amal."
                ),
                Triple(
                    "اَللَّهُمَّ افْتَحْ لَنَا أَبْوَابَ الْخَيْرِ وَأَبْوَابَ الْبَرَكَةِ وَأَبْوَابَ النِّعْمَةِ وَأَبْوَابَ الرِّزْقِ وَأَبْوَابَ الْقُوَّةِ وَأَبْوَابَ الصِّحَّةِ وَأَبْوَابَ السَّلَامَةِ وَأَبْوَابَ الْعَافِيَةِ وَأَبْوَابَ الْجَنَّةِ، اَللَّهُمَّ عَافِنَا مِنْ كُلِّ بَلَاءِ الدُّنْيَا وَعَذَابِ الْاٰخِرَةِ وَاصْرِفْ عَنَّا بِحَقِّ الْقُرْاٰنِ الْعَظِيْمِ وَنَبِيِّكَ الْكَرِيْمِ شَرَّ الدُّنْيَا وَعَذَابَ الْاٰخِرَةِ، غَفَرَ اللّٰهُ لَنَا وَلَهُمْ بِرَحْمَتِكَ يَا أَرْحَمَ الرَّاحِمِيْنَ، سُبْحَانَ رَبِّكَ رَبِّ الْعِزَّةِ عَمَّا يَصِفُوْنَ وَسَلَامٌ عَلَى الْمُرْسَلِيْنَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ",
                    "Allâhumma-ftaḫ lanâ abwâbal khair, wa abwâbal barakah, wa abwâban ni‘mah, wa abwâbar rizqi, wa abwâbal quwwah, wa abwâbas shiḫḫah, wa abwâbas salâmah, wa abwâbal ‘âfiyah, wa abwâbal jannah. Allâhumma ‘âfinâ min kulli balâ’id dunyâ wa ‘adzâbil âkhirah, washrif ‘annâ bi ḫaqqil Qur’ânil ‘azhîm wa nabiyyikal karîm syarrad dunyâ wa ‘adzâbal âkhirah. Ghafarallâhu lanâ wa lahum bi raḫmatika yâ arḫamar râḫimîn. Subḫâna rabbika rabbil ‘izzati ‘an mâ yashifûn, wa salâmun ‘alal mursalîn, wal ḫamdulillâhi rabbil ‘âlamîn",
                    "Doa Selamat dan Tolak Bala: Ya Allah, bukalah bagi kami pintu kebaikan, keberkahan, kenikmatan, rezeki, kekuatan, kesehatan, keselamatan, afiyah, dan surga. Jauhkan kami dari semua ujian dunia dan siksa akhirat. Palingkan kami dari keburukan dunia dan siksa akhirat dengan hak Al-Qur’an yang agung dan derajat nabi-Mu yang pemurah. Semoga Allah mengampuni kami dan mereka, wahai Zat yang maha pengasih. Maha suci Tuhanmu dari segala yang mereka sifatkan. Salam bagi para rasul. Segala puji bagi Allah, Tuhan sekalian alam."
                ),
                Triple(
                    "إِنَّا لِلّٰهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ، اَللّٰهُمَّ أَجِرْنِيْ فِيْ مُصِيْبَتِيْ وَأَخْلِفْ لِيْ خَيْرًا مِنْهَا",
                    "Innâ lillâhi wa innâ ilaihi râji‘ûn. Allâhumma ajirnî fî mushîbatî wa akhlif lî khairan minhâ",
                    "Doa saat Tertimpa Musibah: Sungguh kami milik Allah, dan hanya kepada-Nya kami kembali. Ya Allah, karuniakanlah pahala dalam musibah yang menimpaku dan berilah ganti yang lebih baik daripadanya.\nDalil: QS Al-Baqarah: 156 & HR Muslim"
                ),
                Triple(
                    "عَلَى اللّٰهِ تَوَكَّلْنَاۚ رَبَّنَا لَا تَجْعَلْنَا فِتْنَةً لِّلْقَوْمِ الظّٰلِمِيْنَ، وَنَجِّنَا بِرَحْمَتِكَ مِنَ الْقَوْمِ الْكٰفِرِيْنَ",
                    "‘Alallâhi tawakkalnâ, rabbanâ lâ taj‘alnâ fitnatal lil-qaumidh-dhâlimîn, wa najjinâ biraḫmatika minal-qaumil-kâfirîn",
                    "Doa Terhindar dari Kezaliman: Kepada Allah kami bertawakal. Ya Tuhan kami, janganlah Engkau jadikan kami sasaran fitnah bagi kaum yang zalim, dan selamatkanlah kami dengan rahmat-Mu dari orang-orang kafir.\nDalil: QS Yunus: 85–86"
                ),
                Triple(
                    "مَلَأَ اللّٰهُ قُبُوْرَهُمْ وَبُيُوْتَهُمْ نَارًا كَمَا شَغَلُوْنَا عَنِ الصَّلَاةِ الْوُسْطَى",
                    "Mala’allâhu qubûrahum wa buyûtahum nâran kamâ syaghalûnâ ‘anis shalâtil wusthâ",
                    "Doa untuk Perampas Hak Publik: Semoga Allah penuhi kubur dan rumah mereka dengan api sebagaimana mereka menyibukkan kami dari shalat wustha (ashar).\nDalil: HR Bukhari & Muslim. Konteks asli: diucapkan Nabi saat Perang Khandaq"
                ),
                Triple(
                    "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ خَيْرَهَا وَخَيْرَ مَا فِيْهَا وَخَيْرَ مَا أَرْسَلْتَ بِهِ، وَأَعُوْذُ بِكَ مِنْ شَرِّهَا وَشَرِّ مَا فِيْهَا وَشَرِّ مَا أَرْسَلْتَ بِهِ",
                    "Allâhumma innî as’aluka khairahâ wa khaira mâ fîhâ wa khaira mâ arsalta bihi, wa a‘ûdzubika min syarrihâ wa syarri mâ fîhâ wa syarri mâ arsalta bihi",
                    "Doa saat Angin Kencang: Ya Allah, aku memohon kebaikannya, kebaikan yang ada di dalamnya, dan kebaikan yang Engkau kirimkan dengannya. Aku berlindung kepada-Mu dari keburukannya, keburukan yang ada di dalamnya, dan keburukan yang Engkau kirimkan dengannya.\nDalil: HR Muslim no. 899"
                ),
                Triple(
                    "سُبْحَانَ الَّذِيْ يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ وَالْمَلَائِكَةُ مِنْ خِيْفَتِهِ",
                    "Subḫânal-ladzî yusabbihur ra‘du biḫamdihi wal malâ’ikatu min khîfatihi",
                    "Doa saat Mendengar Petir: Mahasuci Zat yang guruh bertasbih dengan memuji-Nya, demikian pula para malaikat karena takut kepada-Nya.\nDalil: Atsar Abdullah bin Zubair, Al-Muwaththa'"
                ),
                Triple(
                    "اَللّٰهُمَّ حَوَالَيْنَا وَلَا عَلَيْنَا، اَللّٰهُمَّ عَلَى الْاٰكَامِ وَالْجِبَالِ وَالظِّرَابِ وَبُطُوْنِ الْأَوْدِيَةِ وَمَنَابِتِ الشَّجَرِ",
                    "Allâhumma ḫawâlainâ wa lâ ‘alainâ. Allâhumma ‘alal âkâmi wal jibâli, wadh dhirâbi, wa buthûnil awdiyati, wa manâbitisy syajar",
                    "Doa saat Hujan yang Dikhawatirkan Banjir: Ya Allah, turunkanlah hujan di sekitar kami, bukan di atas kami. Turunkanlah ke dataran tinggi, gunung, bukit, perut lembah, dan tempat tumbuh pohon.\nDalil: HR Bukhari & Muslim"
                ),
                Triple(
                    "اَللّٰهُمَّ يَا جَامِعَ النَّاسِ لِيَوْمٍ لَا رَيْبَ فِيْهِ، اِجْمَعْ بَيْنِيْ وَبَيْنَ ضَالَّتِيْ فِيْ خَيْرٍ وَعَافِيَةٍ",
                    "Allâhumma yâ jâmi‘an nâsi liyaumin lâ raiba fîh, ijma‘ bainî wa baina dlâllatî fî khairin wa ‘âfiyah",
                    "Doa saat Kehilangan Barang: Wahai Tuhan yang mengumpulkan semua manusia di hari yang tiada ragu padanya, pertemukan aku dan barangku yang hilang dengan kebaikan dan keselamatan."
                ),
                Triple(
                    "اَللّٰهُمَّ لَا يَأْتِيْ بِالْحَسَنَاتِ إِلَّا أَنْتَ وَلَا يَذْهَبُ بِالسَّيِّئَاتِ إِلَّا أَنْتَ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
                    "Allâhumma lâ ya’tî bil ḫasanâti illâ anta, wa lâ yadzhabu bis sayyi’âti illâ anta, wa lâ ḫaula wa lâ quwwata illâ billâh",
                    "Doa saat Melihat Pertanda Buruk: Ya Allah, tidak ada yang dapat mendatangkan kebaikan kecuali Engkau, dan tidak ada yang menghilangkan keburukan kecuali Engkau. Tiada daya dan kekuatan kecuali dengan pertolongan Allah.\nDalil: HR Abu Dawud (sanadnya dinilai lemah oleh sebagian ulama)"
                )
            )
        )

        // Bacaan harian diurutkan menurut waktu; nomor di bawah adalah urutan di daftar 13 doa
        val b = "https://quran.nu.or.id/doa/doa-tolak-bala/doa-"
        val doa = bagian.last().second
        fun pilih(n: Int, url: String) =
            Triple(doa[n - 1].first, doa[n - 1].second, doa[n - 1].third + "\nSumber: " + b + url)
        val harian = listOf(
            "🌅 Setelah Subuh" to listOf(pilih(3, "saat-galau-dan-risau"), pilih(2, "agar-aman-dari-kebakaran")),
            "☀️ Setelah Dzuhur" to listOf(pilih(7, "terhindar-dari-kezaliman")),
            "🌇 Setelah Maghrib" to listOf(pilih(4, "selamat-dunia-akhirat"), pilih(5, "selamat-dan-tolak-bala")),
            "🌙 Setelah Isya" to listOf(pilih(1, "keselamatan-anak-keturunan"))
        )
        val lain = "Doa Keadaan Tertentu" to doa.filterIndexed { i, _ -> i >= 5 && i != 6 }
        val susunan = harian + listOf(bagian[2], bagian[1], bagian[0], lain)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 56, 36, 48)
            setBackgroundColor(0xFF0A1428.toInt())
        }

        root.addView(TextView(this).apply {
            text = "Doa & Niat Harian"
            textSize = 24f
            setTextColor(0xFFFCD34D.toInt())
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Teks Arab, Latin & Terjemahan\nAdab: awali dengan memuji Allah dan bershalawat, lalu berdoa dengan yakin"
            textSize = 14f
            setTextColor(0xFF5EEAD4.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 28)
        })

        // Kalau dibuka dari jam sholat atau notifikasi, hanya doa untuk waktu itu yang ditampilkan
        val urutan = when (intent.getIntExtra("waktu", -1)) { 0 -> 0; 2 -> 1; 4 -> 2; 5 -> 3; else -> -1 }
        val tampil = if (urutan >= 0) listOf(harian[urutan]) else susunan
        for ((judulBagian, daftar) in tampil) {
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
                    autoLinkMask = android.text.util.Linkify.WEB_URLS
                    text = arti
                    setLinkTextColor(0xFF5EEAD4.toInt())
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
