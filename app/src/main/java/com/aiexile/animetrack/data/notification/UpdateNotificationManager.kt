package com.aiexile.animetrack.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.await
import androidx.work.workDataOf
import com.aiexile.animetrack.AnimeTrackApp
import com.aiexile.animetrack.data.log.AppLogManager
import com.aiexile.animetrack.di.AppContainer
import com.aiexile.animetrack.domain.DailyUpdateReminder
import com.aiexile.animetrack.util.isUnaired
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object UpdateNotificationManager {
    private const val TAG = "Notification"
    internal const val WORK_NAME = "update_notification_daily"
    private const val TEST_WORK_NAME = "update_notification_test"
    private const val RECOVERY_WORK_NAME = "update_notification_recovery"
    private val lock = Mutex()
    private var scheduledAt: Long? = null

    /** 用应用作用域提交，避免设置页退出时只写入偏好却没排期。 */
    fun configure(context: Context, enabled: Boolean, hour: Int, minute: Int, fromCloud: Boolean = false): Job {
        val app = context.applicationContext as AnimeTrackApp
        // 在调用线程按操作顺序排队获取锁，实际读写切到 IO。
        return app.appScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                saveAndSchedule(app, enabled, hour, minute, fromCloud)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogManager.e(TAG, "更新本地提醒失败", e)
                requestRecovery(app)
            }
        }
    }

    internal suspend fun saveAndSchedule(
        context: Context, enabled: Boolean, hour: Int, minute: Int, fromCloud: Boolean = false
    ) = lock.withLock {
        withContext(Dispatchers.IO) {
            val settings = AppContainer.getSettingsRepository()
            // 网络响应可能比用户操作更晚，不能覆盖本机已保存的选择。
            if (fromCloud && settings.hasReminderSelection()) return@withContext
            val current = settings.dailyReminder()
            val reminder = current.withSelection(enabled, LocalTime.of(hour, minute), ZonedDateTime.now())
            settings.saveDailyReminder(reminder)
            if (enabled) refreshLocked(context, reminder) else cancel(context)
        }
    }

    /** 前台恢复、闹钟和 Worker 共用同一把锁；每次进入都以磁盘最新设置为准。 */
    internal suspend fun refresh(context: Context, foreground: Boolean = false) = lock.withLock {
        val reminder = AppContainer.getSettingsRepository().dailyReminder()
        if (reminder.enabled) refreshLocked(context, reminder, foreground)
        else if (!foreground) cancel(context)
    }

    private suspend fun refreshLocked(context: Context, reminder: DailyUpdateReminder, foreground: Boolean = false) {
        val now = ZonedDateTime.now()
        val next = reminder.nextTrigger(now).toInstant().toEpochMilli()
        // 同一进程反复回前台只检查漏发，系统广播、Worker 和冷启动仍重新排期。
        val reschedule = !foreground || scheduledAt != next
        if (reschedule) {
            scheduledAt = null
            scheduleAlarm(context, next)
        }
        try {
            if (reminder.isDue(now)) sendToday(context, now, test = false)
        } finally {
            // 今日查询失败也要保留后续排期。
            if (reschedule) scheduleWork(context, next)
        }
    }

    private fun scheduleAlarm(context: Context, next: Long) {
        // 非精确单次闹钟允许系统合并唤醒，无需申请精确闹钟权限。
        try {
            context.getSystemService(AlarmManager::class.java)
                .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, alarmIntent(context))
            scheduledAt = next
        } catch (e: RuntimeException) {
            AppLogManager.w(TAG, "系统闹钟排期失败，继续使用 WorkManager", e)
        }
    }

    private suspend fun scheduleWork(context: Context, next: Long) {
        // 沿用旧任务名，升级时就地替换旧的 24 小时间隔，避免取消正在执行的 Worker。
        val work = PeriodicWorkRequestBuilder<UpdateNotificationWorker>(24, TimeUnit.HOURS)
            .setNextScheduleTimeOverride(next)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, work).await()
    }

    private suspend fun sendToday(context: Context, now: ZonedDateTime, test: Boolean) {
        val day = now.toLocalDate()
        val settings = AppContainer.getSettingsRepository()
        if (!test && NotificationHelper.alreadyPosted(context, day)) {
            // 进程在 notify 后、写入日期前退出，仍可通过通知栏里的日期恢复。
            settings.recordReminderSent(day)
            return
        }
        val titles = AppContainer.getAnimeDatabase().animeDao().reminderEntries(day.dayOfWeek.value)
            .filterNot { isUnaired(it.airDate) }.map { it.title }
        if (titles.isEmpty()) {
            AppLogManager.i(TAG, "今日没有需要提醒的更新")
            return
        }
        if (ZonedDateTime.now().toLocalDate() != day) return
        if (NotificationHelper.showUpdateNotification(settings.localizedContext(context), titles, day, test) && !test) {
            settings.recordReminderSent(day)
        }
    }

    private fun alarmIntent(context: Context) = PendingIntent.getBroadcast(
        context, 0, Intent(context, UpdateNotificationReceiver::class.java).setAction(UpdateNotificationReceiver.ALARM),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun cancel(context: Context) {
        scheduledAt = null
        context.getSystemService(AlarmManager::class.java).cancel(alarmIntent(context))
        val work = WorkManager.getInstance(context)
        work.cancelUniqueWork(WORK_NAME)
        work.cancelUniqueWork(RECOVERY_WORK_NAME)
        work.cancelUniqueWork(TEST_WORK_NAME)
        NotificationHelper.cancel(context)
    }

    internal fun requestRecovery(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            RECOVERY_WORK_NAME, ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<UpdateNotificationWorker>().build()
        )
    }

    internal suspend fun runTest(context: Context) = lock.withLock {
        if (AppContainer.getSettingsRepository().dailyReminder().enabled) {
            sendToday(context, ZonedDateTime.now(), test = true)
        }
    }

    fun triggerTestNotification(context: Context) {
        val work = OneTimeWorkRequestBuilder<UpdateNotificationWorker>()
            .setInputData(workDataOf(UpdateNotificationWorker.TEST to true))
            .setInitialDelay(3, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(TEST_WORK_NAME, ExistingWorkPolicy.REPLACE, work)
    }
}
