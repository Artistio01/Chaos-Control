package com.example.chaoscontrol.ui.screens.tasks

enum class TaskPriority {
    HIGH,    // Красное сердце
    MEDIUM,  // Жёлтое сердце (0xFFFFBF00)
    LOW,     // Бирюзовое сердце (CyanAccent)
    NONE     // Пустое контурное сердце
}

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String,
    val deadlineDate: String? = null, // Например: "Завтра" или "24/11"
    val deadlineTime: String? = null, // Например: "19:00" или "23:59"
    val priority: TaskPriority = TaskPriority.NONE,
    val isCompleted: Boolean = false
)

val mockTasks = listOf(
    TaskItem(
        id = 1,
        title = "Задача А",
        description = "описание бла бла бла бла полный текст описания задачи А для проверки раскрытия",
        deadlineDate = "Завтра",
        deadlineTime = "19:00",
        priority = TaskPriority.HIGH,
        isCompleted = false
    ),
    TaskItem(
        id = 2,
        title = "Задача Б",
        description = "описание бла бла бла бла полный текст описания задачи Б",
        deadlineDate = "24/11",
        deadlineTime = "23:59",
        priority = TaskPriority.MEDIUM,
        isCompleted = false
    ),
    TaskItem(
        id = 3,
        title = "Задача В",
        description = "описание бла бла бла бла полный текст описания задачи В без дедлайна",
        deadlineDate = null,
        deadlineTime = null,
        priority = TaskPriority.NONE,
        isCompleted = false
    ),
    TaskItem(
        id = 4,
        title = "Задача С",
        description = "описание бла бла бла бла выполненная задача внизу списка",
        deadlineDate = null,
        deadlineTime = null,
        priority = TaskPriority.NONE,
        isCompleted = true
    )
)