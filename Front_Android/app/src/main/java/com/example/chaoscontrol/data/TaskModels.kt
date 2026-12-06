package com.example.chaoscontrol.data

enum class TaskPriority {
    HIGH,   // Красное сердце
    MEDIUM, // Жёлтое сердце
    NONE    // Пустое контурное сердце
}

data class CalendarEvent(
    val id: Int,
    val title: String,
    val description: String = "",
    val startHour: Int,        // Час начала (например, 10 для 10:00)
    val durationHours: Int = 1, // Длительность в часах
    val isSchedule: Boolean = false, // true = жёсткое расписание (бирюзовый фон), false = задача
    val priority: TaskPriority = TaskPriority.NONE,
    val isUrgent: Boolean = false    // < 3 часов до дедлайна (показываем огонек)
)
