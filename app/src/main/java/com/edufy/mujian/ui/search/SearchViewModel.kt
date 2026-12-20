package com.edufy.mujian.ui.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.data.local.SearchHistoryEntity
import com.edufy.mujian.data.model.BgmSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SearchType(val label: String, val types: List<Int>) {
    ALL("全部", listOf(2, 6)),
    ANIME("动画", listOf(2)),
    REAL("影视", listOf(6))
}

data class SearchState(
    val query: String = "",
    val type: SearchType = SearchType.ALL,
    val loading: Boolean = false,
    val searched: Boolean = false,
    val results: List<BgmSubject> = emptyList(),
    val total: Int = 0,
    val error: String? = null
)

class SearchViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as MujianApplication).repository
    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    val history: StateFlow<List<SearchHistoryEntity>> = repo.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateQuery(value: String) {
        _state.update { it.copy(query = value) }
    }

    fun setType(type: SearchType) {
        _state.update { it.copy(type = type) }
        if (_state.value.query.isNotBlank() && _state.value.searched) search()
    }

    fun search(keyword: String = _state.value.query) {
        val q = keyword.trim()
        if (q.isEmpty()) return
        _state.update { it.copy(query = q, loading = true, error = null, searched = true) }
        viewModelScope.launch {
            runCatching { repo.search(q, _state.value.type.types) }
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            loading = false,
                            results = response.data,
                            total = response.total,
                            error = null
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            loading = false,
                            results = emptyList(),
                            error = if (e is java.io.IOException) "搜索失败，请检查网络后重试" else (e.message ?: "搜索失败")
                        )
                    }
                }
        }
    }

    fun useKeyword(keyword: String) {
        updateQuery(keyword)
        search(keyword)
    }

    fun clearQuery() {
        _state.update { it.copy(query = "", searched = false, results = emptyList(), total = 0, error = null) }
    }

    fun deleteHistory(keyword: String) {
        viewModelScope.launch { repo.removeSearchHistory(keyword) }
    }

    fun clearHistory() {
        viewModelScope.launch { repo.clearSearchHistory() }
    }
}
