package com.alsalah.hayat.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.alsalah.hayat.MainActivity
import com.alsalah.hayat.R
import com.alsalah.hayat.data.model.GlassStyle
import com.alsalah.hayat.data.prayer.PrayerTimesCalculator
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository

object WidgetUpdater {
    const val ACTION_NEXT_HADITH = "com.alsalah.hayat.ACTION_NEXT_HADITH"
    const val ACTION_TOGGLE_FAV_HADITH = "com.alsalah.hayat.ACTION_TOGGLE_FAV_HADITH"
    const val ACTION_TASBIH_TAP = "com.alsalah.hayat.ACTION_TASBIH_TAP"
    const val ACTION_TASBIH_RESET = "com.alsalah.hayat.ACTION_TASBIH_RESET"
    const val ACTION_NEXT_DHIKR = "com.alsalah.hayat.ACTION_NEXT_DHIKR"
    const val ACTION_REFRESH_ALL = "com.alsalah.hayat.ACTION_REFRESH_ALL"

    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        updateHadithGlass(context, mgr)
        updateHadithLock(context, mgr)
        updateHadithSquare(context, mgr)
        updateHadithTall(context, mgr)
        updateHadithPill(context, mgr)
        updatePrayerTimes(context, mgr)
        updateAdhkarTasbih(context, mgr)
    }

    fun updateTarget(context: Context, target: com.alsalah.hayat.data.model.WidgetTarget) {
        val mgr = AppWidgetManager.getInstance(context)
        when (target) {
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_GLASS -> updateHadithGlass(context, mgr)
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_TALL -> updateHadithTall(context, mgr)
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_SQUARE -> updateHadithSquare(context, mgr)
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_LOCK -> updateHadithLock(context, mgr)
            com.alsalah.hayat.data.model.WidgetTarget.HADITH_PILL -> updateHadithPill(context, mgr)
        }
    }

    private fun backgroundRes(style: GlassStyle): Int = when (style) {
        GlassStyle.DARK -> R.drawable.bg_widget_glass_dark
        GlassStyle.EMERALD -> R.drawable.bg_widget_glass_emerald
        GlassStyle.LIGHT -> R.drawable.bg_widget_glass_light
        GlassStyle.TRANSPARENT -> R.drawable.bg_widget_glass_transparent
    }

    private fun primaryTextColor(style: GlassStyle): Int =
        if (style == GlassStyle.LIGHT) Color.parseColor("#0D1D1F") else Color.parseColor("#F4F7F6")

    private fun secondaryTextColor(style: GlassStyle): Int =
        if (style == GlassStyle.LIGHT) Color.parseColor("#3B5250") else Color.parseColor("#B5C7C4")

    private fun openAppIntent(context: Context, reqCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun broadcastIntent(
        context: Context,
        cls: Class<*>,
        action: String,
        reqCode: Int
    ): PendingIntent {
        val intent = Intent(context, cls).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun updateHadithGlass(context: Context, mgr: AppWidgetManager = AppWidgetManager.getInstance(context)) {
        val ids = mgr.getAppWidgetIds(ComponentName(context, HadithGlassWidgetProvider::class.java))
        if (ids.isEmpty()) return

        val prefs = AppPrefs(context)
        val config = prefs.loadWidgetDesign(com.alsalah.hayat.data.model.WidgetTarget.HADITH_GLASS)
        val hadith = ContentRepository.getCurrentHadith(context)
        val density = context.resources.displayMetrics.density

        ids.forEach { id ->
            val opts = mgr.getAppWidgetOptions(id)
            val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 320).coerceIn(140, 520)
            val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160).coerceIn(72, 420)
            val wPx = (wDp * density * 0.7f).toInt().coerceIn(360, 760)
            val hPx = (hDp * density * 0.7f).toInt().coerceIn(160, 560)

            val bmp = HadithGlassRenderer.renderWidgetBitmap(
                hadith = hadith,
                config = config,
                widthPx = wPx,
                heightPx = hPx,
                includePreviewBackdrop = false,
                compactLockMode = hDp < 95,
                context = context
            )

            val views = RemoteViews(context.packageName, R.layout.widget_hadith_glass).apply {
                setImageViewBitmap(R.id.iv_glass_card, bmp)
                when (config.tapAction) {
                    com.alsalah.hayat.data.model.WidgetTapAction.NEXT ->
                        setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, HadithGlassWidgetProvider::class.java, ACTION_NEXT_HADITH, 302)
                        )
                    com.alsalah.hayat.data.model.WidgetTapAction.OPEN_APP ->
                        setOnClickPendingIntent(R.id.widget_root, openAppIntent(context, 301))
                    com.alsalah.hayat.data.model.WidgetTapAction.NONE -> Unit
                }
            }
            mgr.updateAppWidget(id, views)
        }
    }

    fun updateHadithLock(context: Context, mgr: AppWidgetManager = AppWidgetManager.getInstance(context)) {
        val ids = mgr.getAppWidgetIds(ComponentName(context, HadithLockWidgetProvider::class.java))
        if (ids.isEmpty()) return

        val prefs = AppPrefs(context)
        val config = prefs.loadWidgetDesign(com.alsalah.hayat.data.model.WidgetTarget.HADITH_LOCK)
        val hadith = ContentRepository.getCurrentHadith(context)
        val density = context.resources.displayMetrics.density

        ids.forEach { id ->
            val opts = mgr.getAppWidgetOptions(id)
            val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 320).coerceIn(140, 520)
            val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 96).coerceIn(60, 260)
            val wPx = (wDp * density * 0.7f).toInt().coerceIn(380, 760)
            val hPx = (hDp * density * 0.7f).toInt().coerceIn(160, 400)

            val bmp = HadithGlassRenderer.renderWidgetBitmap(
                hadith = hadith,
                config = config,
                widthPx = wPx,
                heightPx = hPx,
                includePreviewBackdrop = false,
                compactLockMode = true,
                context = context
            )
            val views = RemoteViews(context.packageName, R.layout.widget_hadith_lock).apply {
                setImageViewBitmap(R.id.iv_glass_card, bmp)
                setOnClickPendingIntent(
                    R.id.widget_root,
                    broadcastIntent(context, HadithLockWidgetProvider::class.java, ACTION_NEXT_HADITH, 312)
                )
            }
            mgr.updateAppWidget(id, views)
        }
    }

    fun updateHadithSquare(context: Context, mgr: AppWidgetManager = AppWidgetManager.getInstance(context)) {
        updateSizedHadithWidget(
            context = context,
            mgr = mgr,
            providerClass = HadithSquareWidgetProvider::class.java,
            target = com.alsalah.hayat.data.model.WidgetTarget.HADITH_SQUARE,
            layoutRes = R.layout.widget_hadith_glass,
            defaultWDp = 170,
            defaultHDp = 170,
            compact = false,
            reqBase = 340
        )
    }

    fun updateHadithTall(context: Context, mgr: AppWidgetManager = AppWidgetManager.getInstance(context)) {
        updateSizedHadithWidget(
            context = context,
            mgr = mgr,
            providerClass = HadithTallWidgetProvider::class.java,
            target = com.alsalah.hayat.data.model.WidgetTarget.HADITH_TALL,
            layoutRes = R.layout.widget_hadith_glass,
            defaultWDp = 320,
            defaultHDp = 260,
            compact = false,
            reqBase = 350
        )
    }

    fun updateHadithPill(context: Context, mgr: AppWidgetManager = AppWidgetManager.getInstance(context)) {
        updateSizedHadithWidget(
            context = context,
            mgr = mgr,
            providerClass = HadithPillWidgetProvider::class.java,
            target = com.alsalah.hayat.data.model.WidgetTarget.HADITH_PILL,
            layoutRes = R.layout.widget_hadith_lock,
            defaultWDp = 180,
            defaultHDp = 72,
            compact = true,
            reqBase = 360
        )
    }

    private fun updateSizedHadithWidget(
        context: Context,
        mgr: AppWidgetManager,
        providerClass: Class<*>,
        target: com.alsalah.hayat.data.model.WidgetTarget,
        layoutRes: Int,
        defaultWDp: Int,
        defaultHDp: Int,
        compact: Boolean,
        reqBase: Int
    ) {
        val ids = mgr.getAppWidgetIds(ComponentName(context, providerClass))
        if (ids.isEmpty()) return

        val prefs = AppPrefs(context)
        val config = prefs.loadWidgetDesign(target)
        val hadith = ContentRepository.getCurrentHadith(context)
        val density = context.resources.displayMetrics.density

        ids.forEach { id ->
            val opts = mgr.getAppWidgetOptions(id)
            val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, defaultWDp).coerceIn(100, 560)
            val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, defaultHDp).coerceIn(48, 480)
            val wPx = (wDp * density * 0.7f).toInt().coerceIn(320, 760)
            val hPx = (hDp * density * 0.7f).toInt().coerceIn(130, 620)

            val bmp = HadithGlassRenderer.renderWidgetBitmap(
                hadith = hadith,
                config = config,
                widthPx = wPx,
                heightPx = hPx,
                includePreviewBackdrop = false,
                compactLockMode = compact || hDp < 95,
                context = context
            )
            val views = RemoteViews(context.packageName, layoutRes).apply {
                setImageViewBitmap(R.id.iv_glass_card, bmp)
                when (config.tapAction) {
                    com.alsalah.hayat.data.model.WidgetTapAction.NEXT ->
                        setOnClickPendingIntent(
                            R.id.widget_root,
                            broadcastIntent(context, providerClass, ACTION_NEXT_HADITH, reqBase + 1)
                        )
                    com.alsalah.hayat.data.model.WidgetTapAction.OPEN_APP ->
                        setOnClickPendingIntent(R.id.widget_root, openAppIntent(context, reqBase + 2))
                    com.alsalah.hayat.data.model.WidgetTapAction.NONE -> Unit
                }
            }
            mgr.updateAppWidget(id, views)
        }
    }

    fun updatePrayerTimes(context: Context, mgr: AppWidgetManager = AppWidgetManager.getInstance(context)) {
        val ids = mgr.getAppWidgetIds(ComponentName(context, PrayerTimesWidgetProvider::class.java))
        if (ids.isEmpty()) return

        val prefs = AppPrefs(context)
        val style = prefs.glassStyle
        val schedule = PrayerTimesCalculator.calculateDay(
            lat = prefs.cityLat,
            lon = prefs.cityLon,
            tzId = prefs.cityTz,
            method = prefs.calcMethod,
            cityName = prefs.cityName,
            offsets = prefs.getAllOffsets()
        )
        val byId = schedule.entries.associateBy { it.id }
        val pColor = primaryTextColor(style)
        val sColor = secondaryTextColor(style)
        val accentColor = Color.parseColor("#17D39A")

        fun shortTime(id: String): String =
            byId[id]?.timeFormatted?.replace(" ص", "")?.replace(" م", "") ?: "--:--"

        val views = RemoteViews(context.packageName, R.layout.widget_prayer_times).apply {
            setInt(R.id.widget_root, "setBackgroundResource", backgroundRes(style))
            val topLine = if (schedule.hijriDate.isNotBlank()) "${schedule.cityName} • ${schedule.hijriDate}" else schedule.cityName
            setTextViewText(R.id.tv_city_hijri, topLine)
            setTextViewText(R.id.tv_next_prayer_name, "الصلاة القادمة: ${schedule.nextPrayer.nameAr}")
            setTextColor(R.id.tv_next_prayer_name, pColor)
            setTextViewText(R.id.tv_next_prayer_time, schedule.nextPrayer.timeFormatted)

            val map = listOf(
                Triple("fajr", R.id.tv_lbl_fajr, R.id.tv_time_fajr),
                Triple("dhuhr", R.id.tv_lbl_dhuhr, R.id.tv_time_dhuhr),
                Triple("asr", R.id.tv_lbl_asr, R.id.tv_time_asr),
                Triple("maghrib", R.id.tv_lbl_maghrib, R.id.tv_time_maghrib),
                Triple("isha", R.id.tv_lbl_isha, R.id.tv_time_isha)
            )
            map.forEach { (id, lblRes, timeRes) ->
                val isNext = schedule.nextPrayer.id == id
                setTextViewText(timeRes, shortTime(id))
                setTextColor(lblRes, if (isNext) accentColor else sColor)
                setTextColor(timeRes, if (isNext) accentColor else pColor)
            }
            setOnClickPendingIntent(R.id.widget_root, openAppIntent(context, 321))
        }
        ids.forEach { mgr.updateAppWidget(it, views) }
    }

    fun updateAdhkarTasbih(context: Context, mgr: AppWidgetManager = AppWidgetManager.getInstance(context)) {
        val ids = mgr.getAppWidgetIds(ComponentName(context, AdhkarTasbihWidgetProvider::class.java))
        if (ids.isEmpty()) return

        val prefs = AppPrefs(context)
        val dhikr = ContentRepository.getCurrentWidgetDhikr(context)
        val count = prefs.tasbihCount

        val views = RemoteViews(context.packageName, R.layout.widget_adhkar_tasbih).apply {
            setInt(R.id.widget_root, "setBackgroundResource", backgroundRes(prefs.glassStyle))
            setTextViewText(R.id.tv_dhikr_text, dhikr)
            setTextColor(R.id.tv_dhikr_text, primaryTextColor(prefs.glassStyle))
            setTextViewText(R.id.tv_tasbih_count, count.toString())
            setOnClickPendingIntent(
                R.id.widget_root,
                broadcastIntent(context, AdhkarTasbihWidgetProvider::class.java, ACTION_TASBIH_TAP, 331)
            )
            setOnClickPendingIntent(
                R.id.tv_tasbih_count,
                broadcastIntent(context, AdhkarTasbihWidgetProvider::class.java, ACTION_TASBIH_TAP, 332)
            )
            setOnClickPendingIntent(
                R.id.btn_reset_tasbih,
                broadcastIntent(context, AdhkarTasbihWidgetProvider::class.java, ACTION_TASBIH_RESET, 333)
            )
            setOnClickPendingIntent(
                R.id.btn_next_dhikr,
                broadcastIntent(context, AdhkarTasbihWidgetProvider::class.java, ACTION_NEXT_DHIKR, 334)
            )
        }
        ids.forEach { mgr.updateAppWidget(it, views) }
    }
}
