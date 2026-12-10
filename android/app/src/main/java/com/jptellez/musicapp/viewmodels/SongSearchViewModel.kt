package com.jptellez.musicapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.dto.FavoriteRequest
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.data.repository.FavoriteRepository
import com.jptellez.musicapp.data.repository.SongRepository
import com.jptellez.musicapp.ui.uistate.SongSearchUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SongSearchViewModel(
    private val songRepository: SongRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SongSearchUiState())
    val uiState: StateFlow<SongSearchUiState> = _uiState.asStateFlow()

    init {
        refreshFavorites()
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value, errorMessage = null) }
    }

    fun clearQuery() {
        _uiState.update {
            it.copy(
                query = "",
                songs = emptyList(),
                hasSearched = false,
                errorMessage = null
            )
        }
    }

    fun refreshFavorites() {
        viewModelScope.launch {
            val result = favoriteRepository.getFavorites()
            if (result is ApiResult.Success) {
                val ids = result.data.map { it.musicbrainz_id }.toSet()
                _uiState.update { it.copy(favoriteIds = ids) }
            }
        }
    }

    fun search() {
        val trimmedQuery = _uiState.value.query.trim()
        if (trimmedQuery.isEmpty() || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, hasSearched = true)
            }

            when (val result = songRepository.searchSongs(trimmedQuery)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            songs = result.data
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun toggleFavorite(song: SongDto) {
        val isCurrentlyFavorite = song.musicbrainz_id in _uiState.value.favoriteIds

        viewModelScope.launch {
            if (isCurrentlyFavorite) {
                if (favoriteRepository.removeFavorite(song.musicbrainz_id) is ApiResult.Success) {
                    _uiState.update {
                        it.copy(favoriteIds = it.favoriteIds - song.musicbrainz_id)
                    }
                }
            } else {
                val request = FavoriteRequest(
                    musicbrainz_id = song.musicbrainz_id,
                    title = song.title,
                    artist = song.artist,
                    album = song.album,
                    cover_url = song.cover_url
                )
                if (favoriteRepository.addFavorite(request) is ApiResult.Success) {
                    _uiState.update {
                        it.copy(favoriteIds = it.favoriteIds + song.musicbrainz_id)
                    }
                }
            }
        }
    }

    companion object {
        fun factory(
            songRepository: SongRepository,
            favoriteRepository: FavoriteRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(SongSearchViewModel::class.java)) {
                    return SongSearchViewModel(songRepository, favoriteRepository) as T
                }
                throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
            }
        }
    }
}