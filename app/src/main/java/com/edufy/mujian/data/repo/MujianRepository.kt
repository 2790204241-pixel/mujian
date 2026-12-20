package com.edufy.mujian.data.repo

import android.content.Context
import com.edufy.mujian.companion.WidgetUpdater
import com.edufy.mujian.data.local.CachedSubjectEntity
import com.edufy.mujian.data.local.CalendarCacheEntity
import com.edufy.mujian.data.local.EpisodeEntity
import com.edufy.mujian.data.local.MujianDatabase
import com.edufy.mujian.data.local.PlaybackEntity
import com.edufy.mujian.data.local.SearchHistoryEntity
import com.edufy.mujian.data.local.WatchEventEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.data.model.BgmCalendarDay
import com.edufy.mujian.data.model.BgmFilter
import com.edufy.mujian.data.model.BgmSearchBody
import com.edufy.mujian.data.model.BgmSearchResponse
import com.edufy.mujian.data.model.BgmSubject
import com.edufy.mujian.data.net.BgmApi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CalendarResult(
    val days: List<BgmCalendarDay>,
    val fromCache: Boolean,
    val updatedAt: Long
)

data class DetailResult(
    val subject: BgmSubject,
    val subjectFromCache: Boolean,
    val episodes: List<EpisodeEntity>,
    val episodesFromCache: Boolean
)

/**
 * 单一数据仓库：
 *  - 网络优先 + Room 缓存兜底（离线可看已经加载过的日历、详情和集数）
 *  - 追剧清单、观看进度、评分、备注、放映厅进度全部落 Room
 */
