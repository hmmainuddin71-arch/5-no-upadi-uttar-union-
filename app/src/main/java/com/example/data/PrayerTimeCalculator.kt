package com.example.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class DailyPrayerTimes(
    val dateBn: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val sehriEnd: String,
    val iftar: String,
    val jumuah: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val countdownText: String
)

object PrayerTimeCalculator {
    // 5 No. Upadhi Uttar Union, Matlab Dakshin, Chandpur
    private const val LAT = 23.3520
    private const val LNG = 90.7130
    private const val TIMEZONE_OFFSET = 6.0

    fun calculateForToday(): DailyPrayerTimes {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val cal = Calendar.getInstance(tz)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - LNG / (15.0 * 24.0)

        // University of Islamic Sciences, Karachi (Fajr 18 deg, Isha 18 deg), Hanafi Asr (shadow factor 2)
        val fajrHours = sunAngleTime(jd, 18.0, isMorning = true)
        val sunriseHours = sunAngleTime(jd, 0.833, isMorning = true)
        val dhuhrHours = midDay(jd) + (2.0 / 60.0) // +2 min safety margin
        val asrHours = asrTime(jd, shadowFactor = 2.0) // Hanafi Asr
        val sunsetHours = sunAngleTime(jd, 0.833, isMorning = false)
        val maghribHours = sunsetHours + (2.0 / 60.0)
        val ishaHours = sunAngleTime(jd, 18.0, isMorning = false)

        val fajrMin = toMinutes(adjustTime(fajrHours))
        val sunriseMin = toMinutes(adjustTime(sunriseHours))
        val dhuhrMin = toMinutes(adjustTime(dhuhrHours))
        val asrMin = toMinutes(adjustTime(asrHours))
        val maghribMin = toMinutes(adjustTime(maghribHours))
        val ishaMin = toMinutes(adjustTime(ishaHours))

        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val prayers = listOf(
            "ফজর" to fajrMin,
            "সূর্যোদয়" to sunriseMin,
            "যোহর" to dhuhrMin,
            "আসর" to asrMin,
            "মাগরিব" to maghribMin,
            "ইশা" to ishaMin
        )
        val next = prayers.firstOrNull { it.second > nowMin }
        val (nextName, nextMin, diffMin) = if (next != null) {
            Triple(next.first, next.second, next.second - nowMin)
        } else {
            Triple("ফজর", fajrMin, (24 * 60 - nowMin) + fajrMin)
        }

        val hoursLeft = diffMin / 60
        val minsLeft = diffMin % 60
        val countdown = buildString {
            if (hoursLeft > 0) append("${toBengaliDigits(hoursLeft.toString())} ঘণ্টা ")
            append("${toBengaliDigits(minsLeft.toString())} মিনিট বাকি")
        }

        val monthNames = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val dayNames = listOf(
            "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"
        )
        val dayName = dayNames[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        val dateBn = "$dayName, ${toBengaliDigits(day.toString())} ${monthNames[month - 1]} ${toBengaliDigits(year.toString())}"

        return DailyPrayerTimes(
            dateBn = dateBn,
            fajr = formatTimeBn(fajrMin),
            sunrise = formatTimeBn(sunriseMin),
            dhuhr = formatTimeBn(dhuhrMin),
            asr = formatTimeBn(asrMin),
            maghrib = formatTimeBn(maghribMin),
            isha = formatTimeBn(ishaMin),
            sehriEnd = formatTimeBn((fajrMin - 5).coerceAtLeast(0)),
            iftar = formatTimeBn(maghribMin),
            jumuah = "১:১৫ অপরাহ্ণ",
            nextPrayerName = nextName,
            nextPrayerTime = formatTimeBn(nextMin),
            countdownText = countdown
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = darcsin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun midDay(jd: Double): Double {
        val (_, eqt) = sunPosition(jd + 0.5)
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(jd: Double, angle: Double, isMorning: Boolean): Double {
        val offset = if (isMorning) 0.25 else 0.75
        val (decl, _) = sunPosition(jd + offset)
        val noon = midDay(jd)
        val numerator = -dsin(angle) - dsin(decl) * dsin(LAT)
        val denominator = dcos(decl) * dcos(LAT)
        val ratio = (numerator / denominator).coerceIn(-1.0, 1.0)
        val t = (1.0 / 15.0) * darccos(ratio)
        return if (isMorning) noon - t else noon + t
    }

    private fun asrTime(jd: Double, shadowFactor: Double): Double {
        val (decl, _) = sunPosition(jd + 0.5)
        val angle = -darccot(shadowFactor + dtan(kotlin.math.abs(LAT - decl)))
        return sunAngleTime(jd, angle, isMorning = false)
    }

    private fun adjustTime(hours: Double): Double {
        return fixHour(hours + TIMEZONE_OFFSET - LNG / 15.0)
    }

    private fun toMinutes(hours: Double): Int {
        val total = kotlin.math.round(hours * 60.0).toInt()
        return ((total % 1440) + 1440) % 1440
    }

    private fun formatTimeBn(totalMinutes: Int): String {
        val h24 = (totalMinutes / 60) % 24
        val m = totalMinutes % 60
        val period = when {
            h24 < 5 -> "রাত"
            h24 < 12 -> "ভোর/সকাল"
            h24 < 16 -> "দুপুর"
            h24 < 18 -> "বিকাল"
            else -> "সন্ধ্যা/রাত"
        }
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val minStr = m.toString().padStart(2, '0')
        return "${toBengaliDigits("$h12:$minStr")} ($period)"
    }

    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(a: Double): Double {
        val r = a - 24.0 * floor(a / 24.0)
        return if (r < 0) r + 24.0 else r
    }

    private fun dtr(d: Double) = d * PI / 180.0
    private fun rtd(r: Double) = r * 180.0 / PI
    private fun dsin(d: Double) = sin(dtr(d))
    private fun dcos(d: Double) = cos(dtr(d))
    private fun dtan(d: Double) = tan(dtr(d))
    private fun darcsin(x: Double) = rtd(asin(x.coerceIn(-1.0, 1.0)))
    private fun darccos(x: Double) = rtd(acos(x.coerceIn(-1.0, 1.0)))
    private fun darctan2(y: Double, x: Double) = rtd(atan2(y, x))
    private fun darccot(x: Double) = rtd(atan(1.0 / x))
}

fun toBengaliDigits(input: String): String {
    val eng = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
    val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val sb = StringBuilder(input.length)
    for (ch in input) {
        val idx = eng.indexOf(ch)
        sb.append(if (idx >= 0) bn[idx] else ch)
    }
    return sb.toString()
}
