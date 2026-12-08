
package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.ui.theme.CyanAccent
import com.example.chaoscontrol.ui.theme.UndertaleFont

@Composable
fun TasksScreen(
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
    tasksViewModel: TasksViewModel = viewModel(),
    onSelectTab: (String) -> Unit = {}
) {
    val uiState by tasksViewModel.uiState.collectAsState()
    val tasks = uiState.tasks

    LaunchedEffect(Unit) {
        tasksViewModel.loadTasks()
    }
    var selectedDescription by remember {
        mutableStateOf("")
    }

    var showDescriptionDialog by remember {
        mutableStateOf(false)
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
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {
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
                    onClick = { tasksViewModel.loadTasks() }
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
                        selectedDescription = task.description
                        showDescriptionDialog = true
                    }
                )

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
