package com.alsalah.hayat.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.alsalah.hayat.data.model.*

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

    fun loadWidgetDesign(): WidgetDesignConfig = WidgetDesignConfig(
        bgEnabled = prefs.getBoolean("wd_bg_enabled", true),
        fillMode = WidgetFillMode.fromKey(prefs.getString("wd_fill_mode", "blur") ?: "blur"),
        bgColor = prefs.getInt("wd_bg_color", 0xFFFFFFFF.toInt()),
        blurOpacity = prefs.getInt("wd_blur_opacity", 18),
        gradientStart = prefs.getInt("wd_grad_start", 0xFF3144A8.toInt()),
        gradientEnd = prefs.getInt("wd_grad_end", 0xFF0E2A7A.toInt()),
        ornamentEnabled = prefs.getBoolean("wd_orn_enabled", true),
        ornamentStyle = prefs.getInt("wd_orn_style", 2).coerceIn(0, 4),
        ornamentOpacity = prefs.getInt("wd_orn_opacity", 24),
        glassEnabled = prefs.getBoolean("wd_glass_enabled", true),
        liquidMode = LiquidGlassMode.fromKey(prefs.getString("wd_liquid_mode", "liquid") ?: "liquid"),
        glassOpacity = prefs.getInt("wd_glass_opacity", 100),
        highlightColor = prefs.getInt("wd_hl_color", 0xFFFFFFFF.toInt()),
        highlightStrength = prefs.getInt("wd_hl_strength", 90),
        highlightThickness = prefs.getInt("wd_hl_thickness", 70),
        fontChoice = ArabicFontChoice.fromKey(prefs.getString("wd_font", "el_messiri") ?: "el_messiri"),
        fontSizePercent = prefs.getInt("wd_font_size", 100).coerceIn(60, 160),
        textHAlign = TextHAlign.fromKey(prefs.getString("wd_h_align", "center") ?: "center"),
        textVAlign = TextVAlign.fromKey(prefs.getString("wd_v_align", "center") ?: "center"),
        showProphetPrefix = prefs.getBoolean("wd_show_prefix", true),
        showSource = prefs.getBoolean("wd_show_source", true),
        advancedEnabled = prefs.getBoolean("wd_adv_enabled", true),
        paddingPercent = prefs.getInt("wd_padding", 5),
        cornersPercent = prefs.getInt("wd_corners", 85),
        shape = WidgetShape.fromKey(prefs.getString("wd_shape", "rounded") ?: "rounded"),
        tapAction = WidgetTapAction.fromKey(prefs.getString("wd_tap_action", "next") ?: "next")
    )

    fun saveWidgetDesign(c: WidgetDesignConfig) {
        prefs.edit()
            .putBoolean("wd_bg_enabled", c.bgEnabled)
            .putString("wd_fill_mode", c.fillMode.key)
            .putInt("wd_bg_color", c.bgColor)
            .putInt("wd_blur_opacity", c.blurOpacity)
            .putInt("wd_grad_start", c.gradientStart)
            .putInt("wd_grad_end", c.gradientEnd)
            .putBoolean("wd_orn_enabled", c.ornamentEnabled)
            .putInt("wd_orn_style", c.ornamentStyle)
            .putInt("wd_orn_opacity", c.ornamentOpacity)
            .putBoolean("wd_glass_enabled", c.glassEnabled)
            .putString("wd_liquid_mode", c.liquidMode.key)
            .putInt("wd_glass_opacity", c.glassOpacity)
            .putInt("wd_hl_color", c.highlightColor)
            .putInt("wd_hl_strength", c.highlightStrength)
            .putInt("wd_hl_thickness", c.highlightThickness)
            .putString("wd_font", c.fontChoice.key)
            .putInt("wd_font_size", c.fontSizePercent.coerceIn(60, 160))
            .putString("wd_h_align", c.textHAlign.key)
            .putString("wd_v_align", c.textVAlign.key)
            .putBoolean("wd_show_prefix", c.showProphetPrefix)
            .putBoolean("wd_show_source", c.showSource)
            .putBoolean("wd_adv_enabled", c.advancedEnabled)
            .putInt("wd_padding", c.paddingPercent)
            .putInt("wd_corners", c.cornersPercent)
            .putString("wd_shape", c.shape.key)
            .putString("wd_tap_action", c.tapAction.key)
            .apply()
    }
}
