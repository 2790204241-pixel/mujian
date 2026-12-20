package com.edufy.mujian.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.data.local.WatchEventEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.domain.TasteEngine
import com.edufy.mujian.domain.TasteProfile
import com.edufy.mujian.domain.WeeklyReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LibraryState(
    val items: List<WatchlistEntity> = emptyList(),
    val events: List<WatchEventEntity> = emptyList(),
    val perSubject: Map<Int, Int> = emptyMap(),
    val profile: TasteProfile = TasteProfile(emptyMap(), emptyList()),
    val weekly: WeeklyReport = WeeklyReport(emptyList(), 0, 0, 0)
) {
    val totalWatched: Int get() = events.size
    val estimatedMinutes: Int get() = events.size * 24
    val averageRating: Double
        get() {
            val rated = items.map { it.userRating }.filter { it > 0 }
            return if (rated.isEmpty()) 0.0 else rated.average()
        }

    fun count(status: String?): Int =
        if (status == null) items.size else items.count { it.status == status }
}

class LibraryViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as MujianApplication).repository

    private val _filter = MutableStateFlow("ALL")
    val filter: StateFlow<String> = _filter.asStateFlow()

    val state: StateFlow<LibraryState> = combine(repo.watchlist, repo.events) { w, e ->
        LibraryState(
            items = w,
            events = e,
            perSubject = e.groupingBy { it.subjectId }.eachCount(),
            profile = TasteEngine.buildProfile(w),
            weekly = TasteEngine.computeWeekly(e)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryState())

    fun setFilter(status: String) {
        _filter.value = status
    }
}
