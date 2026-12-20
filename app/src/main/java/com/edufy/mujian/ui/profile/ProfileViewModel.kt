package com.edufy.mujian.ui.profile

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.work.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class SettingsState(
    val reminderEnabled: Boolean = true,
    val hour: Int = 21,
    val minute: Int = 0
)

data class ProfileStats(
    val collected: Int = 0,
    val watching: Int = 0,
    val done: Int = 0,
    val watchedEpisodes: Int = 0,
    val estimatedMinutes: Int = 0,
    val rated: Int = 0,
    val avgRating: Double = 0.0
)

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as MujianApplication).repository
    private val prefs = app.getSharedPreferences(ReminderScheduler.PREFS, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()

    val stats: StateFlow<ProfileStats> = combine(repo.watchlist, repo.events) { w, e ->
        val rated = w.map { it.userRating }.filter { it > 0 }
        ProfileStats(
            collected = w.size,
            watching = w.count { it.status == "DOING" },
            done = w.count { it.status == "DONE" },
            watchedEpisodes = e.size,
            estimatedMinutes = e.size * 24,
            rated = rated.size,
            avgRating = if (rated.isEmpty()) 0.0 else rated.average()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileStats())

    fun setReminderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(ReminderScheduler.KEY_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(reminderEnabled = enabled)
        ReminderScheduler.sync(getApplication(), reschedule = true)
    }

    fun setReminderHour(hour: Int) {
        prefs.edit().putInt(ReminderScheduler.KEY_HOUR, hour).apply()
        _settings.value = _settings.value.copy(hour = hour)
        if (_settings.value.reminderEnabled) {
            ReminderScheduler.sync(getApplication(), reschedule = true)
        }
    }

    /** 导出数据到缓存目录，回调在主线程执行。 */
    fun export(callback: (Result<File>) -> Unit) {
        viewModelScope.launch {
            val result = runCatching { repo.exportJson() }
            callback(result)
        }
    }

    private fun readSettings(): SettingsState = SettingsState(
        reminderEnabled = prefs.getBoolean(ReminderScheduler.KEY_ENABLED, true),
        hour = prefs.getInt(ReminderScheduler.KEY_HOUR, 21),
        minute = prefs.getInt(ReminderScheduler.KEY_MINUTE, 0)
    )
}
