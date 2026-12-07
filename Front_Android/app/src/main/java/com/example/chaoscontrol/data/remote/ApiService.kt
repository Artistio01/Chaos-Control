package com.example.chaoscontrol.data.remote

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Регистрация
    @POST("auth/register/")
    suspend fun register(
        @Body body: RegisterRequest
    ): RegisterResponse

    // Вход
    @POST("auth/login/")
    suspend fun login(
        @Body body: LoginRequest
    ): TokenResponse

    // Обновление токена
    @POST("auth/refresh/")
    suspend fun refresh(
        @Body body: RefreshRequest
    ): AccessResponse

    // Получение списка задач
    @GET("tasks/")
    suspend fun getTasks(
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): List<TaskDto>

    // Создание задачи
    @POST("tasks/")
    suspend fun createTask(
        @Body body: TaskCreateRequest
    ): TaskDto

    // Изменение задачи
    @PATCH("tasks/{id}/")
    suspend fun updateTask(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): TaskDto

    // Удаление задачи
    @DELETE("tasks/{id}/")
    suspend fun deleteTask(
        @Path("id") id: Int
    ): Response<Unit>
}