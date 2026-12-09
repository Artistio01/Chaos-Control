package com.example.chaoscontrol.data

import com.example.chaoscontrol.data.remote.TaskDto
import java.time.LocalDate
import java.time.LocalTime

// Преобразование сетевой модели в модель приложения
fun TaskDto.toTask(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        dueDate = LocalDate.parse(dueDate),
        dueTime = dueTime?.let { LocalTime.parse(it) },
        dueEndTime = dueEndTime?.let { LocalTime.parse(it) },
        deadline = deadline?.let {
            LocalDate.parse(it)
        },
        deadlineTime = deadlineTime?.let {
            LocalTime.parse(it)
        },
        status = status,
        priority = TaskPriority.fromApi(priority)
    )
}