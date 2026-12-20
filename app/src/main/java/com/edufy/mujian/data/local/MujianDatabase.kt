package com.edufy.mujian.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WatchlistEntity::class,
        EpisodeEntity::class,
        WatchEventEntity::class,
        CachedSubjectEntity::class,
        CalendarCacheEntity::class,
        SearchHistoryEntity::class,
        PlaybackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MujianDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun episodeDao(): EpisodeDao
    abstract fun watchEventDao(): WatchEventDao
    abstract fun cacheDao(): CacheDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun playbackDao(): PlaybackDao

    companion object {
        @Volatile
        private var INSTANCE: MujianDatabase? = null

        fun get(context: Context): MujianDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MujianDatabase::class.java,
                    "mujian.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
