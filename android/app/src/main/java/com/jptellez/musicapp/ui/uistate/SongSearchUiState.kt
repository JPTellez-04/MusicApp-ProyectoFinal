package com.jptellez.musicapp.ui.uistate

import com.jptellez.musicapp.data.remote.dto.SongDto

data class SongSearchUiState(
    val query: String = "",
    val songs: List<SongDto> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)