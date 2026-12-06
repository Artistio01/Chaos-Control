package com.example.chaoscontrol.data


// Данные, получаемые с экранов авторизации
data class AuthRequest(
    val username: String,
    val password: String
)

// Результат авторизации для интерфейса
data class AuthResponse(
    val message: String? = null
)

// Контракт для работы с сервером
interface AuthRepository {
    suspend fun login(request: AuthRequest): Result<AuthResponse>
    suspend fun register(request: AuthRequest): Result<AuthResponse>
}

