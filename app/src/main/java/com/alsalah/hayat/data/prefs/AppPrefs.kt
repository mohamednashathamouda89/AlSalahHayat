package com.alsalah.hayat.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.alsalah.hayat.data.model.CalculationMethod
import com.alsalah.hayat.data.model.GlassStyle
import com.alsalah.hayat.data.model.RotationMode

class AppPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("alsalah_prefs", Context.MODE_PRIVATE)

    var cityName: String
        get() = prefs.getString("city_name", "القاهرة") ?: "القاهرة"
        set(v) = prefs.edit().putString("city_name", v).apply()

    var cityLat: Double
        get() = prefs.getString("city_lat", "30.0444")?.toDoubleOrNull() ?: 30.0444
        set(v) = prefs.edit().putString("city_lat", v.toString()).apply()

    var cityLon: Double
        get() = prefs.getString("city_lon", "31.2357")?.toDoubleOrNull() ?: 31.2357
        set(v) = prefs.edit().putString("city_lon", v.toString()).apply()

    var cityTz: String
        get() = prefs.getString("city_tz", "Africa/Cairo") ?: "Africa/Cairo"
        set(v) = prefs.edit().putString("city_tz", v).apply()

    var calcMethod: CalculationMethod
        get() = CalculationMethod.fromKey(prefs.getString("calc_method", "EGYPT") ?: "EGYPT")
        set(v) = prefs.edit().putString("calc_method", v.key).apply()

    var glassStyle: GlassStyle
        get() = GlassStyle.fromKey(prefs.getString("glass_style", "dark") ?: "dark")
        set(v) = prefs.edit().putString("glass_style", v.key).apply()

    var rotationMode: RotationMode
        get() = RotationMode.fromKey(prefs.getString("rotation_mode", "unlock") ?: "unlock")
        set(v) = prefs.edit().putString("rotation_mode", v.key).apply()

    var screenOffListenerEnabled: Boolean
        get() = prefs.getBoolean("screen_off_enabled", false)
        set(v) = prefs.edit().putBoolean("screen_off_enabled", v).apply()

    var selectedHadithCategory: String
        get() = prefs.getString("hadith_cat", "الكل") ?: "الكل"
        set(v) = prefs.edit().putString("hadith_cat", v).apply()

    var currentHadithIndex: Int
        get() = prefs.getInt("hadith_index", 0)
        set(v) = prefs.edit().putInt("hadith_index", v).apply()

    var currentDhikrIndex: Int
        get() = prefs.getInt("dhikr_index", 0)
        set(v) = prefs.edit().putInt("dhikr_index", v).apply()

    var tasbihCount: Int
        get() = prefs.getInt("tasbih_count", 0)
        set(v) = prefs.edit().putInt("tasbih_count", v).apply()

    var adhanEnabled: Boolean
        get() = prefs.getBoolean("adhan_enabled", true)
        set(v) = prefs.edit().putBoolean("adhan_enabled", v).apply()

    var adhkarRemindersEnabled: Boolean
        get() = prefs.getBoolean("adhkar_reminders", true)
        set(v) = prefs.edit().putBoolean("adhkar_reminders", v).apply()

    var readerFontSizeSp: Float
        get() = prefs.getFloat("reader_font_sp", 22f)
        set(v) = prefs.edit().putFloat("reader_font_sp", v).apply()

    var favoriteHadithIds: Set<Int>
        get() = prefs.getStringSet("fav_hadiths", emptySet())
            ?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
        set(v) = prefs.edit().putStringSet("fav_hadiths", v.map { it.toString() }.toSet()).apply()

    fun toggleFavoriteHadith(id: Int): Boolean {
        val current = favoriteHadithIds.toMutableSet()
        val added = if (current.contains(id)) {
            current.remove(id)
            false
        } else {
            current.add(id)
            true
        }
        favoriteHadithIds = current
        return added
    }

    fun getPrayerOffset(id: String): Int = prefs.getInt("offset_$id", 0)
    fun setPrayerOffset(id: String, minutes: Int) =
        prefs.edit().putInt("offset_$id", minutes.coerceIn(-30, 30)).apply()

    fun getAllOffsets(): Map<String, Int> = mapOf(
        "fajr" to getPrayerOffset("fajr"),
        "sunrise" to getPrayerOffset("sunrise"),
        "dhuhr" to getPrayerOffset("dhuhr"),
        "asr" to getPrayerOffset("asr"),
        "maghrib" to getPrayerOffset("maghrib"),
        "isha" to getPrayerOffset("isha")
    )
}
