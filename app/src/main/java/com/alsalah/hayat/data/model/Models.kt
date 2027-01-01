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

enum class WidgetFillMode(val key: String, val labelAr: String) {
    THEME("theme", "الثيم"),
    COLOR("color", "لون"),
    GRADIENT("gradient", "تدرج"),
    PHOTO("photo", "صورة"),
    BLUR("blur", "ضبابية");

    companion object {
        fun fromKey(key: String): WidgetFillMode =
            entries.firstOrNull { it.key == key } ?: BLUR
    }
}

enum class LiquidGlassMode(val key: String, val labelAr: String) {
    LIQUID("liquid", "زجاج سائل"),
    FROSTED("frosted", "ضبابي ناعم"),
    MINIMAL("minimal", "حافة خفيفة");

    companion object {
        fun fromKey(key: String): LiquidGlassMode =
            entries.firstOrNull { it.key == key } ?: LIQUID
    }
}

enum class WidgetShape(val key: String, val labelAr: String) {
    ROUNDED("rounded", "دائري الحواف"),
    SQUIRCLE("squircle", "ناعم"),
    SQUARE("square", "مربع");

    companion object {
        fun fromKey(key: String): WidgetShape =
            entries.firstOrNull { it.key == key } ?: ROUNDED
    }
}

enum class WidgetTapAction(val key: String, val labelAr: String) {
    NONE("none", "بدون"),
    NEXT("next", "الحديث التالي"),
    OPEN_APP("open", "فتح التطبيق");

    companion object {
        fun fromKey(key: String): WidgetTapAction =
            entries.firstOrNull { it.key == key } ?: NEXT
    }
}

enum class WidgetTarget(
    val key: String,
    val shortLabelAr: String,
    val fullLabelAr: String,
    val prefPrefix: String,
    val defaultWDp: Int,
    val defaultHDp: Int,
    val isCompactDefault: Boolean
) {
    HADITH_GLASS("glass", "حديث زجاجي (4×2)", "حديث زجاجي 4×2 (الرئيسية وLockStar)", "wd_", 320, 160, false),
    HADITH_TALL("tall", "حديث طويل (4×3)", "حديث طويل 4×3 (الرئيسية وLockStar)", "wdt_", 320, 260, false),
    HADITH_SQUARE("square", "حديث مربع (2×2)", "حديث مربع 2×2", "wds_", 170, 170, false),
    HADITH_LOCK("lock", "شاشة القفل (4×1)", "حديث شاشة القفل 4×1 (OneUI)", "wdl_", 320, 96, true),
    HADITH_PILL("pill", "شريط صغير (2×1)", "حديث شريط صغير 2×1 (OneUI)", "wdp_", 180, 72, true);

    companion object {
        fun fromKey(key: String): WidgetTarget =
            entries.firstOrNull { it.key == key } ?: HADITH_GLASS
    }
}

enum class TextHAlign(val key: String, val labelAr: String) {
    CENTER("center", "وسط"),
    START("start", "يمين"),
    END("end", "يسار");

    companion object {
        fun fromKey(key: String): TextHAlign =
            entries.firstOrNull { it.key == key } ?: CENTER
    }
}

enum class TextVAlign(val key: String, val labelAr: String) {
    TOP("top", "أعلى"),
    CENTER("center", "وسط"),
    BOTTOM("bottom", "أسفل");

    companion object {
        fun fromKey(key: String): TextVAlign =
            entries.firstOrNull { it.key == key } ?: CENTER
    }
}

