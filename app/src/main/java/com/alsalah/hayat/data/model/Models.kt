package com.alsalah.hayat.data.model

data class Hadith(
    val id: Int,
    val text: String,
    val category: String,
    val source: String,
    val narrator: String
)

data class DhikrItem(
    val text: String,
    val count: Int,
    val virtue: String
)

data class AdhkarCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<DhikrItem>
)

data class CityInfo(
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    val tz: String,
    val method: String
)

enum class CalculationMethod(
    val key: String,
    val labelAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMin: Int = 0
) {
    EGYPT("EGYPT", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    UMM_AL_QURA("UMM_AL_QURA", "أم القرى (مكة المكرمة)", 18.5, 0.0, 90),
    MWL("MWL", "رابطة العالم الإسلامي", 18.0, 17.0),
    ISNA("ISNA", "أمريكا الشمالية (ISNA)", 15.0, 15.0),
    KARACHI("KARACHI", "كراتشي", 18.0, 18.0);

    companion object {
        fun fromKey(key: String): CalculationMethod =
            entries.firstOrNull { it.key == key } ?: EGYPT
    }
}

enum class GlassStyle(val key: String, val labelAr: String) {
    DARK("dark", "زجاج داكن"),
    EMERALD("emerald", "زجاج زمردي"),
    LIGHT("light", "زجاج فاتح"),
    TRANSPARENT("transparent", "شفاف لشاشة القفل");

    companion object {
        fun fromKey(key: String): GlassStyle =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class RotationMode(val key: String, val labelAr: String, val intervalMinutes: Long) {
    ON_UNLOCK("unlock", "مع كل قفل/فتح للشاشة (موصى به)", 0L),
    EVERY_15M("15m", "كل 15 دقيقة", 15L),
    EVERY_30M("30m", "كل 30 دقيقة", 30L),
    HOURLY("60m", "كل ساعة", 60L),
    DAILY("daily", "حديث يومي", 1440L);

    companion object {
        fun fromKey(key: String): RotationMode =
            entries.firstOrNull { it.key == key } ?: ON_UNLOCK
    }
}

data class PrayerEntry(
    val id: String,
    val nameAr: String,
    val epochMillis: Long,
    val timeFormatted: String,
    val isNext: Boolean = false
)

data class DayPrayerSchedule(
    val entries: List<PrayerEntry>,
    val nextPrayer: PrayerEntry,
    val remainingMillis: Long,
    val cityName: String,
    val hijriDate: String,
    val gregorianDate: String
)
