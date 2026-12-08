package com.example.chaoscontrol.data.remote

import com.google.gson.annotations.SerializedName

// Задача, получаемая от backend
data class TaskDto(
    val id: Int,
    val title: String,
    val description: String,
    @SerializedName("due_date")
    val dueDate: String,
    @SerializedName("due_time")
    val dueTime: String?,
    @SerializedName("due_end_time")
    val dueEndTime: String? = null,
    @SerializedName("deadline")
    val deadline: String? = null,
    @SerializedName("deadline_time")
    val deadlineTime: String? = null,
    val status: String,
    val priority: String? = null,
    @SerializedName("created_at")
    val createdAt: String
)

// Запрос на создание задачи
data class TaskCreateRequest(
    val title: String,
    val description: String = "",
    @SerializedName("due_date")
    val dueDate: String,
    @SerializedName("due_time")
    val dueTime: String? = null,
    @SerializedName("due_end_time")
    val dueEndTime: String? = null,
    @SerializedName("deadline")
    val deadline: String? = null,
    @SerializedName("deadline_time")
    val deadlineTime: String? = null,
    val status: String = "todo",
    val priority: String = "none"
)