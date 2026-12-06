
package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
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

@Composable
fun TasksScreen(
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var tasks by remember {
        mutableStateOf(mockTasks)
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
            TaskTopBar(
                title = "Сегодня"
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
            tasks.sortedBy { it.isCompleted }.forEach { task ->


                TaskCard(
                    task = task,
                    onCheckedChange = { checked ->
                        tasks = tasks.map {
                            if (it.id == task.id) {
                                it.copy(status = if (checked) "done" else "todo")
                            } else {
                                it
                            }
                        }
                    },

                    onPriorityClick = {
                        val nextPriority = when (task.priority) {
                            TaskPriority.HIGH -> TaskPriority.MEDIUM
                            TaskPriority.MEDIUM -> TaskPriority.NONE
                            TaskPriority.NONE -> TaskPriority.HIGH
                        }

                        tasks = tasks.map {
                            if (it.id == task.id) {
                                it.copy(priority = nextPriority)
                            } else {
                                it
                            }
                        }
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
