package com.jptellez.musicapp.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.dto.UpdateProfileRequest
import com.jptellez.musicapp.data.repository.AuthRepository
import com.jptellez.musicapp.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val hasLoaded: Boolean = false,
    val savedName: String = "",
    val savedEmail: String = "",
    val nameInput: String = "",
    val emailInput: String = "",
    val loadError: String? = null,
    val actionError: String? = null,
    val successMessage: String? = null,
    val isSaving: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isLoggedOut: Boolean = false
) {
    val hasChanges: Boolean
        get() = nameInput.trim() != savedName || emailInput.trim() != savedEmail

    val initials: String
        get() = savedName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "?" }
}

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadError = null,
                    actionError = null,
                    successMessage = null
                )
            }

            when (val result = profileRepository.getProfile()) {
                is ApiResult.Success -> {
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasLoaded = true,
                            savedName = user.name,
                            savedEmail = user.email,
                            nameInput = user.name,
                            emailInput = user.email,
                            loadError = null
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update { state ->
                        if (state.hasLoaded) {
                            state.copy(
                                isLoading = false,
                                actionError = result.message
                            )
                        } else {
                            state.copy(
                                isLoading = false,
                                loadError = result.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(
                nameInput = value,
                actionError = null,
                successMessage = null
            )
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                emailInput = value,
                actionError = null,
                successMessage = null
            )
        }
    }

    fun saveProfile() {
        val current = _uiState.value
        if (current.isSaving || current.isLoggingOut) return

        val trimmedName = current.nameInput.trim()
        val trimmedEmail = current.emailInput.trim()

        if (trimmedName.isBlank()) {
            _uiState.update { it.copy(actionError = "El nombre no puede estar vacío.") }
            return
        }

        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            _uiState.update { it.copy(actionError = "Ingresa un correo electrónico válido.") }
            return
        }

        if (!current.hasChanges) return

        val request = UpdateProfileRequest(
            name = trimmedName.takeIf { it != current.savedName },
            email = trimmedEmail.takeIf { it != current.savedEmail }
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    actionError = null,
                    successMessage = null
                )
            }

            when (val result = profileRepository.updateProfile(request)) {
                is ApiResult.Success -> {
                    val updatedUser = result.data
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedName = updatedUser.name,
                            savedEmail = updatedUser.email,
                            nameInput = updatedUser.name,
                            emailInput = updatedUser.email,
                            successMessage = "Perfil actualizado correctamente."
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionError = result.message
                        )
                    }
                }
            }
        }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut || _uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoggingOut = true,
                    actionError = null,
                    successMessage = null
                )
            }

            when (val result = authRepository.logout()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoggingOut = false,
                            isLoggedOut = true
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoggingOut = false,
                            actionError = result.message
                        )
                    }
                }
            }
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

        fun factory(
            profileRepository: ProfileRepository,
            authRepository: AuthRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                    return ProfileViewModel(profileRepository, authRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}