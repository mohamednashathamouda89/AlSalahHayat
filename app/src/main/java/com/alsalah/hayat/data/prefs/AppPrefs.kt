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

    fun loadWidgetDesign(target: WidgetTarget = WidgetTarget.HADITH_GLASS): WidgetDesignConfig {
        val p = target.prefPrefix
        val hasCustom = target == WidgetTarget.HADITH_GLASS || prefs.contains("${p}fill_mode")
        val fallbackPrefix = if (target == WidgetTarget.HADITH_PILL && prefs.contains("wdl_fill_mode")) "wdl_" else "wd_"
        val prefix = if (hasCustom) p else fallbackPrefix
        val defaultOrn = !target.isCompactDefault && target != WidgetTarget.HADITH_SQUARE
        return WidgetDesignConfig(
            bgEnabled = prefs.getBoolean("${prefix}bg_enabled", true),
            fillMode = WidgetFillMode.fromKey(prefs.getString("${prefix}fill_mode", "blur") ?: "blur"),
            bgColor = prefs.getInt("${prefix}bg_color", 0xFFFFFFFF.toInt()),
            blurOpacity = prefs.getInt("${prefix}blur_opacity", 18),
            gradientStart = prefs.getInt("${prefix}grad_start", 0xFF3144A8.toInt()),
            gradientEnd = prefs.getInt("${prefix}grad_end", 0xFF0E2A7A.toInt()),
            ornamentEnabled = prefs.getBoolean("${prefix}orn_enabled", defaultOrn),
            ornamentStyle = prefs.getInt("${prefix}orn_style", 2).coerceIn(0, 4),
            ornamentOpacity = prefs.getInt("${prefix}orn_opacity", 24),
            glassEnabled = prefs.getBoolean("${prefix}glass_enabled", true),
            liquidMode = LiquidGlassMode.fromKey(prefs.getString("${prefix}liquid_mode", "liquid") ?: "liquid"),
            glassOpacity = prefs.getInt("${prefix}glass_opacity", 100),
            highlightColor = prefs.getInt("${prefix}hl_color", 0xFFFFFFFF.toInt()),
            highlightStrength = prefs.getInt("${prefix}hl_strength", 90),
            highlightThickness = prefs.getInt("${prefix}hl_thickness", 70),
            fontChoice = ArabicFontChoice.fromKey(prefs.getString("${prefix}font", "el_messiri") ?: "el_messiri"),
            fontSizePercent = prefs.getInt("${prefix}font_size", 100).coerceIn(30, 200),
            textHAlign = TextHAlign.fromKey(prefs.getString("${prefix}h_align", "center") ?: "center"),
            textVAlign = TextVAlign.fromKey(prefs.getString("${prefix}v_align", "center") ?: "center"),
            showProphetPrefix = prefs.getBoolean("${prefix}show_prefix", true),
            showSource = prefs.getBoolean("${prefix}show_source", true),
            sourcePosX = prefs.getInt("${prefix}src_x", 6).coerceIn(0, 100),
            sourcePosY = prefs.getInt("${prefix}src_y", 82).coerceIn(0, 100),
            advancedEnabled = prefs.getBoolean("${prefix}adv_enabled", true),
            paddingPercent = prefs.getInt("${prefix}padding", 5),
            cornersPercent = prefs.getInt("${prefix}corners", 85),
            shape = WidgetShape.fromKey(prefs.getString("${prefix}shape", "rounded") ?: "rounded"),
            tapAction = WidgetTapAction.fromKey(prefs.getString("${prefix}tap_action", "next") ?: "next")
        )
    }

    fun saveWidgetDesign(c: WidgetDesignConfig, target: WidgetTarget = WidgetTarget.HADITH_GLASS) {
        val p = target.prefPrefix
        prefs.edit()
            .putBoolean("${p}bg_enabled", c.bgEnabled)
            .putString("${p}fill_mode", c.fillMode.key)
            .putInt("${p}bg_color", c.bgColor)
            .putInt("${p}blur_opacity", c.blurOpacity)
            .putInt("${p}grad_start", c.gradientStart)
            .putInt("${p}grad_end", c.gradientEnd)
            .putBoolean("${p}orn_enabled", c.ornamentEnabled)
            .putInt("${p}orn_style", c.ornamentStyle)
            .putInt("${p}orn_opacity", c.ornamentOpacity)
            .putBoolean("${p}glass_enabled", c.glassEnabled)
            .putString("${p}liquid_mode", c.liquidMode.key)
            .putInt("${p}glass_opacity", c.glassOpacity)
            .putInt("${p}hl_color", c.highlightColor)
            .putInt("${p}hl_strength", c.highlightStrength)
            .putInt("${p}hl_thickness", c.highlightThickness)
            .putString("${p}font", c.fontChoice.key)
            .putInt("${p}font_size", c.fontSizePercent.coerceIn(30, 200))
            .putString("${p}h_align", c.textHAlign.key)
            .putString("${p}v_align", c.textVAlign.key)
            .putBoolean("${p}show_prefix", c.showProphetPrefix)
            .putBoolean("${p}show_source", c.showSource)
            .putInt("${p}src_x", c.sourcePosX.coerceIn(0, 100))
            .putInt("${p}src_y", c.sourcePosY.coerceIn(0, 100))
            .putBoolean("${p}adv_enabled", c.advancedEnabled)
            .putInt("${p}padding", c.paddingPercent)
            .putInt("${p}corners", c.cornersPercent)
            .putString("${p}shape", c.shape.key)
            .putString("${p}tap_action", c.tapAction.key)
            .apply()
    }
}
