package com.alsalah.hayat.data.prayer

import com.alsalah.hayat.data.model.CalculationMethod
import com.alsalah.hayat.data.model.DayPrayerSchedule
import com.alsalah.hayat.data.model.PrayerEntry
import java.text.SimpleDateFormat
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

/**
 * Pure Kotlin astronomical prayer times calculator.
 * Zero network calls, zero ads, supports Egyptian General Authority of Survey
 * (default), Umm al-Qura, MWL, ISNA, and Karachi with optional per-prayer offsets.
 */
object PrayerTimesCalculator {

    fun calculateDay(
        lat: Double,
        lon: Double,
        tzId: String,
        method: CalculationMethod,
        cityName: String,
        offsets: Map<String, Int> = emptyMap(),
        nowMillis: Long = System.currentTimeMillis()
    ): DayPrayerSchedule {
        val tz = TimeZone.getTimeZone(tzId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val todayTimes = computeRawMinutes(cal, lat, lon, tz, method, offsets)
        val todayEntries = buildEntries(cal, todayTimes)

        // Pick next prayer
        var next = todayEntries.firstOrNull { it.epochMillis > nowMillis && it.id != "sunrise" }
        val finalEntries = if (next != null) {
            todayEntries.map { it.copy(isNext = it.id == next!!.id) }
        } else {
            // After Isha -> next prayer is tomorrow's Fajr
            val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val tomorrowTimes = computeRawMinutes(tomorrowCal, lat, lon, tz, method, offsets)
            val tomorrowEntries = buildEntries(tomorrowCal, tomorrowTimes)
            next = tomorrowEntries.first()
            todayEntries
        }

        val remaining = (next.epochMillis - nowMillis).coerceAtLeast(0L)
        val gregFmt = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar"))
        gregFmt.timeZone = tz
        val hijri = try {
            val hd = HijrahDate.now()
            val fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar"))
            "${fmt.format(hd)} هـ"
        } catch (_: Exception) {
            ""
        }

        return DayPrayerSchedule(
            entries = finalEntries,
            nextPrayer = next,
            remainingMillis = remaining,
            cityName = cityName,
            hijriDate = hijri,
            gregorianDate = gregFmt.format(cal.time)
        )
    }

    private fun buildEntries(baseCal: Calendar, raw: Map<String, Double>): List<PrayerEntry> {
        val order = listOf(
            "fajr" to "الفجر",
            "sunrise" to "الشروق",
            "dhuhr" to "الظهر",
            "asr" to "العصر",
            "maghrib" to "المغرب",
            "isha" to "العشاء"
        )
        val fmt = SimpleDateFormat("h:mm a", Locale("ar")).apply {
            timeZone = baseCal.timeZone
        }
        return order.map { (id, name) ->
            val mins = raw[id] ?: 0.0
            val rounded = mins.roundToInt()
            val pCal = (baseCal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, rounded)
            }
            PrayerEntry(
                id = id,
                nameAr = name,
                epochMillis = pCal.timeInMillis,
                timeFormatted = fmt.format(pCal.time)
            )
        }
    }

    private fun computeRawMinutes(
        cal: Calendar,
        lat: Double,
        lon: Double,
        tz: TimeZone,
        method: CalculationMethod,
        offsets: Map<String, Int>
    ): Map<String, Double> {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)
        val tzHours = tz.getOffset(cal.timeInMillis) / 3600000.0

        val midday = fixHour(12.0 - eqTime(jd))
        val dhuhrHours = midday + tzHours - lon / 15.0

        val sunriseDiff = sunAngleTime(jd, 0.833, lat)
        val fajrDiff = sunAngleTime(jd, method.fajrAngle, lat)
        val sunsetDiff = sunriseDiff

        val fajrHours = dhuhrHours - fajrDiff
        val sunriseHours = dhuhrHours - sunriseDiff
        val maghribHours = dhuhrHours + sunsetDiff

        val asrDiff = asrTime(jd, 1.0, lat) // Shafi'i / Standard (Egypt default)
        val asrHours = dhuhrHours + asrDiff

        val ishaHours = if (method.ishaIntervalMin > 0) {
            maghribHours + method.ishaIntervalMin / 60.0
        } else {
            dhuhrHours + sunAngleTime(jd, method.ishaAngle, lat)
        }

        return mapOf(
            "fajr" to fajrHours * 60.0 + (offsets["fajr"] ?: 0),
            "sunrise" to sunriseHours * 60.0 + (offsets["sunrise"] ?: 0),
            "dhuhr" to dhuhrHours * 60.0 + (offsets["dhuhr"] ?: 0),
            "asr" to asrHours * 60.0 + (offsets["asr"] ?: 0),
            "maghrib" to maghribHours * 60.0 + (offsets["maghrib"] ?: 0),
            "isha" to ishaHours * 60.0 + (offsets["isha"] ?: 0)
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
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqt = q / 15.0 - fixHour(ra)
        return decl to eqt
    }

    private fun eqTime(jd: Double): Double = sunPosition(jd).second

    private fun sunAngleTime(jd: Double, angle: Double, lat: Double): Double {
        val decl = sunPosition(jd).first
        val num = -sinDeg(angle) - sinDeg(decl) * sinDeg(lat)
        val den = cosDeg(decl) * cosDeg(lat)
        val cosH = (num / den).coerceIn(-1.0, 1.0)
        return acosDeg(cosH) / 15.0
    }

    private fun asrTime(jd: Double, factor: Double, lat: Double): Double {
        val decl = sunPosition(jd).first
        val angle = -acotDeg(factor + tanDeg(abs(lat - decl)))
        return sunAngleTime(jd, angle, lat)
    }

    private fun fixAngle(a: Double): Double = (a - 360.0 * floor(a / 360.0))
    private fun fixHour(h: Double): Double = (h - 24.0 * floor(h / 24.0))
    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun tanDeg(d: Double): Double = tan(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double): Double = Math.toDegrees(atan(1.0 / x))

    fun formatCountdown(remainingMillis: Long): String {
        val totalSec = (remainingMillis / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }
}
