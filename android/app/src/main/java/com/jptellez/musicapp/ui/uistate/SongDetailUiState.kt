package com.jptellez.musicapp.ui.uistate

import com.jptellez.musicapp.data.remote.dto.SongDto

data class SongDetailUiState(
    val song: SongDto,
    val isFavorite: Boolean = false,
    val isUpdatingFavorite: Boolean = false,
    val errorMessage: String? = null
)