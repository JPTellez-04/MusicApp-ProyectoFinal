package com.jptellez.musicapp.ui.screens.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.dto.CommunityUserDto
import com.jptellez.musicapp.data.repository.CommunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CommunityUiState(
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val users: List<CommunityUserDto> = emptyList(),
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val errorMessage: String? = null,
    val loadMoreError: String? = null
) {
    val canLoadMore: Boolean
        get() = currentPage < lastPage && !isLoading && !isLoadingMore
}

class CommunityViewModel(
    private val communityRepository: CommunityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    loadMoreError = null
                )
            }

            when (val result = communityRepository.getCommunityUsers(page = 1)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            users = result.data.data,
                            currentPage = result.data.meta.current_page,
                            lastPage = result.data.meta.last_page,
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

    fun loadNextPage() {
        val state = _uiState.value
        if (!state.canLoadMore) return

        val nextPage = state.currentPage + 1

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMore = true,
                    loadMoreError = null
                )
            }

            when (val result = communityRepository.getCommunityUsers(page = nextPage)) {
                is ApiResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isLoadingMore = false,
                            users = current.users + result.data.data,
                            currentPage = result.data.meta.current_page,
                            lastPage = result.data.meta.last_page
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            loadMoreError = result.message
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            communityRepository: CommunityRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CommunityViewModel(communityRepository) as T
            }
        }
    }
}