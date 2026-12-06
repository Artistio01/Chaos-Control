package com.example.chaoscontrol.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chaoscontrol.data.AuthRepository
import com.example.chaoscontrol.data.AuthRequest
import com.example.chaoscontrol.data.RemoteAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: AuthRepository = RemoteAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun login(username: String, password: String, onSuccess: () -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Заполните все поля") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.login(AuthRequest(username.trim(), password))
            result.fold(
                onSuccess = { response ->
                    _uiState.update { it.copy(isLoading = false, successMessage = response.message) }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }

    fun register(username: String, password: String, confirmPassword: String, onSuccess: () -> Unit) {
        when {
            username.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Заполните все поля") }
                return
            }
            password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "Пароль должен быть не короче 8 символов") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Пароли не совпадают") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.register(AuthRequest(username.trim(), password))
            result.fold(
                onSuccess = { response ->
                    _uiState.update { it.copy(isLoading = false, successMessage = response.message) }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
            )
        }
    }
}
