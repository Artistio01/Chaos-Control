package com.example.chaoscontrol.data

enum class TaskPriority(val apiValue: String) {
    NONE("none"),
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    fun next(): TaskPriority = when (this) {
        NONE -> LOW
        LOW -> MEDIUM
        MEDIUM -> HIGH
        HIGH -> NONE
    }

    companion object {
        fun fromApi(value: String?): TaskPriority {
            return entries.find { it.apiValue == value } ?: NONE
        }
    }
}