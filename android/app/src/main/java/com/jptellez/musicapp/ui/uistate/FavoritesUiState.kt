package com.jptellez.musicapp.ui.uistate

import com.jptellez.musicapp.data.remote.dto.SongDto

data class FavoritesUiState(
    val favorites: List<SongDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val songToRemove: SongDto? = null
)