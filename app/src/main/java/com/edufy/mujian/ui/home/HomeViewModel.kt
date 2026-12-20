package com.edufy.mujian.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.data.local.PlaybackEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.data.model.BgmCalendarDay
import com.edufy.mujian.data.model.BgmSubject
import com.edufy.mujian.domain.TasteEngine
import com.edufy.mujian.domain.TasteProfile
import com.edufy.mujian.domain.WeeklyReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.ln

data class HomeState(
    val loading: Boolean = true,
    val error: String? = null,
    val fromCache: Boolean = false,
    val updatedAt: Long = 0L,
    val weekdays: List<String> = emptyList(),
    val selectedDayIndex: Int = 0,
    val hero: BgmSubject? = null,
    val dayItems: List<BgmSubject> = emptyList(),
    val weekTop: List<BgmSubject> = emptyList(),
    val recommendations: List<BgmSubject> = emptyList(),
    val watchlist: List<WatchlistEntity> = emptyList(),
    val report: WeeklyReport = WeeklyReport(emptyList(), 0, 0, 0),
    val totalWatched: Int = 0,
    val profile: TasteProfile = TasteProfile(emptyMap(), emptyList())
) {
    val doingCount: Int get() = watchlist.count { it.status == "DOING" }
    val ownedIds: Set<Int> get() = watchlist.map { it.subjectId }.toSet()
}

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as MujianApplication).repository
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    val playbacks: StateFlow<List<PlaybackEntity>> = repo.playbacks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var days: List<BgmCalendarDay> = emptyList()
    private var selectedDay = 0

    init {
        viewModelScope.launch {
            combine(repo.watchlist, repo.events) { w, e -> w to e }.collect { (w, e) ->
                _state.update {
                    it.copy(
                        watchlist = w,
                        report = TasteEngine.computeWeekly(e),
                        totalWatched = e.size
                    )
                }
                recompute()
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repo.loadCalendar() }
                .onSuccess { result ->
                    days = result.days
                    val today = LocalDate.now().dayOfWeek.value
                    val index = result.days.indexOfFirst { (it.weekday?.id ?: 0) == today }
                        .takeIf { it >= 0 } ?: 0
                    selectedDay = index
                    _state.update {
                        it.copy(
                            loading = false,
                            error = null,
                            fromCache = result.fromCache,
                            updatedAt = result.updatedAt,
                            weekdays = result.days.mapIndexed { i, day ->
                                weekdayShort(day.weekday?.id ?: (i + 1))
                            },
                            selectedDayIndex = index
                        )
                    }
                    recompute()
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = if (e is java.io.IOException) "网络开小差了，请检查网络后重试" else (e.message ?: "加载失败，请稍后再试")
                        )
                    }
                }
        }
    }

    fun selectDay(index: Int) {
        if (days.isEmpty()) return
        selectedDay = index.coerceIn(0, days.size - 1)
        _state.update { it.copy(selectedDayIndex = selectedDay) }
        recompute()
    }

    /** 首页快捷操作：一键加入“想看”。 */
    fun quickWish(subject: BgmSubject) {
        viewModelScope.launch { repo.upsertStatus(subject, "WISH") }
    }

    fun isOwned(subjectId: Int): Boolean = _state.value.watchlist.any { it.subjectId == subjectId }

    private fun recompute() {
        if (days.isEmpty()) return
        val current = _state.value
        val day = days.getOrNull(selectedDay.coerceIn(0, days.size - 1)) ?: return
        val items = day.items.sortedByDescending { popularity(it) }
        val allItems = days.flatMap { it.items ?: emptyList() }.distinctBy { it.id }
        val owned = current.watchlist.map { it.subjectId }.toSet()
        val profile = TasteEngine.buildProfile(current.watchlist)
        val recommendations = TasteEngine.recommend(profile, days, owned, 8)
        val weekTop = allItems
            .filter { it.ratingTotal > 0 }
            .sortedByDescending { it.safeScore * 0.7 + ln(1.0 + it.ratingTotal) * 0.3 }
            .take(5)
        _state.update {
            it.copy(
                dayItems = items,
                hero = items.firstOrNull(),
                weekTop = weekTop,
                recommendations = recommendations,
                profile = profile
            )
        }
    }

    private fun popularity(subject: BgmSubject): Double =
        subject.safeScore * 0.7 + ln(1.0 + subject.ratingTotal) * 0.3

    private fun weekdayShort(id: Int): String =
        listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
            .getOrElse((id - 1).coerceIn(0, 6)) { "周?" }
}
