package com.edufy.mujian.companion

import com.edufy.mujian.data.local.WatchEventEntity
import com.edufy.mujian.data.local.WatchlistEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class WidgetSnapshotTest {

    private val zone = ZoneId.of("Asia/Shanghai")
    private val today = LocalDate.of(2026, 12, 20)

    private fun item(
        id: Int,
        status: String,
        epsTotal: Int,
        updatedAt: Long,
        title: String = "作品$id"
    ) = WatchlistEntity(
        subjectId = id,
        name = title,
        nameCn = null,
        summary = null,
        imageUrl = null,
        score = 8.0,
        rank = null,
        epsTotal = epsTotal,
        platform = null,
        airDate = null,
        tags = "悬疑",
        type = 2,
        status = status,
        userRating = 0,
        note = "",
        addedAt = 0L,
        updatedAt = updatedAt
    )

    private fun event(subjectId: Int, epId: Int, day: LocalDate) = WatchEventEntity(
        subjectId = subjectId,
        epId = epId,
        epSort = epId.toDouble(),
        watchedAt = day.atTime(21, 0).atZone(zone).toInstant().toEpochMilli()
    )

    @Test
    fun emptyDataShowsEmptyHint() {
        val snapshot = WidgetSnapshotBuilder.build(emptyList(), emptyList(), today, zone)
        assertFalse(snapshot.hasData)
        assertEquals(0, snapshot.doingCount)
        assertEquals(0, snapshot.progressPercent)
        assertEquals("打开幕间，把想看的加进片单", WidgetSnapshotBuilder.progressText(snapshot))
    }

    @Test
    fun featuredPrefersDoingAndCountsWeeklyStats() {
        val items = listOf(
            item(1, "DOING", 24, 100L, "在看旧作品"),
            item(2, "DOING", 12, 200L, "在追新作品"),
            item(3, "WISH", 10, 300L, "只收藏的作品")
        )
        val events = listOf(
            event(2, 1, today),
            event(2, 2, today),
            event(2, 3, today.minusDays(1)),
            event(1, 4, today.minusDays(2))
        )
        val snapshot = WidgetSnapshotBuilder.build(items, events, today, zone)
        assertTrue(snapshot.hasData)
        assertEquals(2, snapshot.doingCount)
        assertEquals(3, snapshot.totalCollected)
        assertEquals(4, snapshot.weekEpisodes)
        assertEquals(3, snapshot.streakDays)
        assertEquals("在追新作品", snapshot.featuredTitle)
        assertEquals(3, snapshot.featuredWatched)
        assertEquals(12, snapshot.featuredTotal)
        assertEquals(25, snapshot.progressPercent)
        assertEquals("已看 3 / 12 集", WidgetSnapshotBuilder.progressText(snapshot))
    }

    @Test
    fun withoutDoingUsesLatestWishItem() {
        val items = listOf(
            item(1, "DONE", 12, 100L, "看过的作品"),
            item(2, "WISH", 8, 200L, "想看的作品")
        )
        val snapshot = WidgetSnapshotBuilder.build(items, emptyList(), today, zone)
        assertEquals(0, snapshot.doingCount)
        assertEquals("想看的作品", snapshot.featuredTitle)
        assertEquals("WISH", snapshot.featuredStatus)
        assertEquals(0, snapshot.progressPercent)
        assertEquals("想看 · 共 8 集", WidgetSnapshotBuilder.progressText(snapshot))
    }
}
