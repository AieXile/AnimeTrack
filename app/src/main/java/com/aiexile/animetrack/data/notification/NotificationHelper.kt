package com.aiexile.animetrack.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.aiexile.animetrack.MainActivity
import com.aiexile.animetrack.data.log.AppLogManager
import com.aiexile.animetrack.R
import java.time.LocalDate
import java.time.ZoneId

object NotificationHelper {

    private const val TAG = "Notification"

    internal const val CHANNEL_ID = "anime_update"
    internal const val NOTIFICATION_ID = 1001
    private const val TEST_ID = 1003
    private const val DATE = "update_notification_date"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.update_notif_anime_update),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.update_notif_anime_update_desc)
            setShowBadge(true)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        return context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(CHANNEL_ID)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    internal fun alreadyPosted(context: Context, date: LocalDate): Boolean =
        context.getSystemService(NotificationManager::class.java).activeNotifications.any {
            it.id == NOTIFICATION_ID && it.notification.extras.getString(DATE) == date.toString()
        }

    internal fun cancel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.cancel(NOTIFICATION_ID)
        manager.cancel(TEST_ID)
    }

    internal fun showUpdateNotification(
        context: Context, titles: List<String>, date: LocalDate, test: Boolean
    ): Boolean {
        if (titles.isEmpty()) return false
        createChannel(context)
        if (!canPost(context)) {
            AppLogManager.w(TAG, "通知权限或更新渠道已关闭，未标记今日已发送")
            return false
        }

        val title = context.getString(if (test) R.string.developer_test_notification else R.string.update_notif_today)
        val contentText = if (titles.size == 1) {
            context.getString(R.string.update_notif_single, titles.first())
        } else {
            val names = titles.take(5).joinToString(context.getString(R.string.update_notif_separator))
            context.getString(R.string.update_notif_multiple, titles.size, if (titles.size > 5) "$names…" else names)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.lucide_clapperboard)
            .setTimeoutAfter((date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                - System.currentTimeMillis()).coerceAtLeast(1L))
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(contentText)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notification.extras.putString(DATE, date.toString())
        return try {
            manager.notify(if (test) TEST_ID else NOTIFICATION_ID, notification)
            AppLogManager.i(TAG, "已提交通知（${titles.size} 部，test=$test）")
            true
        } catch (e: SecurityException) {
            AppLogManager.w(TAG, "系统拒绝通知，保留今日补发资格", e)
            false
        }
    }
}
