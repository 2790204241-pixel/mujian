package com.edufy.mujian.domain

import com.edufy.mujian.data.local.WatchEventEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.data.model.BgmCalendarDay
import com.edufy.mujian.data.model.BgmSubject
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.ln

data class DayBar(
    val label: String,
    val date: LocalDate,
    val count: Int
)

data class WeeklyReport(
    val bars: List<DayBar>,
    val weekEpisodes: Int,
    val estimatedMinutes: Int,
    val streakDays: Int
)

data class TasteProfile(
    val weights: Map<String, Double>,
    val topTags: List<Pair<String, Double>>
)

/**
 * 纯 Kotlin 的业务逻辑模块（不依赖 Android）：
 *  1. 口味画像：把片库里条目的标签加权归一化
 *  2. 推荐排序：标签匹配 + 评分 + 热度
 *  3. 观影周报：最近 7 天柱状数据、连续打卡天数、预估观看时长
 */
object TasteEngine {

    fun buildProfile(items: List<WatchlistEntity>): TasteProfile {
        val weights = mutableMapOf<String, Double>()
        items.forEach { item ->
            val base = when (item.status) {
                "DOING" -> 1.6
                "DONE" -> 1.2
                else -> 0.8
            }
            val weight = base + item.userRating / 10.0
            item.tags.split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { tag ->
                weights[tag] = (weights[tag] ?: 0.0) + weight
            }
        }
        val max = weights.values.maxOrNull() ?: 0.0
        val normalized = if (max > 0.0) weights.mapValues { it.value / max } else emptyMap()
        val top = normalized.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }
        return TasteProfile(normalized, top)
    }

    fun recommend(
        profile: TasteProfile,
        days: List<BgmCalendarDay>,
        owned: Set<Int>,
        limit: Int = 8
    ): List<BgmSubject> {
        val pool = days.flatMap { it.items ?: emptyList() }.distinctBy { it.id }.filter { it.id !in owned }
        return pool.map { subject ->
            val tagScore = subject.tagsList.take(8).sumOf { profile.weights[it] ?: 0.0 }
            val normalizedTag = if (subject.tagsList.isEmpty()) 0.0 else {
                (tagScore / subject.tagsList.size.coerceAtLeast(1)).coerceIn(0.0, 1.0)
            }
            val ratingScore = (subject.safeScore / 10.0).coerceIn(0.0, 1.0)
            val popularity = (ln(1.0 + subject.ratingTotal.toDouble()) / 10.0).coerceIn(0.0, 1.0)
            val score = if (profile.weights.isEmpty()) {
                ratingScore * 0.65 + popularity * 0.35
            } else {
                normalizedTag * 0.6 + ratingScore * 0.25 + popularity * 0.15
            }
            subject to score
        }.sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    fun computeWeekly(
        events: List<WatchEventEntity>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): WeeklyReport {
        val dates = events.map { Instant.ofEpochMilli(it.watchedAt).atZone(zone).toLocalDate() }
        val counts = dates.groupingBy { it }.eachCount()
        val bars = (6 downTo 0).map { back ->
            val date = today.minusDays(back.toLong())
            DayBar(dayLabel(date), date, counts[date] ?: 0)
        }
        val start = today.minusDays(6)
        val weekEpisodes = events.count {
            Instant.ofEpochMilli(it.watchedAt).atZone(zone).toLocalDate() >= start
        }

        // 连续打卡：从今天或昨天开始向前数连续有观看记录的天数
        val daySet = counts.keys
        var cursor: LocalDate? = when {
            today in daySet -> today
            today.minusDays(1) in daySet -> today.minusDays(1)
            else -> null
        }
        var streak = 0
        while (cursor != null && cursor in daySet) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return WeeklyReport(
            bars = bars,
            weekEpisodes = weekEpisodes,
            estimatedMinutes = weekEpisodes * 24,
            streakDays = streak
        )
    }

    private fun dayLabel(date: LocalDate): String {
        return listOf("一", "二", "三", "四", "五", "六", "日")[date.dayOfWeek.value - 1]
    }
}
