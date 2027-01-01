package com.alsalah.hayat.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.alsalah.hayat.data.repo.ContentRepository

class HadithLockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        WidgetUpdater.updateHadithLock(context, mgr)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetUpdater.updateHadithLock(context, appWidgetManager)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetUpdater.ACTION_NEXT_HADITH -> {
                ContentRepository.advanceHadith(context)
                WidgetUpdater.updateHadithLock(context)
                WidgetUpdater.updateHadithGlass(context)
            }
            WidgetUpdater.ACTION_REFRESH_ALL -> WidgetUpdater.updateAll(context)
        }
    }
}
