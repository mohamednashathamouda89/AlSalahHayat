package com.alsalah.hayat.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.alsalah.hayat.AlSalahApp
import com.alsalah.hayat.MainActivity
import com.alsalah.hayat.R
import com.alsalah.hayat.data.prefs.AppPrefs
import com.alsalah.hayat.data.repo.ContentRepository
import com.alsalah.hayat.widget.ScreenUnlockService
import com.alsalah.hayat.widget.WidgetUpdater

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            PrayerAlarmScheduler.ACTION_PRAYER_ALARM -> {
                val prayerName = intent.getStringExtra("prayer_name") ?: "الصلاة"
                val prayerTime = intent.getStringExtra("prayer_time") ?: ""
                showNotification(
                    context = context,
                    channelId = AlSalahApp.CHANNEL_ADHAN,
                    notifId = 2001,
                    title = "حان الآن موعد صلاة $prayerName",
                    body = if (prayerTime.isNotEmpty()) "الساعة $prayerTime • الصلاة حياة" else "حيّ على الصلاة، حيّ على الفلاح"
                )
                WidgetUpdater.updateAll(context)
                PrayerAlarmScheduler.scheduleNextPrayerAlarm(context)
            }

            PrayerAlarmScheduler.ACTION_ADHKAR_REMINDER -> {
                val title = intent.getStringExtra("title") ?: "تذكير بالأذكار"
                val body = intent.getStringExtra("body") ?: "لا تنسَ وردك اليومي من الذكر"
                val reqCode = intent.getIntExtra("req_code", 2002)
                showNotification(
                    context = context,
                    channelId = AlSalahApp.CHANNEL_ADHKAR,
                    notifId = 2000 + reqCode,
                    title = title,
                    body = body
                )
                PrayerAlarmScheduler.scheduleAll(context)
            }

            PrayerAlarmScheduler.ACTION_HADITH_TICK -> {
                ContentRepository.advanceHadith(context)
                WidgetUpdater.updateAll(context)
                PrayerAlarmScheduler.scheduleHadithRotation(context)
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                PrayerAlarmScheduler.scheduleAll(context)
                WidgetUpdater.updateAll(context)
                val prefs = AppPrefs(context)
                if (prefs.screenOffListenerEnabled) {
                    ScreenUnlockService.start(context)
                }
            }
        }
    }

    private fun showNotification(
        context: Context,
        channelId: String,
        notifId: Int,
        title: String,
        body: String
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        try {
            nm.notify(notifId, notification)
        } catch (_: SecurityException) {
            // Notification permission not granted yet
        }
    }
}
