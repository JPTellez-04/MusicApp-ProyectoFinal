package com.jptellez.musicapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.dto.FavoriteRequest
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.data.repository.FavoriteRepository
import com.jptellez.musicapp.ui.uistate.SongDetailUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SongDetailViewModel(
    song: SongDto,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SongDetailUiState(song = song))
    val uiState: StateFlow<SongDetailUiState> = _uiState.asStateFlow()

    init {
        checkFavoriteStatus()
    }

    private fun checkFavoriteStatus() {
        viewModelScope.launch {
            val result = favoriteRepository.getFavorites()
            if (result is ApiResult.Success) {
                val exists = result.data.any {
                    it.musicbrainz_id == _uiState.value.song.musicbrainz_id
                }
                _uiState.update { it.copy(isFavorite = exists) }
            }
        }
    }

    fun toggleFavorite() {
        val state = _uiState.value
        if (state.isUpdatingFavorite) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingFavorite = true, errorMessage = null) }

            if (state.isFavorite) {
                when (val result = favoriteRepository.removeFavorite(state.song.musicbrainz_id)) {
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(isFavorite = false, isUpdatingFavorite = false)
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isUpdatingFavorite = false, errorMessage = result.message)
                        }
                    }
                }
            } else {
                val request = FavoriteRequest(
                    musicbrainz_id = state.song.musicbrainz_id,
                    title = state.song.title,
                    artist = state.song.artist,
                    album = state.song.album,
                    cover_url = state.song.cover_url
                )
                when (val result = favoriteRepository.addFavorite(request)) {
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(isFavorite = true, isUpdatingFavorite = false)
                        }
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(isUpdatingFavorite = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    companion object {
        fun factory(
            song: SongDto,
            favoriteRepository: FavoriteRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(SongDetailViewModel::class.java)) {
                    return SongDetailViewModel(song, favoriteRepository) as T
                }
                throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
            }
        }
    }
}