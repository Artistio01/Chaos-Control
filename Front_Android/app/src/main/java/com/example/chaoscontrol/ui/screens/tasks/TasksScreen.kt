
package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.material3.Scaffold
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.chaoscontrol.ui.theme.AppBgColor
import com.example.chaoscontrol.ui.theme.ChaosControlTheme
import com.example.chaoscontrol.data.TaskPriority
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.R
import com.example.chaoscontrol.data.Task
import com.example.chaoscontrol.ui.theme.CyanAccent
import com.example.chaoscontrol.ui.theme.UndertaleFont

@Composable
fun TasksScreen(
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
    tasksViewModel: TasksViewModel = viewModel(),
    onSelectTab: (String) -> Unit = {},
    selectedDate: LocalDate = LocalDate.now(),
    onDateChange: (LocalDate) -> Unit = {}
) {
    val uiState by tasksViewModel.uiState.collectAsState()

    val tasks = uiState.tasks.filter {
        it.dueDate == selectedDate
    }

    LaunchedEffect(selectedDate) {
        tasksViewModel.loadTasks(
            from = selectedDate,
            to = selectedDate
        )
    }

    var selectedDescription by remember {
        mutableStateOf("")
    }

    var showDescriptionDialog by remember {
        mutableStateOf(false)
    }

    var showCreateDialog by remember {
        mutableStateOf(false)
    }

    var editingTask by remember {
        mutableStateOf<Task?>(null)
    }

    if (showCreateDialog) {
        CalendarEventDialog(
            dialogTitle = "Новая запись",
            isLoading = uiState.isLoading,
            serverError = uiState.errorMessage,
            initial = Task(
                id = 0,
                title = "",
                dueDate = selectedDate,
                dueTime = null
            ),
            onDismiss = {
                showCreateDialog = false
            },
            onSave = { created ->
                tasksViewModel.createTask(created) {
                    showCreateDialog = false
                }
            }
        )
    }

    editingTask?.let { task ->
        CalendarEventDialog(
            dialogTitle = "Редактировать",
            isLoading = uiState.isLoading,
            serverError = uiState.errorMessage,
            initial = task,
            onDismiss = {
                editingTask = null
            },
            onSave = { updated ->
                tasksViewModel.updateTask(updated) {
                    editingTask = null
                }
            },
            onDelete = {
                tasksViewModel.deleteTask(task.id) {
                    editingTask = null
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBgColor,
        topBar = {
            Column {
                ChaosTopTabsBar(
                    selectedTab = "СПИСОК",
                    onMenuClick = onLogout,
                    onTabClick = onSelectTab
                )
            }
        },
        floatingActionButton = {
            Image(
                painter = painterResource(R.drawable.pixel_add_button),
                contentDescription = "Добавить задачу",
                modifier = Modifier
                    .size(46.dp)
                    .clickable {
                        showCreateDialog = true
                    }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        onDateChange(selectedDate.minusDays(1))
                    },
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "<",
                        fontFamily = UndertaleFont,
                        color = CyanAccent,
                        fontSize = 20.sp
                    )
                }

                Text(
                    text = selectedDate.format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy")
                    ),
                    fontFamily = UndertaleFont,
                    color = Color.White,
                    fontSize = 16.sp
                )

                TextButton(
                    onClick = {
                        onDateChange(selectedDate.plusDays(1))
                    },
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = ">",
                        fontFamily = UndertaleFont,
                        color = CyanAccent,
                        fontSize = 20.sp
                    )
                }
            }

            // Состояние загрузки
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = CyanAccent
                )
            }

// Ошибка при обращении к серверу
            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = Color(0xFFFF5555),
                    fontFamily = UndertaleFont,
                    fontSize = 13.sp
                )

                TextButton(
                    onClick = {
                        tasksViewModel.loadTasks(
                            from = selectedDate,
                            to = selectedDate
                        )
                    },
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "ПОВТОРИТЬ",
                        color = CyanAccent,
                        fontFamily = UndertaleFont,
                        fontSize = 12.sp
                    )
                }
            }

// Пустой список задач
            if (!uiState.isLoading &&
                uiState.errorMessage == null &&
                tasks.isEmpty()
            ) {
                Text(
                    text = "Задач пока нет",
                    color = Color.Gray,
                    fontFamily = UndertaleFont,
                    fontSize = 14.sp
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {


                tasks.forEach { task ->


                    TaskCard(
                        task = task,
                        onCheckedChange = { checked ->
                            tasksViewModel.setCompleted(task.id, checked)
                        },

                        onPriorityClick = {
                            tasksViewModel.setPriority(
                                task.id,
                                task.priority.next()
                            )
                        },

                        onDescriptionClick = {
                            editingTask = task
                        }
                    )

                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TasksScreenPreview() {
    ChaosControlTheme {
        TasksScreen()
    }
}
