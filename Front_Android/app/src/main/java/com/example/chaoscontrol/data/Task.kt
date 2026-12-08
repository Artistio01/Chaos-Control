package com.example.chaoscontrol.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime
import java.time.Duration

data class Task(
    val id: Int,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate,
    val dueTime: LocalTime? = null,
    val dueEndTime: LocalTime? = null,
    val status: String = "todo",
    val priority: TaskPriority = TaskPriority.NONE
) {

    // Проверка выполнения задачи
    val isCompleted: Boolean
        get() = status == "done"

    // Проверка срочности задачи
    val isUrgent: Boolean
        get() {
            val time = dueTime ?: return false

            if (isCompleted) return false

            val deadline = LocalDateTime.of(dueDate, time)
            val remaining = Duration.between(
                LocalDateTime.now(),
                deadline
            )

            return !remaining.isNegative &&
                    remaining < Duration.ofHours(3)
        }
}