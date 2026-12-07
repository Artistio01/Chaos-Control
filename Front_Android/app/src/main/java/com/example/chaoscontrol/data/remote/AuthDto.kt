package com.example.chaoscontrol.data.remote

// Запрос на вход
data class LoginRequest(
    val username: String,
    val password: String
)

// Запрос на регистрацию
data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String? = null
)

// Запрос на обновление токена
data class RefreshRequest(
    val refresh: String
)

// Ответ сервера при входе
data class TokenResponse(
    val access: String,
    val refresh: String
)

// Ответ при обновлении токена
data class AccessResponse(
    val access: String
)

// Ответ при регистрации
data class RegisterResponse(
    val id: Int,
    val username: String,
    val email: String?
)