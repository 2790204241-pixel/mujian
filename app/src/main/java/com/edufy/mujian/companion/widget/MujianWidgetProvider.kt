package com.edufy.mujian.companion.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import com.edufy.mujian.companion.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 伴生小组件的入口：AppWidgetProvider。
 *  - 系统触发 APPWIDGET_UPDATE（添加 / 调整大小 / 重启桌面）时刷新
 *  - 用户点击卡片上的“刷新”时接收 ACTION_REFRESH
 *  - 更新在 IO 线程完成，用 goAsync 保证广播返回后仍能写完 RemoteViews
 */
class MujianWidgetProvider : AppWidgetProvider() {

    private fun refreshAsync(context: Context) {
        val pending = goAsync()
        scope.launch {
            try {
                WidgetUpdater.updateAll(context.applicationContext)
            } catch (_: Exception) {
                // 更新器内部已经有错误卡片兜底；这里再兜一层，保证不会崩溃
            } finally {
                pending.finish()
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        refreshAsync(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WidgetUpdater.ACTION_REFRESH) {
            refreshAsync(context)
        }
    }

    override fun onEnabled(context: Context) {
        WidgetUpdater.requestRefresh(context)
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
