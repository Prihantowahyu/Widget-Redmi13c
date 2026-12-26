package id.wahyu.jadwal

private val DZIKIR = arrayOf("Subhanallah", "Alhamdulillah", "Allahu Akbar")

// Urutan 33-33-33, lalu kembali ke awal
fun teksTasbih(n: Int): String = "${DZIKIR[n / 33 % 3]}  ${n % 33}/33\nTotal $n"

// Pesan saat satu bacaan genap 33, selain itu null
fun selesaiTasbih(n: Int): String? = if (n > 0 && n % 33 == 0) "${DZIKIR[(n / 33 - 1) % 3]} 33x selesai" else null
