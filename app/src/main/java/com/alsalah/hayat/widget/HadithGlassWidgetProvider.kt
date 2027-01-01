package com.alsalah.hayat.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository

class HadithGlassWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        WidgetUpdater.updateHadithGlass(context, mgr)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetUpdater.updateHadithGlass(context, appWidgetManager)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetUpdater.ACTION_NEXT_HADITH -> {
                ContentRepository.advanceHadith(context)
                WidgetUpdater.updateHadithGlass(context)
                WidgetUpdater.updateHadithLock(context)
            }
            WidgetUpdater.ACTION_TOGGLE_FAV_HADITH -> {
                val h = ContentRepository.getCurrentHadith(context)
                AppPrefs(context).toggleFavoriteHadith(h.id)
                WidgetUpdater.updateHadithGlass(context)
            }
            WidgetUpdater.ACTION_REFRESH_ALL -> WidgetUpdater.updateAll(context)
        }
    }
}
