package com.edufy.mujian.companion

import com.edufy.mujian.data.local.WatchEventEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.domain.TasteEngine
import java.time.LocalDate
import java.time.ZoneId

/**
 * 伴生小组件要展示的数据快照。
 * 这是一层纯 Kotlin 的“主 App 数据 → 桌面卡片”转换逻辑，可直接单元测试。
 */
data class WidgetSnapshot(
    val doingCount: Int = 0,
    val weekEpisodes: Int = 0,
    val streakDays: Int = 0,
    val totalCollected: Int = 0,
    val featuredTitle: String = "",
    val featuredStatus: String = "",
    val featuredWatched: Int = 0,
    val featuredTotal: Int = 0,
    val progressPercent: Int = 0,
    val hasData: Boolean = false
)

object WidgetSnapshotBuilder {

    /**
     * 规则：
     *  - 在看 / 本周已看 / 连续打卡 复用主 App 的 TasteEngine 周报口径；
     *  - 主推条目优先选最近更新的“在看”，没有在看时选最近更新的收藏条目；
     *  - 进度百分比 = 该条目的事件数 / 总集数（总集数未知时按 0 处理）。
     */
    fun build(
        items: List<WatchlistEntity>,
        events: List<WatchEventEntity>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): WidgetSnapshot {
        val report = TasteEngine.computeWeekly(events, today, zone)
        val doing = items.filter { it.status == "DOING" }
        val featured = doing.maxByOrNull { it.updatedAt } ?: items.maxByOrNull { it.updatedAt }
        val watched = if (featured == null) 0 else events.count { it.subjectId == featured.subjectId }
        val total = featured?.epsTotal ?: 0
        val percent = if (total > 0) {
            (watched.toFloat() / total.toFloat() * 100f).toInt().coerceIn(0, 100)
        } else 0
        return WidgetSnapshot(
            doingCount = doing.size,
            weekEpisodes = report.weekEpisodes,
            streakDays = report.streakDays,
            totalCollected = items.size,
            featuredTitle = featured?.displayName ?: "",
            featuredStatus = featured?.status ?: "",
            featuredWatched = watched,
            featuredTotal = total,
            progressPercent = percent,
            hasData = items.isNotEmpty()
        )
    }

    fun progressText(snapshot: WidgetSnapshot): String {
        if (!snapshot.hasData) return "打开幕间，把想看的加进片单"
        return when (snapshot.featuredStatus) {
            "DOING" -> if (snapshot.featuredTotal > 0) {
                "已看 ${snapshot.featuredWatched} / ${snapshot.featuredTotal} 集"
            } else {
                "已看 ${snapshot.featuredWatched} 集"
            }
            "WISH" -> if (snapshot.featuredTotal > 0) "想看 · 共 ${snapshot.featuredTotal} 集" else "想看"
            "DONE" -> if (snapshot.featuredTotal > 0) "看过 · 共 ${snapshot.featuredTotal} 集" else "看过"
            else -> "已看 ${snapshot.featuredWatched} 集"
        }
    }
}
