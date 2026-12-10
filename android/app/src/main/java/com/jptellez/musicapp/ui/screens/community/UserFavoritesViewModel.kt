package com.jptellez.musicapp.ui.screens.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.dto.CommunityUserDto
import com.jptellez.musicapp.data.remote.dto.SongDto
import com.jptellez.musicapp.data.repository.CommunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserFavoritesUiState(
    val isLoading: Boolean = true,
    val user: CommunityUserDto? = null,
    val favorites: List<SongDto> = emptyList(),
    val errorMessage: String? = null
)

class UserFavoritesViewModel(
    private val communityRepository: CommunityRepository,
    private val userId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserFavoritesUiState())
    val uiState: StateFlow<UserFavoritesUiState> = _uiState.asStateFlow()

    init {
        loadUserFavorites()
    }

    fun loadUserFavorites() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            when (val result = communityRepository.getCommunityUser(userId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = result.data.user,
                            favorites = result.data.favorites,
                            errorMessage = null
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

    companion object {
        fun provideFactory(
            communityRepository: CommunityRepository,
            userId: Int
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UserFavoritesViewModel(communityRepository, userId) as T
            }
        }
    }
}