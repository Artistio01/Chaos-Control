package com.example.chaoscontrol.data

import com.example.chaoscontrol.data.remote.*
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import org.json.JSONObject

class RemoteAuthRepository(
    private val api: ApiService = RetrofitClient.api,
    private val tokenStorage: TokenStorage = RetrofitClient.tokenStorage
) : AuthRepository {

    override suspend fun login(
        request: AuthRequest
    ): Result<AuthResponse> = execute {

        val response = api.login(
            LoginRequest(
                username = request.username,
                password = request.password
            )
        )

        tokenStorage.saveTokens(
            response.access,
            response.refresh
        )

        AuthResponse(
            message = "Добро пожаловать!"
        )
    }

    override suspend fun register(
        request: AuthRequest
    ): Result<AuthResponse> = execute {

        // Создаём аккаунт
        api.register(
            RegisterRequest(
                username = request.username,
                password = request.password
            )
        )

        // После регистрации автоматически входим
        val response = api.login(
            LoginRequest(
                username = request.username,
                password = request.password
            )
        )

        tokenStorage.saveTokens(
            response.access,
            response.refresh
        )

        AuthResponse(
            message = "Регистрация успешна!"
        )
    }

    // Общая обработка ошибок
    private suspend fun <T> execute(
        action: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(action())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Result.failure(Exception(parseError(e)))
        } catch (e: IOException) {
            Result.failure(Exception("Не удалось подключиться к серверу"))
        } catch (e: Exception) {
            Result.failure(Exception("Произошла непредвиденная ошибка"))
        }
    }

    // Получение сообщения об ошибке от backend
    private fun parseError(e: HttpException): String {
        return try {
            val json = JSONObject(
                e.response()?.errorBody()?.string().orEmpty()
            )

            val messages = mutableListOf<String>()

            val keys = json.keys()

            while (keys.hasNext()) {
                val key = keys.next()

                when (val value = json.opt(key)) {
                    is org.json.JSONArray -> {
                        for (i in 0 until value.length()) {
                            messages.add(value.getString(i))
                        }
                    }

                    is String -> {
                        messages.add(
                            when (value) {
                                "No active account found with the given credentials" ->
                                    "Неверный логин или пароль"

                                else -> value
                            }
                        )
                    }
                }
            }

            messages.distinct()
                .joinToString("\n")
                .ifBlank { "Ошибка сервера: ${e.code()}" }

        } catch (ex: Exception) {
            "Ошибка сервера: ${e.code()}"
        }
    }
}