package com.example.chaoscontrol.ui.screens.tasks

import com.example.chaoscontrol.data.TaskPriority
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chaoscontrol.data.Task
import com.example.chaoscontrol.data.TaskRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

// Состояние экрана задач
data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class TasksViewModel(
    private val repository: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    private var dateFrom: LocalDate? = null
    private var dateTo: LocalDate? = null

    // Загрузка списка задач
    fun loadTasks(
        from: LocalDate? = null,
        to: LocalDate? = null
    ) {
        dateFrom = from
        dateTo = to

        val selectedFrom = from
        val selectedTo = to

        execute {
            val tasks = repository.getTasks(
                selectedFrom,
                selectedTo
            )

            _uiState.update { it.copy(tasks = tasks) }
        }
    }

    // Создание задачи
    fun createTask(
        task: Task,
        onSuccess: () -> Unit = {}
    ) {
        execute {
            repository.createTask(task)
            onSuccess()
            refreshTasks()
        }
    }

    // Редактирование задачи
    fun updateTask(
        task: Task,
        onSuccess: () -> Unit = {}
    ) {
        execute {
            repository.updateTask(task)
            onSuccess()
            refreshTasks()
        }
    }

    // Удаление задачи
    fun deleteTask(
        id: Int,
        onSuccess: () -> Unit = {}
    ) {
        execute {
            repository.deleteTask(id)
            onSuccess()
            refreshTasks()
        }
    }

    // Изменение статуса выполнения
    fun setCompleted(id: Int, completed: Boolean) {
        execute {
            repository.setCompleted(id, completed)
            refreshTasks()
        }
    }

    // Изменение приоритета задачи
    fun setPriority(id: Int, priority: TaskPriority) {
        execute {
            repository.setPriority(id, priority)
            refreshTasks()
        }
    }


    // Повторная загрузка с текущим фильтром
    private suspend fun refreshTasks() {
        val tasks = repository.getTasks(dateFrom, dateTo)
        _uiState.update { it.copy(tasks = tasks) }
    }

    // Очистка сообщения об ошибке
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // Общая обработка сетевых операций
    private fun execute(action: suspend () -> Unit) {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }

        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Не удалось выполнить запрос"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }
}