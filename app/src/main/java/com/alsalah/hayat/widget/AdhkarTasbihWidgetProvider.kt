package com.alsalah.hayat.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository

class AdhkarTasbihWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        WidgetUpdater.updateAdhkarTasbih(context, mgr)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val prefs = AppPrefs(context)
        when (intent.action) {
            WidgetUpdater.ACTION_TASBIH_TAP -> {
                prefs.tasbihCount = prefs.tasbihCount + 1
                WidgetUpdater.updateAdhkarTasbih(context)
            }
            WidgetUpdater.ACTION_TASBIH_RESET -> {
                prefs.tasbihCount = 0
                WidgetUpdater.updateAdhkarTasbih(context)
            }
            WidgetUpdater.ACTION_NEXT_DHIKR -> {
                ContentRepository.advanceWidgetDhikr(context)
                WidgetUpdater.updateAdhkarTasbih(context)
            }
            WidgetUpdater.ACTION_REFRESH_ALL -> WidgetUpdater.updateAdhkarTasbih(context)
        }
    }
}
