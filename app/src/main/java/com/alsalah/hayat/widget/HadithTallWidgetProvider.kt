package com.alsalah.hayat.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.alsalah.hayat.data.repo.ContentRepository

class HadithTallWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        WidgetUpdater.updateHadithTall(context, mgr)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetUpdater.updateHadithTall(context, appWidgetManager)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetUpdater.ACTION_NEXT_HADITH -> {
                ContentRepository.advanceHadith(context)
                WidgetUpdater.updateAll(context)
            }
            WidgetUpdater.ACTION_REFRESH_ALL -> WidgetUpdater.updateAll(context)
        }
    }
}
