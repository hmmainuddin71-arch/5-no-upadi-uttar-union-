package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class UnionNotificationHelper(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val noticesChannel = NotificationChannel(
                CHANNEL_NOTICES,
                "ইউনিয়ন নোটিশ ও আপডেট",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "৫নং উপাধি উত্তর ইউনিয়নের জরুরি নোটিশ ও অভিযোগ আপডেট"
            }
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                "নামাজের সময়সূচি সতর্কতা",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "দৈনিক নামাজের ওয়াক্ত শুরুর নোটিফিকেশন"
            }
            notificationManager.createNotificationChannel(noticesChannel)
            notificationManager.createNotificationChannel(prayerChannel)
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNoticeNotification(title: String, body: String, notificationId: Int = 1001) {
        if (!hasNotificationPermission()) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_NOTICES)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    fun showPrayerNotification(prayerName: String, timeText: String) {
        if (!hasNotificationPermission()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_PRAYER)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle("পরবর্তী নামাজ: $prayerName")
            .setContentText("সময়: $timeText — ৫নং উপাধি উত্তর ইউনিয়ন")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2001, notification)
    }

    companion object {
        const val CHANNEL_NOTICES = "union_notices_channel"
        const val CHANNEL_PRAYER = "union_prayer_channel"
    }
}
