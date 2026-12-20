package com.edufy.mujian.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.data.local.EpisodeEntity
import com.edufy.mujian.data.local.WatchlistEntity
import com.edufy.mujian.data.model.BgmSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailState(
    val loading: Boolean = true,
    val subject: BgmSubject? = null,
    val subjectFromCache: Boolean = false,
    val error: String? = null
)

class DetailViewModel(app: Application, val subjectId: Int) : AndroidViewModel(app) {
    private val repo = (app as MujianApplication).repository
    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    val episodes: StateFlow<List<EpisodeEntity>> = repo.episodesOf(subjectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watch: StateFlow<WatchlistEntity?> = repo.watchOne(subjectId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            runCatching { repo.loadDetail(subjectId) }
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            loading = false,
                            subject = result.subject,
                            subjectFromCache = result.subjectFromCache,
                            error = null
                        )
                    }
                    // 详情接口返回的标签、简介更完整，回填到片库
                    repo.syncMetadata(result.subject)
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            loading = false,
                            error = if (e is java.io.IOException) "网络不可用，且本地还没有这部片的缓存" else (e.message ?: "加载失败")
                        )
                    }
                }
        }
    }

    /** 再次点击当前状态 = 取消收藏。 */
    fun toggleStatus(subject: BgmSubject, status: String) {
        viewModelScope.launch {
            if (watch.value?.status == status) {
                repo.removeFromWatchlist(subject.id)
            } else {
                repo.upsertStatus(subject, status)
            }
        }
    }

    fun rate(subject: BgmSubject, rating: Int) {
        viewModelScope.launch { repo.setUserRating(subject, rating) }
    }

    fun saveNote(subjectId: Int, note: String) {
        viewModelScope.launch { repo.saveNote(subjectId, note) }
    }

    fun toggleEpisode(subject: BgmSubject, episode: EpisodeEntity) {
        viewModelScope.launch { repo.setEpisodeWatched(subject, episode, !episode.watched) }
    }

    companion object {
        fun factory(app: Application, id: Int): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DetailViewModel(app, id) as T
            }
    }
}
