package com.aiexile.animetrack.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.aiexile.animetrack.AnimeTrackApp
import com.aiexile.animetrack.BuildConfig
import com.aiexile.animetrack.data.log.AppLogManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/** 闹钟仅在开机后有效。重启、覆盖安装和时钟改变时按当前本地时间恢复。 */
class UpdateNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (BuildConfig.BENCHMARK_MODE) return
        when (intent.action) {
            ALARM, Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> Unit
            else -> return
        }
        val app = context.applicationContext as AnimeTrackApp
        val result = goAsync()
        app.appScope.launch {
            try {
                // 在广播处理时限内只读本地数据，超时交给持久任务继续。
                withTimeout(8_000) { UpdateNotificationManager.refresh(app) }
            } catch (e: Exception) {
                AppLogManager.w("Notification", "广播处理未完成，已请求补偿", e)
                UpdateNotificationManager.requestRecovery(app)
            } finally {
                result.finish()
            }
        }
    }

    internal companion object {
        const val ALARM = "com.aiexile.animetrack.DAILY_UPDATE"
    }
}
