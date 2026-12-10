package com.jptellez.musicapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.data.repository.FavoriteRepository
import com.jptellez.musicapp.ui.uistate.FavoritesUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = favoriteRepository.getFavorites()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            favorites = result.data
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

    fun requestRemoveFavorite(song: SongDto) {
        _uiState.update { it.copy(songToRemove = song) }
    }

    fun dismissRemoveDialog() {
        _uiState.update { it.copy(songToRemove = null) }
    }

    fun confirmRemoveFavorite() {
        val song = _uiState.value.songToRemove ?: return
        _uiState.update { it.copy(songToRemove = null) }

        viewModelScope.launch {
            when (val result = favoriteRepository.removeFavorite(song.musicbrainz_id)) {
                is ApiResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            favorites = state.favorites.filterNot {
                                it.musicbrainz_id == song.musicbrainz_id
                            }
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    companion object {
        fun factory(
            favoriteRepository: FavoriteRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
                    return FavoritesViewModel(favoriteRepository) as T
                }
                throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
            }
        }
    }
}