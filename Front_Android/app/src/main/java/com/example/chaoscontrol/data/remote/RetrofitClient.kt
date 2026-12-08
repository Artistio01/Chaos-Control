package com.example.chaoscontrol.data.remote

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.google.gson.GsonBuilder

object RetrofitClient {

    // Хранилище токенов
    lateinit var tokenStorage: TokenStorage
        private set

    // Основной интерфейс для запросов
    lateinit var api: ApiService
        private set

    @Synchronized
    fun init(context: Context) {
        if (::api.isInitialized) return

        tokenStorage = TokenStorage(context)

        // Отдельный клиент для обновления токенов
        val refreshApi = Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(OkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        // Основной клиент с автоматической авторизацией
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStorage))
            .authenticator(
                TokenAuthenticator(tokenStorage, refreshApi)
            )
            .build()

        api = Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create(
                    GsonBuilder().serializeNulls().create()
                )
            )
            .build()
            .create(ApiService::class.java)
    }
}