package com.alsalah.hayat.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.alsalah.hayat.data.prayer.PrayerTimesCalculator
import com.alsalah.hayat.data.prefs.AppPrefs
import java.util.Calendar

object PrayerAlarmScheduler {
    const val ACTION_PRAYER_ALARM = "com.alsalah.hayat.ACTION_PRAYER_ALARM"
    const val ACTION_ADHKAR_REMINDER = "com.alsalah.hayat.ACTION_ADHKAR_REMINDER"
    const val ACTION_HADITH_TICK = "com.alsalah.hayat.ACTION_HADITH_TICK"

    private const val REQ_NEXT_PRAYER = 1001
    private const val REQ_MORNING = 1002
    private const val REQ_EVENING = 1003
    private const val REQ_HADITH_TICK = 1004

    fun scheduleAll(context: Context) {
        val prefs = AppPrefs(context)
        if (prefs.adhanEnabled) {
            scheduleNextPrayerAlarm(context)
        } else {
            cancel(context, REQ_NEXT_PRAYER, ACTION_PRAYER_ALARM)
        }
        if (prefs.adhkarRemindersEnabled) {
            scheduleAdhkarReminder(context, REQ_MORNING, 6, 30, "أذكار الصباح", "ابدأ يومك بأذكار الصباح وبركة الذكر")
            scheduleAdhkarReminder(context, REQ_EVENING, 16, 45, "أذكار المساء", "لا تنسَ أذكار المساء لتحصين نفسك وقلبك")
        } else {
            cancel(context, REQ_MORNING, ACTION_ADHKAR_REMINDER)
            cancel(context, REQ_EVENING, ACTION_ADHKAR_REMINDER)
        }
        scheduleHadithRotation(context)
    }

    fun scheduleNextPrayerAlarm(context: Context) {
        val prefs = AppPrefs(context)
        val schedule = PrayerTimesCalculator.calculateDay(
            lat = prefs.cityLat,
            lon = prefs.cityLon,
            tzId = prefs.cityTz,
            method = prefs.calcMethod,
            cityName = prefs.cityName,
            offsets = prefs.getAllOffsets()
        )
        val next = schedule.nextPrayer
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_ALARM
            putExtra("prayer_name", next.nameAr)
            putExtra("prayer_time", next.timeFormatted)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_NEXT_PRAYER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val safeTriggerAt = next.epochMillis.coerceAtLeast(System.currentTimeMillis() + 60_000L)
        setExactOrFallback(context, safeTriggerAt, pi)
    }

    private fun scheduleAdhkarReminder(
        context: Context,
        reqCode: Int,
        hour: Int,
        minute: Int,
        title: String,
        body: String
    ) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_ADHKAR_REMINDER
            putExtra("title", title)
            putExtra("body", body)
            putExtra("req_code", reqCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
    }

    fun scheduleHadithRotation(context: Context) {
        val prefs = AppPrefs(context)
        val intervalMin = prefs.rotationMode.intervalMinutes
        if (intervalMin <= 0L) {
            cancel(context, REQ_HADITH_TICK, ACTION_HADITH_TICK)
            return
        }
        val triggerAt = System.currentTimeMillis() + intervalMin * 60_000L
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_HADITH_TICK
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_HADITH_TICK,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        // Non-wakeup RTC so Hadith rotation never wakes the screen or device from sleep
        am.setAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pi)
    }

    private fun setExactOrFallback(context: Context, triggerAt: Long, pi: PendingIntent) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun cancel(context: Context, reqCode: Int, action: String) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply { this.action = action }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        am.cancel(pi)
    }
}
