package com.example.chaoscontrol.data

enum class TaskPriority {
    NONE,   // Без важности (пустое сердечко)
    MEDIUM, // Средняя (желтое сердечко)
    HIGH    // Первая важность (красное сердечко)
}

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String,
    val deadlineText: String,
    val priority: TaskPriority = TaskPriority.NONE,
    val isUrgent: Boolean = false, // Меньше 3 часов до ДД (показываем огонек)
    val isCompleted: Boolean = false
)
