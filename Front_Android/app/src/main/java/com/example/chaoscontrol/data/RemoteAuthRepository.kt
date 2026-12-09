package com.example.chaoscontrol.data

import com.example.chaoscontrol.data.remote.*
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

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
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Сервер долго не отвечает. Попробуйте позже."))
        } catch (e: IOException) {
            Result.failure(Exception("Не удалось подключиться к серверу. Проверьте интернет."))
        } catch (e: Exception) {
            Result.failure(Exception("Произошла непредвиденная ошибка. Попробуйте ещё раз."))
        }
    }

    // Получение и локализация сообщения об ошибке от backend
    private fun parseError(e: HttpException): String {
        val code = e.code()
        val rawBody = try {
            e.response()?.errorBody()?.string().orEmpty()
        } catch (ex: Exception) {
            ""
        }

        // 1. Пытаемся распарсить JSON от Django / DRF
        val backendMessage = extractMessageFromJson(rawBody)
        if (!backendMessage.isNullOrBlank()) {
            return translateBackendMessage(backendMessage)
        }

        // 2. Если сервер вернул HTML (как бывает при 404/500 в Django) или пустое тело —
        // возвращаем понятное описание по HTTP-коду
        return mapHttpCodeToRussian(code)
    }

    private fun extractMessageFromJson(rawBody: String): String? {
        if (rawBody.isBlank() || !rawBody.trim().startsWith("{")) return null

        return try {
            val json = JSONObject(rawBody)
            val keysToCheck = listOf("password", "username", "detail", "non_field_errors", "error", "message")

            for (key in keysToCheck) {
                if (json.has(key)) {
                    val value = json.get(key)
                    val extracted = when (value) {
                        is org.json.JSONArray -> value.optString(0)
                        is String -> value
                        else -> value.toString()
                    }
                    if (extracted.isNotBlank()) return extracted
                }
            }
            null
        } catch (ex: Exception) {
            null
        }
    }

    private fun translateBackendMessage(message: String): String {
        return when {
            // Стандартные ошибки валидации пароля Django
            message.contains("too short", ignoreCase = true) ->
                "Пароль слишком короткий. Используйте минимум 8 символов."

            message.contains("too common", ignoreCase = true) ->
                "Этот пароль слишком простой и популярный. Придумайте более надёжный."

            message.contains("entirely numeric", ignoreCase = true) ->
                "Пароль не может состоять только из цифр."

            message.contains("too similar", ignoreCase = true) ->
                "Пароль слишком похож на ваше имя пользователя."

            // Ошибки логина и регистрации
            message.contains("already exists", ignoreCase = true) ||
                    message.contains("unique", ignoreCase = true) ->
                "Пользователь с таким именем уже существует."

            message.contains("No active account", ignoreCase = true) ||
                    message.contains("Invalid credentials", ignoreCase = true) ||
                    message.contains("Unable to log in", ignoreCase = true) ->
                "Неверное имя пользователя или пароль."

            message.contains("blank", ignoreCase = true) ||
                    message.contains("required", ignoreCase = true) ->
                "Заполните все обязательные поля."

            // Если бэкенд уже прислал сообщение на русском — оставляем его
            else -> message
        }
    }

    private fun mapHttpCodeToRussian(code: Int): String {
        return when (code) {
            400 -> "Проверьте правильность введённых данных."
            401 -> "Неверное имя пользователя или пароль."
            403 -> "Доступ запрещён."
            404 -> "Не удалось выполнить запрос: адрес сервиса не найден или пользователь не существует."
            409 -> "Пользователь с такими данными уже зарегистрирован."
            429 -> "Слишком много попыток. Подождите немного и попробуйте снова."
            in 500..599 -> "Ошибка на стороне сервера. Попробуйте повторить попытку позже."
            else -> "Не удалось связаться с сервером. Попробуйте ещё раз."
        }
    }
}
