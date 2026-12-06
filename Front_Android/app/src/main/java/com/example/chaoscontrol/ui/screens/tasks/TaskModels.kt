package com.example.chaoscontrol.ui.screens.tasks

import com.example.chaoscontrol.data.Task
import com.example.chaoscontrol.data.TaskPriority
import java.time.LocalDate
import java.time.LocalTime

// Временные тестовые данные для проверки интерфейса
val mockTasks = listOf(
    Task(
        id = 1,
        title = "Задача А",
        description = "Описание задачи",
        dueDate = LocalDate.now().plusDays(1),
        dueTime = LocalTime.of(19, 0),
        priority = TaskPriority.HIGH
    ),
    Task(
        id = 2,
        title = "Задача Б",
        description = "Описание задачи",
        dueDate = LocalDate.now().plusDays(5),
        dueTime = LocalTime.of(23, 59),
        priority = TaskPriority.MEDIUM
    ),
    Task(
        id = 3,
        title = "Задача В",
        description = "Описание задачи",
        dueDate = LocalDate.now(),
        priority = TaskPriority.NONE
    ),
    Task(
        id = 4,
        title = "Задача С",
        description = "Описание задачи",
        dueDate = LocalDate.now(),
        status = "done"
    )
)