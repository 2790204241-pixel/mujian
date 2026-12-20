package com.edufy.mujian.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.edufy.mujian.MujianApplication
import com.edufy.mujian.data.local.PlaybackEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FilmPlayerViewModel(app: Application, val filmId: String) : AndroidViewModel(app) {
    private val repo = (app as MujianApplication).repository

    val playback: StateFlow<PlaybackEntity?> = repo.playbacks
        .map { list -> list.firstOrNull { it.filmId == filmId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** 应用级协程写库，退出页面时也能保存最后进度。 */
    fun saveProgress(positionMs: Long, durationMs: Long) {
        repo.savePlaybackAsync(filmId, positionMs, durationMs)
    }

    companion object {
        fun factory(app: Application, filmId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    FilmPlayerViewModel(app, filmId) as T
            }
    }
}
