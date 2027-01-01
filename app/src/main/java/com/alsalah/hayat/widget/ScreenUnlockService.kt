package com.alsalah.hayat.widget

import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.alsalah.hayat.AlSalahApp
import com.alsalah.hayat.MainActivity
import com.alsalah.hayat.R
import com.alsalah.hayat.data.repo.ContentRepository

/**
 * Ultra-low-battery optional service for true "new Hadith on every unlock" mode.
 * No timers, no polling, no wake locks: it simply registers a passive receiver for
 * ACTION_SCREEN_OFF, advances the Hadith index once per lock, and refreshes the
 * RemoteViews so a fresh Hadith is already waiting when the user turns the screen on.
 */
class ScreenUnlockService : Service() {
    private var receiverRegistered = false
    private var lastScreenOffMillis = 0L

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF) {
                val now = System.currentTimeMillis()
                if (now - lastScreenOffMillis < 3_000L) return
                lastScreenOffMillis = now
                ContentRepository.advanceHadith(context)
                WidgetUpdater.updateHadithGlass(context)
                WidgetUpdater.updateHadithLock(context)
                WidgetUpdater.updateHadithSquare(context)
                WidgetUpdater.updateHadithTall(context)
                WidgetUpdater.updateHadithPill(context)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val pi = PendingIntent.getActivity(
            this,
            901,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, AlSalahApp.CHANNEL_ROTATION)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("الصلاة حياة")
            .setContentText("تبديل الحديث تلقائياً مع كل قفل شاشة (موفّر للطاقة)")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setSilent(true)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
        startForeground(9001, notification)

        if (!receiverRegistered) {
            val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
            ContextCompat.registerReceiver(
                this,
                screenOffReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            receiverRegistered = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            try {
                unregisterReceiver(screenOffReceiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context) {
            val intent = Intent(context, ScreenUnlockService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ScreenUnlockService::class.java))
        }
    }
}
