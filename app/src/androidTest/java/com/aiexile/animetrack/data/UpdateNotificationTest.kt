package com.aiexile.animetrack.data

import android.app.Notification
import android.app.NotificationManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkManager
import com.aiexile.animetrack.data.notification.NotificationHelper
import com.aiexile.animetrack.data.notification.UpdateNotificationManager
import com.aiexile.animetrack.di.AppContainer
import com.aiexile.animetrack.domain.DailyUpdateReminder
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.AnimeStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/** 仅操作独立 startupcheck 包。普通调试包不会写入测试番剧或修改提醒。 */
@RunWith(AndroidJUnit4::class)
class UpdateNotificationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val settings get() = AppContainer.getSettingsRepository()
    private val dao get() = AppContainer.getAnimeDatabase().animeDao()
    private val manager get() = context.getSystemService(NotificationManager::class.java)
    private val scheduler = UpdateNotificationManager
    private val work get() = WorkManager.getInstance(context)
        .getWorkInfosForUniqueWorkFlow(UpdateNotificationManager.WORK_NAME)

    @Before fun isolatedPackageOnly() {
        assumeTrue(context.packageName.endsWith(".startupcheck"))
    }

    private suspend fun seed(day: LocalDate) {
        scheduler.saveAndSchedule(context, false, 9, 0)
        settings.saveDailyReminder(DailyUpdateReminder(false, LocalTime.of(9, 0)))
        withTimeout(5000) { while (NotificationHelper.alreadyPosted(context, day)) delay(50) }
        dao.deleteAllAnimes()
        val entry = Anime(
            title = "本地提醒测试", totalEpisodes = 12, watchedEpisodes = 1,
            status = AnimeStatus.WATCHING, rating = null, notes = "",
            airWeekday = day.dayOfWeek.value, airDate = day.minusDays(7).toString()
        )
        dao.insertAnimes(listOf(
            entry,
            entry.copy(title = "未开播", airDate = day.plusDays(7).toString()),
            entry.copy(title = "弃番", status = AnimeStatus.DROPPED),
            entry.copy(title = "完结", isFinished = true)
        ))
    }

    @Test fun scheduleChangesCloudRaceAndCancellation() = runBlocking {
        val target = ZonedDateTime.now().plusMinutes(45).withSecond(0).withNano(0)
        try {
            scheduler.saveAndSchedule(context, true, target.hour, target.minute)
            scheduler.saveAndSchedule(context, false, 1, 2, fromCloud = true)
            scheduler.refresh(context, foreground = true)
            val state = settings.dailyReminder()
            assertTrue(state.enabled)
            assertEquals(target.toLocalTime(), state.time)
            val request = work.first().single { !it.state.isFinished }
            assertEquals(target.toInstant().toEpochMilli(), request.nextScheduleTimeMillis)
        } finally {
            scheduler.saveAndSchedule(context, false, 9, 0)
        }
        withTimeout(5000) { work.first { list -> list.none { !it.state.isFinished } } }
        Unit
    }

    @Test fun rapidSelectionsKeepLastChoice() = runBlocking {
        val jobs = (0..9).map { i -> scheduler.configure(context, i % 2 == 0, 10, i) }
        jobs.forEach { it.join() }
        assertFalse(settings.dailyReminder().enabled)
        assertEquals(LocalTime.of(10, 9), settings.dailyReminder().time)
    }

    @Test fun blockedPermissionPreservesCatchUp() = runBlocking {
        assumeTrue(!NotificationHelper.canPost(context))
        seed(LocalDate.now())
        settings.saveDailyReminder(DailyUpdateReminder(true, LocalTime.MIDNIGHT))
        scheduler.refresh(context)
        assertTrue(settings.dailyReminder().isDue(ZonedDateTime.now()))
    }

    /** 紧接未授权用例，在系统授予通知权限后验证当日补发。 */
    @Test fun catchUpAfterPermissionGrant() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("checkCatchUp") == "true")
        check(NotificationHelper.canPost(context))
        assertTrue(settings.dailyReminder().isDue(ZonedDateTime.now()))
        scheduler.refresh(context, foreground = true)
        withTimeout(5000) { while (!NotificationHelper.alreadyPosted(context, LocalDate.now())) delay(50) }
        assertFalse(settings.dailyReminder().isDue(ZonedDateTime.now()))
    }

    @Test fun simultaneousTriggersAndDismissalOnlyNotifyOnce() = runBlocking {
        assumeTrue(NotificationHelper.canPost(context))
        val today = LocalDate.now()
        seed(today)
        try {
            settings.saveDailyReminder(DailyUpdateReminder(true, LocalTime.MIDNIGHT))
            coroutineScope {
                repeat(3) { launch(Dispatchers.IO) { scheduler.refresh(context) } }
            }
            withTimeout(5000) { while (!NotificationHelper.alreadyPosted(context, today)) delay(50) }
            val posted = manager.activeNotifications.single { it.id == NotificationHelper.NOTIFICATION_ID }
            val text = posted.notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
            assertTrue(text.contains("本地提醒测试"))
            assertFalse(text.contains("未开播") || text.contains("弃番") || text.contains("完结"))
            assertFalse(settings.dailyReminder().isDue(ZonedDateTime.now()))
            NotificationHelper.cancel(context)
            withTimeout(5000) { while (NotificationHelper.alreadyPosted(context, today)) delay(50) }
            scheduler.refresh(context, foreground = true)
            delay(300)
            assertFalse(NotificationHelper.alreadyPosted(context, today))
        } finally {
            scheduler.saveAndSchedule(context, false, 9, 0)
        }
    }

    /** 手工探针。仅传入 -e armReminder true 时安排下一分钟的提醒，供进程退出后验证。 */
    @Test fun armAfterProcessExit() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("armReminder") == "true")
        val target = ZonedDateTime.now().plusSeconds(75).withSecond(0).withNano(0)
        seed(target.toLocalDate())
        check(NotificationHelper.canPost(context))
        check(target.toLocalDate().toString() !in settings.dailyReminder().sentDates)
        scheduler.saveAndSchedule(context, true, target.hour, target.minute)
    }
}