enum class ArabicFontChoice(
    val key: String,
    val labelAr: String,
    val assetFile: String? = null,
    val fallbackSerif: Boolean = false,
    val fallbackBold: Boolean = false
) {
    EL_MESSIRI("el_messiri", "المسيري (فاخر بريميوم)", "el_messiri.ttf", fallbackSerif = true, fallbackBold = true),
    AMIRI_BOLD("amiri_bold", "الأميري العريض (فخم)", "amiri_bold.ttf", fallbackSerif = true, fallbackBold = true),
    AMIRI("amiri", "الأميري (نسخ فاخر)", "amiri_regular.ttf", fallbackSerif = true),
    MIRZA("mirza", "ميرزا (نسخ ملكي)", "mirza_bold.ttf", fallbackSerif = true, fallbackBold = true),
    SCHEHERAZADE("scheherazade", "شهرزاد (عثماني)", "scheherazade_new.ttf", fallbackSerif = true),
    AREF_RUQAA("aref_ruqaa", "عارف رقعة (مزخرف)", "aref_ruqaa.ttf", fallbackSerif = true),
    NOTO_NASKH("noto_naskh", "نسخ عربي أصيل", "noto_naskh.ttf", fallbackSerif = true),
    REEM_KUFI("reem_kufi", "ريم كوفي", "reem_kufi.ttf", fallbackBold = true),
    CHANGA("changa", "شانجا (عريض عصري)", "changa.ttf", fallbackBold = true),
    LATEEF("lateef", "لطيف (هادئ)", "lateef.ttf", fallbackSerif = true),
    CAIRO("cairo", "القاهرة (عصري)", "cairo.ttf"),
    TAJAWAL("tajawal", "تجوال (ناعم)", "tajawal.ttf"),
    READEX_PRO("readex_pro", "ريدكس برو", "readex_pro.ttf"),
    IBM_PLEX("ibm_plex", "آي بي إم بلكس", "ibm_plex_arabic.ttf"),
    ALMARAI("almarai", "المرعي (واضح)", "almarai.ttf"),
    SYSTEM_DEFAULT("default", "الخط الافتراضي", null),
    SYSTEM_SERIF("serif", "خط النظام الكلاسيكي", null, fallbackSerif = true),
    SYSTEM_BOLD("bold", "خط النظام العريض", null, fallbackBold = true);

    companion object {
        fun fromKey(key: String): ArabicFontChoice =
            entries.firstOrNull { it.key == key } ?: EL_MESSIRI
    }
}

data class WidgetDesignConfig(
    val bgEnabled: Boolean = true,
    val fillMode: WidgetFillMode = WidgetFillMode.BLUR,
    val bgColor: Int = 0xFFFFFFFF.toInt(),
    val blurOpacity: Int = 18,
    val gradientStart: Int = 0xFF3144A8.toInt(),
    val gradientEnd: Int = 0xFF0E2A7A.toInt(),
    val ornamentEnabled: Boolean = true,
    val ornamentStyle: Int = 2, // 0..4
    val ornamentOpacity: Int = 24,
    val glassEnabled: Boolean = true,
    val liquidMode: LiquidGlassMode = LiquidGlassMode.LIQUID,
    val glassOpacity: Int = 100,
    val highlightColor: Int = 0xFFFFFFFF.toInt(),
    val highlightStrength: Int = 90,
    val highlightThickness: Int = 70,
    val fontChoice: ArabicFontChoice = ArabicFontChoice.EL_MESSIRI,
    val fontSizePercent: Int = 100,
    val textHAlign: TextHAlign = TextHAlign.CENTER,
    val textVAlign: TextVAlign = TextVAlign.CENTER,
    val showProphetPrefix: Boolean = true,
    val showSource: Boolean = true,
    val sourcePosX: Int = 6,  // 0 = physical left edge, 100 = physical right edge
    val sourcePosY: Int = 82, // 0 = top edge, 100 = bottom edge
    val advancedEnabled: Boolean = true,
    val paddingPercent: Int = 5,
    val cornersPercent: Int = 85,
    val shape: WidgetShape = WidgetShape.ROUNDED,
    val tapAction: WidgetTapAction = WidgetTapAction.NEXT
)

enum class RotationMode(val key: String, val labelAr: String, val intervalMinutes: Long) {
    ON_UNLOCK("unlock", "مع كل قفل شاشة", 0L),
    EVERY_15M("15m", "كل 15 دقيقة", 15L),
    EVERY_30M("30m", "كل 30 دقيقة", 30L),
    HOURLY("60m", "كل ساعة", 60L),
    DAILY("daily", "يومياً", 1440L);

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
