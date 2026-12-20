package com.edufy.mujian.domain

import com.edufy.mujian.data.local.WatchEventEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.data.model.BgmCalendarDay
import com.edufy.mujian.data.model.BgmRating
import com.edufy.mujian.data.model.BgmSubject
import com.edufy.mujian.data.model.BgmWeekday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class TasteEngineTest {

    private fun watch(
        id: Int,
        status: String,
        rating: Int,
        tags: String
    ) = WatchlistEntity(
        subjectId = id,
        name = "title-$id",
        nameCn = null,
        summary = null,
        imageUrl = null,
        score = 8.0,
        rank = null,
        epsTotal = 12,
        platform = null,
        airDate = null,
        tags = tags,
        type = 2,
        status = status,
        userRating = rating,
        note = "",
        addedAt = 0L,
        updatedAt = 0L
    )

    private fun subject(
        id: Int,
        tags: List<String>,
        score: Double = 8.0,
        total: Int = 100
    ) = BgmSubject(
        id = id,
        type = 2,
        name = "subject-$id",
        metaTags = tags,
        rating = BgmRating(total = total, score = score)
    )

    @Test
    fun profileWeightsStatusRatingAndTags() {
        val profile = TasteEngine.buildProfile(
            listOf(
                watch(1, "DOING", 10, "悬疑,推理"),
                watch(2, "WISH", 2, "悬疑,治愈")
            )
        )
        assertTrue((profile.weights["悬疑"] ?: 0.0) > (profile.weights["推理"] ?: 0.0))
        assertEquals(1.0, profile.topTags.first().second, 1e-6)
    }

    @Test
    fun recommendPrefersMatchingTagAndSkipsOwned() {
        val profile = TasteEngine.buildProfile(listOf(watch(1, "DONE", 8, "悬疑,推理")))
        val days = listOf(
            BgmCalendarDay(
                weekday = BgmWeekday(id = 1),
                items = listOf(
                    subject(10, listOf("悬疑"), score = 7.0, total = 50),
                    subject(11, listOf("运动"), score = 9.5, total = 500),
                    subject(1, listOf("悬疑"), score = 9.9, total = 999)
                )
            )
        )
        val result = TasteEngine.recommend(profile, days, owned = setOf(1), limit = 5)
        assertEquals(listOf(10, 11), result.map { it.id })
    }

    @Test
    fun weeklyReportCountsStreakAndBars() {
        val zone = ZoneId.of("Asia/Shanghai")
        val today = LocalDate.of(2026, 12, 19)
        fun event(day: LocalDate, epId: Int) = WatchEventEntity(
            subjectId = 1,
            epId = epId,
            epSort = epId.toDouble(),
            watchedAt = day.atTime(20, 0).atZone(zone).toInstant().toEpochMilli()
        )
        val events = listOf(
            event(today, 1),
            event(today, 2),
            event(today.minusDays(1), 3),
            event(today.minusDays(2), 4),
            event(today.minusDays(6), 5)
        )
        val report = TasteEngine.computeWeekly(events, today, zone)
        assertEquals(7, report.bars.size)
        assertEquals(2, report.bars.last().count)
        assertEquals(5, report.weekEpisodes)
        assertEquals(120, report.estimatedMinutes)
        assertEquals(3, report.streakDays)
    }
}
