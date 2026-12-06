package com.example.chaoscontrol.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStorage: TokenStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        // Запросы, не требующие авторизации
        if (path.endsWith("/auth/login/") ||
            path.endsWith("/auth/register/") ||
            path.endsWith("/auth/refresh/")
        ) {
            return chain.proceed(request)
        }

        val accessToken = tokenStorage.getAccessToken()

        // Добавляем токен, если он существует
        val authorizedRequest = if (!accessToken.isNullOrBlank()) {
            request.newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
        } else {
            request
        }

        return chain.proceed(authorizedRequest)
    }
}