package com.edufy.mujian.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 追剧清单：把网络条目“本地化”保存下来，离线也能浏览片库、修改状态与评分。
 */
@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val subjectId: Int,
    val name: String,
    val nameCn: String?,
    val summary: String?,
    val imageUrl: String?,
    val score: Double,
    val rank: Int?,
    val epsTotal: Int,
    val platform: String?,
    val airDate: String?,
    val tags: String,
    val type: Int,
    val status: String,
    val userRating: Int,
    val note: String,
    val addedAt: Long,
    val updatedAt: Long
) {
    val displayName: String get() = nameCn?.takeIf { it.isNotBlank() } ?: name
}

@Entity(tableName = "episodes", indices = [Index("subjectId")])
data class EpisodeEntity(
    @PrimaryKey val id: Int,
    val subjectId: Int,
    val sort: Double,
    val ep: Double?,
    val name: String,
    val nameCn: String?,
    val airdate: String?,
    val watched: Boolean
) {
    val displayName: String get() = nameCn?.takeIf { it.isNotBlank() } ?: name
    val sortLabel: String
        get() = if (sort % 1.0 == 0.0) sort.toInt().toString() else sort.toString()
}

@Entity(tableName = "watch_events", indices = [Index("subjectId"), Index(value = ["epId"], unique = true)])
data class WatchEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Int,
    val epId: Int,
    val epSort: Double,
    val watchedAt: Long
)

@Entity(tableName = "subject_cache")
data class CachedSubjectEntity(
    @PrimaryKey val subjectId: Int,
    val json: String,
    val updatedAt: Long
)

@Entity(tableName = "calendar_cache")
data class CalendarCacheEntity(
    @PrimaryKey val cacheKey: String,
    val json: String,
    val updatedAt: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val keyword: String,
    val searchedAt: Long
)

@Entity(tableName = "playback")
data class PlaybackEntity(
    @PrimaryKey val filmId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
)
