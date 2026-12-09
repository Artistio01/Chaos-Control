package com.example.chaoscontrol.data

import com.example.chaoscontrol.data.remote.ApiService
import com.example.chaoscontrol.data.remote.RetrofitClient
import com.example.chaoscontrol.data.remote.TaskCreateRequest
import java.time.LocalDate
import retrofit2.HttpException

class TaskRepository(
    private val api: ApiService = RetrofitClient.api
) {

    // Получение задач с сервера
    suspend fun getTasks(
        dateFrom: LocalDate? = null,
        dateTo: LocalDate? = null
    ): List<Task> {
        return api.getTasks(
            dateFrom = dateFrom?.toString(),
            dateTo = dateTo?.toString()
        ).map { it.toTask() }
    }

    // Создание задачи
    suspend fun createTask(task: Task): Task {
        val request = TaskCreateRequest(
            title = task.title,
            description = task.description,
            dueDate = task.dueDate.toString(),
            dueTime = task.dueTime?.toString(),
            dueEndTime = task.dueEndTime?.toString(),
            deadline = task.deadline?.toString(),
            deadlineTime = task.deadlineTime?.toString(),
            status = task.status,
            priority = task.priority.apiValue
        )

        return api.createTask(request).toTask()
    }

    // Редактирование задачи
    suspend fun updateTask(task: Task): Task {
        val body = mapOf(
            "title" to task.title,
            "description" to task.description,
            "due_date" to task.dueDate.toString(),
            "due_time" to task.dueTime?.toString(),
            "due_end_time" to task.dueEndTime?.toString(),
            "deadline" to task.deadline?.toString(),
            "deadline_time" to task.deadlineTime?.toString(),
            "status" to task.status,
            "priority" to task.priority.apiValue
        )

        return api.updateTask(task.id, body).toTask()
    }

    // Изменение статуса выполнения
    suspend fun setCompleted(
        id: Int,
        completed: Boolean
    ): Task {
        val status = if (completed) "done" else "todo"

        return api.updateTask(
            id,
            mapOf("status" to status)
        ).toTask()
    }

    // Изменение приоритета задачи
    suspend fun setPriority(
        id: Int,
        priority: TaskPriority
    ): Task {
        return api.updateTask(
            id,
            mapOf("priority" to priority.apiValue)
        ).toTask()
    }

    // Удаление задачи
    suspend fun deleteTask(id: Int) {
        val response = api.deleteTask(id)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }
}