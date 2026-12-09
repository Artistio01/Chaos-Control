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
    val deadline: LocalDate? = null,
    val deadlineTime: LocalTime? = null,
    val status: String = "todo",
    val priority: TaskPriority = TaskPriority.NONE
) {

    // Проверка выполнения задачи
    val isCompleted: Boolean
        get() = status == "done"

    // Точный момент наступления дедлайна
    val deadlineDateTime: LocalDateTime?
        get() = deadline?.let {
            LocalDateTime.of(
                it,
                deadlineTime ?: LocalTime.MAX
            )
        }

    // Проверка приближения дедлайна
    val isUrgent: Boolean
        get() {
            if (isCompleted) return false

            val target = deadlineDateTime ?: return false

            val remaining = Duration.between(
                LocalDateTime.now(),
                target
            )

            return !remaining.isNegative &&
                    remaining < Duration.ofHours(3)
        }

    // Проверка просроченного дедлайна
    val isOverdue: Boolean
        get() {
            if (isCompleted) return false

            val target = deadlineDateTime ?: return false

            return LocalDateTime.now().isAfter(target)
        }
}