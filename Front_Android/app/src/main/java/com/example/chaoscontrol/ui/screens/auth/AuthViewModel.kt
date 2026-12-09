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
import java.io.IOException
import java.net.SocketTimeoutException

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
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = mapErrorToRussian(error, isLogin = true)
                        )
                    }
                }
            )
        }
    }

    fun register(username: String, password: String, confirmPassword: String, onSuccess: () -> Unit) {
        val cleanUsername = username.trim()
        when {
            cleanUsername.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Заполните все поля") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Пароли не совпадают") }
                return
            }
        }

        // 2. Отправка запроса на сервер
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.register(AuthRequest(cleanUsername, password))
            result.fold(
                onSuccess = { response ->
                    _uiState.update { it.copy(isLoading = false, successMessage = response.message) }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = mapErrorToRussian(error, isLogin = false)
                        )
                    }
                }
            )
        }
    }

    private fun validateRegistrationInput(
        username: String,
        password: String,
        confirmPassword: String
    ): String? {
        return when {
            username.isBlank() || password.isBlank() || confirmPassword.isBlank() ->
                "Заполните все поля"

            username.length < 3 ->
                "Имя пользователя должно содержать минимум 3 символа"

            password.length < 8 ->
                "Пароль должен быть не короче 8 символов"

            password.contains(" ") ->
                "Пароль не должен содержать пробелы"

            password.all { it.isDigit() } ->
                "Пароль не может состоять только из цифр"

            !password.any { it.isDigit() } ->
                "Пароль должен содержать хотя бы одну цифру"

            !password.any { it.isLetter() } ->
                "Пароль должен содержать хотя бы одну букву"

            !password.any { it.isUpperCase() } ->
                "Добавьте в пароль хотя бы одну заглавную букву"

            password.equals(username, ignoreCase = true) ->
                "Пароль не должен совпадать с именем пользователя"

            password != confirmPassword ->
                "Пароли не совпадают"

            else -> null
        }
    }

    private fun mapErrorToRussian(error: Throwable, isLogin: Boolean): String {
        if (error is SocketTimeoutException) {
            return "Сервер долго не отвечает. Попробуйте повторить попытку позже."
        }
        if (error is IOException) {
            return "Нет подключения к интернету. Проверьте соединение."
        }

        val rawMessage = error.message.orEmpty()

        return when {
            // Ошибки валидации пароля от Django/бэкенда (если прилетели на английском)
            rawMessage.contains("too short", ignoreCase = true) ->
                "Пароль слишком короткий. Используйте минимум 8 символов."

            rawMessage.contains("too common", ignoreCase = true) ->
                "Этот пароль слишком простой и распространённый. Придумайте более надёжный."

            rawMessage.contains("entirely numeric", ignoreCase = true) ->
                "Пароль не может состоять только из цифр."

            rawMessage.contains("too similar", ignoreCase = true) ->
                "Пароль слишком похож на ваше имя пользователя."

            // Ошибки существования пользователя / неверных данных
            rawMessage.contains("already exists", ignoreCase = true) ||
                    rawMessage.contains("409") ->
                "Пользователь с таким именем уже зарегистрирован."

            rawMessage.contains("401") ||
                    rawMessage.contains("Invalid credentials", ignoreCase = true) ||
                    rawMessage.contains("No active account", ignoreCase = true) ->
                if (isLogin) "Неверное имя пользователя или пароль." else "Ошибка авторизации данных."

            rawMessage.contains("400") ->
                if (isLogin) "Проверьте правильность логина и пароля."
                else "Некорректные данные. Проверьте требования к логину и паролю."

            // Перехват 404, которая сейчас появляется при демонстрации
            rawMessage.contains("404") ->
                if (isLogin) "Учётная запись не найдена или сервис входа временно недоступен."
                else "Не удалось завершить регистрацию: сервис временно недоступен (ошибка адреса запроса)."

            // Ошибки сервера
            rawMessage.contains("500") ||
                    rawMessage.contains("502") ||
                    rawMessage.contains("503") ->
                "Ошибка на стороне сервера. Попробуйте повторить попытку позже."

            // Если RemoteAuthRepository уже вернул понятный текст на русском — оставляем его
            rawMessage.any { it in 'А'..'я' || it == 'Ё' || it == 'ё' } &&
                    !rawMessage.contains("404") ->
                rawMessage

            else ->
                if (isLogin) "Не удалось выполнить вход. Попробуйте ещё раз."
                else "Не удалось зарегистрироваться. Проверьте данные и попробуйте снова."
        }
    }
}
