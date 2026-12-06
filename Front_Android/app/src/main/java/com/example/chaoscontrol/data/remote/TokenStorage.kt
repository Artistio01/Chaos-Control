package com.example.chaoscontrol.data.remote

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TokenStorage(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("auth_tokens", Context.MODE_PRIVATE)
    // Состояние авторизации пользователя
    private val _isAuthorized = MutableStateFlow(
        !getRefreshToken().isNullOrBlank()
    )

    val isAuthorized = _isAuthorized.asStateFlow()

    // Сохранение токенов после входа
    fun saveTokens(access: String, refresh: String) {
        prefs.edit()
            .putString("access_token", access)
            .putString("refresh_token", refresh)
            .apply()
        _isAuthorized.value = true
    }

    // Получение access-токена
    fun getAccessToken(): String? {
        return prefs.getString("access_token", null)
    }

    // Получение refresh-токена
    fun getRefreshToken(): String? {
        return prefs.getString("refresh_token", null)
    }

    // Сохранение обновлённого access-токена
    fun saveAccessToken(access: String) {
        prefs.edit()
            .putString("access_token", access)
            .apply()
    }

    // Удаление токенов при выходе из аккаунта
    fun clearTokens() {
        prefs.edit()
            .remove("access_token")
            .remove("refresh_token")
            .apply()
        _isAuthorized.value = false
    }
}