package com.alsalah.hayat

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class AlSalahApp : Application() {
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return

            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ADHAN,
                    "تنبيهات مواقيت الصلاة",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "إشعارات دقيقة عند دخول وقت كل صلاة"
                    enableVibration(true)
                }
            )

            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ADHKAR,
                    "تذكير الأذكار",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "تذكير لطيف بأذكار الصباح والمساء"
                }
            )

            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ROTATION,
                    "تحديث حديث شاشة القفل",
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    description = "إشعار صامت عند تفعيل وضع تغيير الحديث مع كل قفل شاشة"
                    setShowBadge(false)
                }
            )
        }
    }

    companion object {
        const val CHANNEL_ADHAN = "adhan_channel"
        const val CHANNEL_ADHKAR = "adhkar_channel"
        const val CHANNEL_ROTATION = "rotation_channel"
    }
}
