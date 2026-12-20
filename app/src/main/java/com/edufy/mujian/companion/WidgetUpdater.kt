package com.edufy.mujian.companion

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.edufy.mujian.MainActivity
import com.edufy.mujian.R
import com.edufy.mujian.companion.widget.MujianWidgetProvider
import com.edufy.mujian.data.local.MujianDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 伴生模块的“更新器”：从主 App 的 Room 读取数据，构造 RemoteViews 并刷新所有小组件实例。
 * 读取失败时不崩溃，回退到一张带提示的错误卡片。
 */
object WidgetUpdater {
    const val ACTION_REFRESH = "com.edufy.mujian.companion.action.REFRESH"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 主 App 数据变化后调用；没有小组件实例时直接返回，不做无用查询。 */
    fun requestRefresh(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            runCatching { updateAll(appContext) }
        }
    }

    suspend fun updateAll(context: Context) = withContext(Dispatchers.IO) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, MujianWidgetProvider::class.java))
        if (ids.isEmpty()) return@withContext
        val views = runCatching {
            val db = MujianDatabase.get(context)
            val snapshot = WidgetSnapshotBuilder.build(
                items = db.watchlistDao().getAll(),
                events = db.watchEventDao().getAll()
            )
            buildViews(context, snapshot)
        }.getOrElse { buildErrorViews(context) }
        ids.forEach { id -> manager.updateAppWidget(id, views) }
    }

    private fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_mujian)
        views.setTextViewText(R.id.widget_doing_count, snapshot.doingCount.toString())
        views.setTextViewText(R.id.widget_week_count, snapshot.weekEpisodes.toString())
        views.setTextViewText(R.id.widget_streak_count, snapshot.streakDays.toString())
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        views.setTextViewText(R.id.widget_updated, "收藏 ${snapshot.totalCollected} 部 · $time")
        views.setTextViewText(
            R.id.widget_featured_title,
            if (snapshot.hasData) snapshot.featuredTitle.ifBlank { "我的追剧看板" } else "还没有追剧记录"
        )
        views.setTextViewText(
            R.id.widget_featured_progress,
            if (snapshot.hasData) WidgetSnapshotBuilder.progressText(snapshot)
            else "打开幕间，把想看的加进片单"
        )
        views.setProgressBar(R.id.widget_progress, 100, snapshot.progressPercent, false)
        bindActions(context, views)
        return views
    }

    private fun buildErrorViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_mujian)
        views.setTextViewText(R.id.widget_doing_count, "--")
        views.setTextViewText(R.id.widget_week_count, "--")
        views.setTextViewText(R.id.widget_streak_count, "--")
        views.setTextViewText(R.id.widget_updated, "数据读取失败")
        views.setTextViewText(R.id.widget_featured_title, "点按打开幕间重试")
        views.setTextViewText(R.id.widget_featured_progress, "小组件读取数据失败")
        views.setProgressBar(R.id.widget_progress, 100, 0, false)
        bindActions(context, views)
        return views
    }

    private fun bindActions(context: Context, views: RemoteViews) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_OPEN_TAB, "library")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            3001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPending)
        views.setOnClickPendingIntent(R.id.widget_open, openPending)

        val refreshIntent = Intent(context, MujianWidgetProvider::class.java).apply {
            action = ACTION_REFRESH
        }
        val refreshPending = PendingIntent.getBroadcast(
            context,
            3002,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_refresh, refreshPending)
    }
}
