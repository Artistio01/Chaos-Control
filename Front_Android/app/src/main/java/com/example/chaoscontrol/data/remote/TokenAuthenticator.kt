package com.example.chaoscontrol.data.remote

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException

class TokenAuthenticator(
    private val tokenStorage: TokenStorage,
    private val refreshApi: ApiService
) : Authenticator {

    @Synchronized
    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {

        val path = response.request.url.encodedPath

        // Не обновляем токен для запросов авторизации
        if (path.endsWith("/auth/login/") ||
            path.endsWith("/auth/register/") ||
            path.endsWith("/auth/refresh/")
        ) {
            return null
        }

        // Защита от бесконечного повторения запросов
        if (response.priorResponse != null) {
            return null
        }

        val currentAccess = tokenStorage.getAccessToken()

        // Проверяем, не обновил ли токен другой запрос
        if (!currentAccess.isNullOrBlank() &&
            response.request.header("Authorization") !=
            "Bearer $currentAccess"
        ) {
            return response.request.newBuilder()
                .header("Authorization", "Bearer $currentAccess")
                .build()
        }

        val refreshToken = tokenStorage.getRefreshToken()
            ?: return null

        return try {
            val result = runBlocking {
                refreshApi.refresh(RefreshRequest(refreshToken))
            }

            tokenStorage.saveAccessToken(result.access)

            response.request.newBuilder()
                .header("Authorization", "Bearer ${result.access}")
                .build()

        } catch (e: HttpException) {
            if (e.code() == 401) {
                tokenStorage.clearTokens()
            }
            null
        } catch (e: IOException) {
            null
        }
    }
}