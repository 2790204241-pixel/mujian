package com.edufy.mujian.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<WatchlistEntity>>

    @Query("SELECT * FROM watchlist WHERE subjectId = :id")
    fun observeOne(id: Int): Flow<WatchlistEntity?>

    @Query("SELECT * FROM watchlist WHERE subjectId = :id")
    suspend fun get(id: Int): WatchlistEntity?

    @Query("SELECT * FROM watchlist ORDER BY updatedAt DESC")
    suspend fun getAll(): List<WatchlistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WatchlistEntity)

    @Query("UPDATE watchlist SET status = :status, updatedAt = :updatedAt WHERE subjectId = :id")
    suspend fun setStatus(id: Int, status: String, updatedAt: Long)

    @Query("DELETE FROM watchlist WHERE subjectId = :id")
    suspend fun delete(id: Int)

    @Query("SELECT COUNT(*) FROM watchlist WHERE status = :status")
    suspend fun countByStatus(status: String): Int
}

@Dao
interface EpisodeDao {
    @Query("SELECT * FROM episodes WHERE subjectId = :subjectId ORDER BY sort ASC, id ASC")
    fun observeBySubject(subjectId: Int): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE subjectId = :subjectId ORDER BY sort ASC, id ASC")
    suspend fun getBySubject(subjectId: Int): List<EpisodeEntity>

    @Query("SELECT * FROM episodes")
    suspend fun getAll(): List<EpisodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<EpisodeEntity>)

    @Query("UPDATE episodes SET watched = :watched WHERE id = :id")
    suspend fun updateWatched(id: Int, watched: Boolean)

    @Query("DELETE FROM episodes WHERE subjectId = :subjectId")
    suspend fun deleteBySubject(subjectId: Int)
}

@Dao
interface WatchEventDao {
    @Query("SELECT * FROM watch_events ORDER BY watchedAt DESC")
    fun observeAll(): Flow<List<WatchEventEntity>>

    @Query("SELECT * FROM watch_events ORDER BY watchedAt DESC")
    suspend fun getAll(): List<WatchEventEntity>

    @Query("SELECT COUNT(*) FROM watch_events WHERE epId = :epId")
    suspend fun countByEpisode(epId: Int): Int

    @Query("SELECT COUNT(*) FROM watch_events WHERE subjectId = :subjectId")
    suspend fun countBySubject(subjectId: Int): Int

    @Insert
    suspend fun insert(event: WatchEventEntity): Long

    @Query("DELETE FROM watch_events WHERE epId = :epId")
    suspend fun deleteByEpisode(epId: Int)

    @Query("DELETE FROM watch_events WHERE subjectId = :subjectId")
    suspend fun deleteBySubject(subjectId: Int)
}

@Dao
interface CacheDao {
    @Query("SELECT * FROM subject_cache WHERE subjectId = :id")
    suspend fun getSubject(id: Int): CachedSubjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSubject(item: CachedSubjectEntity)

    @Query("SELECT * FROM calendar_cache WHERE cacheKey = :key")
    suspend fun getCalendar(key: String): CalendarCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putCalendar(item: CalendarCacheEntity)
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE keyword = :keyword")
    suspend fun delete(keyword: String)

    @Query("DELETE FROM search_history")
    suspend fun clear()
}

@Dao
interface PlaybackDao {
    @Query("SELECT * FROM playback ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PlaybackEntity>>

    @Query("SELECT * FROM playback WHERE filmId = :filmId")
    fun observe(filmId: String): Flow<PlaybackEntity?>

    @Query("SELECT * FROM playback WHERE filmId = :filmId")
    suspend fun get(filmId: String): PlaybackEntity?

    @Query("SELECT * FROM playback")
    suspend fun getAll(): List<PlaybackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PlaybackEntity)
}
