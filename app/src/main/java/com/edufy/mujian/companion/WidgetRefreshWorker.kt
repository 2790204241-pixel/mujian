package com.edufy.mujian.companion

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * 保底刷新：即使主 App 没有在前台、也错过某次数据变化通知，
 * 每 30 分钟也会从 Room 重新读一次，刷新桌面卡片。
 */
class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        runCatching { WidgetUpdater.updateAll(applicationContext) }
        return Result.success()
    }
}

object WidgetRefreshScheduler {
    private const val WORK_NAME = "mujian_widget_refresh"

    fun ensureScheduled(context: Context) {
        val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(30, TimeUnit.MINUTES)
            .addTag("mujian-widget")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
