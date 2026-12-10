package com.jptellez.musicapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jptellez.musicapp.data.ApiResult
import com.jptellez.musicapp.data.remote.dto.RegisterRequest
import com.jptellez.musicapp.data.repository.AuthRepository
import com.jptellez.musicapp.ui.uistate.RegisterUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            name = value,
            fieldErrors = _uiState.value.fieldErrors - "name",
            errorMessage = null
        )
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(
            email = value,
            fieldErrors = _uiState.value.fieldErrors - "email",
            errorMessage = null
        )
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(
            password = value,
            fieldErrors = _uiState.value.fieldErrors - "password",
            errorMessage = null
        )
    }

    fun onPasswordConfirmationChange(value: String) {
        _uiState.value = _uiState.value.copy(
            passwordConfirmation = value,
            fieldErrors = _uiState.value.fieldErrors - "password_confirmation",
            errorMessage = null
        )
    }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        val errors = validate(state)
        if (errors.isNotEmpty()) {
            _uiState.value = state.copy(fieldErrors = errors)
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(
                isLoading = true,
                errorMessage = null,
                fieldErrors = emptyMap()
            )

            when (
                val result = authRepository.register(
                    RegisterRequest(
                        name = state.name.trim(),
                        email = state.email.trim(),
                        password = state.password,
                        password_confirmation = state.passwordConfirmation
                    )
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true
                        )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    private fun validate(state: RegisterUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        if (state.name.isBlank()) {
            errors["name"] = "Escribe tu nombre."
        }

        if (state.email.isBlank()) {
            errors["email"] = "Escribe tu correo electrónico."
        }

        if (state.password.isBlank()) {
            errors["password"] = "Escribe una contraseña."
        } else if (state.password.length < 8) {
            errors["password"] = "La contraseña debe tener al menos 8 caracteres."
        }

        if (state.passwordConfirmation != state.password) {
            errors["password_confirmation"] = "Las contraseñas no coinciden."
        }

        return errors
    }

    companion object {
        fun factory(
            authRepository: AuthRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
                        return RegisterViewModel(authRepository) as T
                    }

                    throw IllegalArgumentException(
                        "ViewModel desconocido: ${modelClass.name}"
                    )
                }
            }
    }
}