package id.wahyu.jadwal

import java.util.Calendar
import kotlin.math.*

// Malang, WIB. Subuh 20°, Isya 18°, disamakan dengan widget PC dengan ihtiyat 2 menit (dibulatkan ke atas). Hasil: menit sejak 00.00
fun sholat(c: Calendar): IntArray {
    val lat = Math.toRadians(-7.98); val lon = 112.63
    val a = (14 - (c.get(Calendar.MONTH) + 1)) / 12
    val y = c.get(Calendar.YEAR) + 4800 - a
    val mo = c.get(Calendar.MONTH) + 1 + 12 * a - 3
    val jd = c.get(Calendar.DAY_OF_MONTH) + (153 * mo + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    val d = jd - 2451545.0
    val g = Math.toRadians(357.529 + 0.98560028 * d)
    val q = 280.459 + 0.98564736 * d
    val l = Math.toRadians(q + 1.915 * sin(g) + 0.020 * sin(2 * g))
    val e = Math.toRadians(23.439 - 0.00000036 * d)
    val ra = Math.toDegrees(atan2(cos(e) * sin(l), cos(l)))
    val eq = ((q - ra + 180).mod(360.0) - 180) * 4
    val dec = asin(sin(e) * sin(l))
    val noon = 720 - eq - lon * 4 + 420
    fun t(alt: Double) = Math.toDegrees(acos((sin(alt) - sin(lat) * sin(dec)) / (cos(lat) * cos(dec)))) * 4
    fun r(x: Double) = ceil(x).toInt() + 2
    val ashar = atan(1 / (1 + tan(abs(lat - dec))))
    return intArrayOf(r(noon - t(Math.toRadians(-20.0))), r(noon - t(Math.toRadians(3.5))), r(noon),
        r(noon + t(ashar)), r(noon + t(Math.toRadians(-0.833))), r(noon + t(Math.toRadians(-18.0))))
}
