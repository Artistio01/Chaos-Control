package com.example.chaoscontrol.data

import kotlinx.coroutines.delay

// JSON, который отправляем на сервер
data class AuthRequest(
    val username: String,
    val password: String
)

// JSON, который получаем от сервера
data class AuthResponse(
    val token: String? = null,
    val message: String? = null
)

// Контракт для работы с сервером
interface AuthRepository {
    suspend fun login(request: AuthRequest): Result<AuthResponse>
    suspend fun register(request: AuthRequest): Result<AuthResponse>
}

// Тестовая заглушка (потом легко заменим на Retrofit)
class FakeAuthRepository : AuthRepository {
    override suspend fun login(request: AuthRequest): Result<AuthResponse> {
        delay(800) // Имитация сетевого запроса
        return if (request.username == "admin" && request.password == "123456") {
            Result.success(AuthResponse(token = "test_token_123", message = "Добро пожаловать!"))
        } else {
            Result.failure(Exception("Неверное имя пользователя или пароль (тест: admin / 123456)"))
        }
    }

    override suspend fun register(request: AuthRequest): Result<AuthResponse> {
        delay(800)
        return if (request.username.equals("admin", ignoreCase = true)) {
            Result.failure(Exception("Имя пользователя уже занято"))
        } else {
            Result.success(AuthResponse(token = "new_user_token_456", message = "Регистрация успешна!"))
        }
    }
}
