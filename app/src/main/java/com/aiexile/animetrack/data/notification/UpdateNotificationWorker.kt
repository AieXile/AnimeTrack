package com.aiexile.animetrack.data.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aiexile.animetrack.data.log.AppLogManager
import kotlinx.coroutines.CancellationException

class UpdateNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val test = inputData.getBoolean(TEST, false)
        return try {
            if (test) UpdateNotificationManager.runTest(applicationContext)
            else UpdateNotificationManager.refresh(applicationContext)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogManager.e("Notification", "本地更新提醒失败，第 ${runAttemptCount + 1} 次执行", e)
            if (!test && runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    internal companion object {
        const val TEST = "test_notification"
    }
}