class MujianRepository(
    private val context: Context,
    private val db: MujianDatabase,
    private val api: BgmApi
) {
    private val gson = Gson()
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val watchlist: Flow<List<WatchlistEntity>> = db.watchlistDao().observeAll()
    val events: Flow<List<WatchEventEntity>> = db.watchEventDao().observeAll()
    val playbacks: Flow<List<PlaybackEntity>> = db.playbackDao().observeAll()
    val searchHistory: Flow<List<SearchHistoryEntity>> = db.searchHistoryDao().observeRecent(12)

    fun watchOne(id: Int): Flow<WatchlistEntity?> = db.watchlistDao().observeOne(id)
    fun episodesOf(id: Int): Flow<List<EpisodeEntity>> = db.episodeDao().observeBySubject(id)

    suspend fun loadCalendar(): CalendarResult {
        return try {
            val days = api.calendar()
            val now = System.currentTimeMillis()
            db.cacheDao().putCalendar(CalendarCacheEntity("calendar", gson.toJson(days), now))
            CalendarResult(days, fromCache = false, updatedAt = now)
        } catch (e: Exception) {
            val cache = db.cacheDao().getCalendar("calendar") ?: throw e
            val type = object : TypeToken<List<BgmCalendarDay>>() {}.type
            val days: List<BgmCalendarDay> = gson.fromJson(cache.json, type)
            CalendarResult(days, fromCache = true, updatedAt = cache.updatedAt)
        }
    }

    suspend fun search(keyword: String, types: List<Int>): BgmSearchResponse {
        val response = api.searchSubjects(
            limit = 24,
            offset = 0,
            body = BgmSearchBody(keyword = keyword, filter = BgmFilter(types))
        )
        db.searchHistoryDao().upsert(SearchHistoryEntity(keyword.trim(), System.currentTimeMillis()))
        return response
    }

    suspend fun removeSearchHistory(keyword: String) {
        db.searchHistoryDao().delete(keyword)
    }

    suspend fun clearSearchHistory() {
        db.searchHistoryDao().clear()
    }

    suspend fun loadDetail(id: Int): DetailResult {
        var subjectFromCache = false
        val subject: BgmSubject = try {
            val remote = api.subject(id)
            db.cacheDao().putSubject(CachedSubjectEntity(id, gson.toJson(remote), System.currentTimeMillis()))
            remote
        } catch (e: Exception) {
            val cache = db.cacheDao().getSubject(id) ?: throw e
            subjectFromCache = true
            gson.fromJson(cache.json, BgmSubject::class.java)
        }

        var episodesFromCache = false
        try {
            val remoteEpisodes = api.episodes(subjectId = id, type = 0, limit = 200).data
            if (remoteEpisodes.isNotEmpty()) {
                val old = db.episodeDao().getBySubject(id).associateBy { it.id }
                val mapped = remoteEpisodes.map { e ->
                    EpisodeEntity(
                        id = e.id,
                        subjectId = id,
                        sort = e.sort,
                        ep = e.ep,
                        name = e.name?.takeIf { it.isNotBlank() } ?: e.nameCn ?: "第 ${e.sort.toInt()} 集",
                        nameCn = e.nameCn,
                        airdate = e.airdate,
                        watched = old[e.id]?.watched == true
                    )
                }
                db.episodeDao().upsertAll(mapped)
            }
        } catch (e: Exception) {
            episodesFromCache = true
        }
        val localEpisodes = db.episodeDao().getBySubject(id)
        if (localEpisodes.isEmpty()) episodesFromCache = true
        return DetailResult(subject, subjectFromCache, localEpisodes, episodesFromCache)
    }

    private fun createWatch(subject: BgmSubject, status: String, now: Long): WatchlistEntity {
        return WatchlistEntity(
            subjectId = subject.id,
            name = subject.safeName,
            nameCn = subject.nameCn,
            summary = subject.summary,
            imageUrl = subject.poster,
            score = subject.safeScore,
            rank = subject.safeRank,
            epsTotal = subject.episodeTotal,
            platform = subject.platform,
            airDate = subject.date ?: subject.airDate,
            tags = subject.tagsList.take(6).joinToString(","),
            type = subject.type,
            status = status,
            userRating = 0,
            note = "",
            addedAt = now,
            updatedAt = now
        )
    }

    private fun mergeMetadata(existing: WatchlistEntity, s: BgmSubject): WatchlistEntity {
        return existing.copy(
            name = s.name?.takeIf { it.isNotBlank() } ?: existing.name,
            nameCn = s.nameCn?.takeIf { it.isNotBlank() } ?: existing.nameCn,
            summary = s.summary?.takeIf { it.isNotBlank() } ?: existing.summary,
            imageUrl = s.poster ?: existing.imageUrl,
            score = if (s.safeScore > 0) s.safeScore else existing.score,
            rank = s.safeRank ?: existing.rank,
            epsTotal = if (s.episodeTotal > 0) s.episodeTotal else existing.epsTotal,
            platform = s.platform ?: existing.platform,
            airDate = (s.date ?: s.airDate) ?: existing.airDate,
            tags = s.tagsList.takeIf { it.isNotEmpty() }?.take(6)?.joinToString(",") ?: existing.tags,
            type = if (s.type > 0) s.type else existing.type
        )
    }

    /** 伴生小组件与主 App 共用同一个 Room：任何会改变看板数据的写操作后都通知它刷新。 */
    private fun notifyCompanionWidget() {
        WidgetUpdater.requestRefresh(context)
    }

    /** 加入片单，或修改想看 / 在看 / 看过。 */
    suspend fun upsertStatus(subject: BgmSubject, status: String) {
        val now = System.currentTimeMillis()
        val existing = db.watchlistDao().get(subject.id)
        val item = if (existing == null) {
            createWatch(subject, status, now)
        } else {
            mergeMetadata(existing, subject).copy(status = status, updatedAt = now)
        }
        db.watchlistDao().upsert(item)
        notifyCompanionWidget()
    }

    /** 详情页拿到完整标签、简介之后，把片库中的旧元数据刷新一遍。 */
    suspend fun syncMetadata(subject: BgmSubject) {
        val existing = db.watchlistDao().get(subject.id) ?: return
        val merged = mergeMetadata(existing, subject)
        if (merged != existing) {
            db.watchlistDao().upsert(merged)
            notifyCompanionWidget()
        }
    }

    suspend fun removeFromWatchlist(subjectId: Int) {
        db.watchEventDao().deleteBySubject(subjectId)
        db.episodeDao().deleteBySubject(subjectId)
        db.watchlistDao().delete(subjectId)
        notifyCompanionWidget()
    }

    suspend fun setUserRating(subject: BgmSubject, rating: Int) {
        val now = System.currentTimeMillis()
        val existing = db.watchlistDao().get(subject.id) ?: run {
            val created = createWatch(subject, "WISH", now)
            db.watchlistDao().upsert(created)
            created
        }
        val merged = mergeMetadata(existing, subject).copy(
            userRating = rating.coerceIn(0, 10),
            updatedAt = now
        )
        db.watchlistDao().upsert(merged)
        notifyCompanionWidget()
    }

    suspend fun saveNote(subjectId: Int, note: String) {
        val existing = db.watchlistDao().get(subjectId) ?: return
        db.watchlistDao().upsert(existing.copy(note = note))
        notifyCompanionWidget()
    }

    /**
     * 勾选 / 取消某一集：
     *  - 首次勾选自动加入“在看”
     *  - 全部集数看完自动变为“看过”
     *  - 每次勾选写入一条观看事件，用于周报与连续打卡
     */
    suspend fun setEpisodeWatched(subject: BgmSubject, episode: EpisodeEntity, watched: Boolean) {
        val now = System.currentTimeMillis()
        if (watched) {
            var watch = db.watchlistDao().get(subject.id)
            if (watch == null) {
                watch = createWatch(subject, "DOING", now)
                db.watchlistDao().upsert(watch)
            }
            db.episodeDao().updateWatched(episode.id, true)
            if (db.watchEventDao().countByEpisode(episode.id) == 0) {
                db.watchEventDao().insert(
                    WatchEventEntity(
                        subjectId = subject.id,
                        epId = episode.id,
                        epSort = episode.sort,
                        watchedAt = now
                    )
                )
            }
            val total = subject.episodeTotal.takeIf { it > 0 } ?: watch.epsTotal
            val watchedCount = db.watchEventDao().countBySubject(subject.id)
            val nextStatus = when {
                total > 0 && watchedCount >= total -> "DONE"
                watch.status == "WISH" -> "DOING"
                else -> watch.status
            }
            if (nextStatus != watch.status) db.watchlistDao().setStatus(subject.id, nextStatus, now)
        } else {
            db.episodeDao().updateWatched(episode.id, false)
            db.watchEventDao().deleteByEpisode(episode.id)
            val watch = db.watchlistDao().get(subject.id)
            if (watch?.status == "DONE") db.watchlistDao().setStatus(subject.id, "DOING", now)
        }
        notifyCompanionWidget()
    }

    fun savePlaybackAsync(filmId: String, positionMs: Long, durationMs: Long) {
        if (filmId.isBlank()) return
        appScope.launch {
            db.playbackDao().upsert(
                PlaybackEntity(
                    filmId = filmId,
                    positionMs = positionMs.coerceAtLeast(0),
                    durationMs = durationMs.coerceAtLeast(0),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    /** 导出为 JSON 备份，存放在 cache/exports 下，通过 FileProvider 分享。 */
    suspend fun exportJson(): File = withContext(Dispatchers.IO) {
        val data = linkedMapOf<String, Any?>(
            "app" to "幕间",
            "student" to "鲁佳城 202405100114",
            "exportedAt" to System.currentTimeMillis(),
            "watchlist" to db.watchlistDao().getAll(),
            "episodes" to db.episodeDao().getAll(),
            "watchEvents" to db.watchEventDao().getAll(),
            "playback" to db.playbackDao().getAll()
        )
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(dir, "mujian_backup_$stamp.json")
        file.writeText(gson.toJson(data))
        file
    }
}
