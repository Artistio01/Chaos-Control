package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.data.Task
import java.time.LocalDate
import java.time.LocalTime
import com.example.chaoscontrol.data.TaskPriority
import com.example.chaoscontrol.ui.components.RetroTextField
import com.example.chaoscontrol.ui.theme.*
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    onOpenMenu: () -> Unit = {},
    onSelectTab: (String) -> Unit = {}
) {
    // Временные тестовые задачи календаря
    var events by remember {
        mutableStateOf(
            listOf(
                Task(
                    id = 1,
                    title = "Задача А",
                    description = "Сделать экран календаря",
                    dueDate = LocalDate.now(),
                    dueTime = LocalTime.of(13, 0),
                    priority = TaskPriority.HIGH
                ),
                Task(
                    id = 2,
                    title = "Задача Б",
                    description = "Созвон с командой",
                    dueDate = LocalDate.now(),
                    dueTime = LocalTime.of(16, 0),
                    priority = TaskPriority.MEDIUM
                ),
                Task(
                    id = 3,
                    title = "Задача В",
                    description = "Задача без точного времени",
                    dueDate = LocalDate.now()
                )
            )
        )
    }

    var editingEvent by remember { mutableStateOf<Task?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val hours = (0..23).toList()
    val hourHeight = 68.dp

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = AppBgColor,
        topBar = {
            ChaosTopTabsBar(
                selectedTab = "КАЛЕНДАРЬ",
                onMenuClick = onOpenMenu,
                onTabClick = onSelectTab
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = CyanAccent,
                contentColor = Color.Black,
                shape = CutCornerShape(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить в календарь",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Задачи без указанного времени
            val tasksWithoutTime = events.filter {
                it.dueDate == LocalDate.now() && it.dueTime == null
            }

            if (tasksWithoutTime.isNotEmpty()) {

                Text(
                    text = "БЕЗ ВРЕМЕНИ",
                    fontFamily = UndertaleFont,
                    fontSize = 13.sp,
                    color = CyanAccent
                )

                Spacer(modifier = Modifier.height(8.dp))

                tasksWithoutTime.forEach { event ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, Color.White)
                            .clickable { editingEvent = event }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = event.title,
                            fontFamily = UndertaleFont,
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        if (event.priority != TaskPriority.NONE) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Приоритет",
                                tint = if (event.priority == TaskPriority.HIGH)
                                    Color(0xFFFF2A2A)
                                else Color(0xFFFFD600),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                // 1. Фоновая сетка часов (линии и время слева)
                Column {
                    hours.forEach { hour ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(hourHeight),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = String.format("%02d:00", hour),
                                fontFamily = UndertaleFont,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.width(52.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 8.dp),
                                thickness = 1.dp,
                                color = Color(0xFF2E2E2E)
                            )
                        }
                    }
                }

                // 2. Поверх сетки рисуем блоки расписания и задач
                events.filter {
                    it.dueDate == LocalDate.now() && it.dueTime != null
                }.forEach { event ->

                    val time = event.dueTime!!

                    val offsetTop = hourHeight *
                            (time.hour + time.minute / 60f) + 8.dp

                    val blockHeight = hourHeight - 4.dp

                    val bgColor = AppBgColor

                    val borderColor = if (event.isUrgent) {
                        CyanAccent
                    } else {
                        Color.White
                    }

                    Row(
                        modifier = Modifier
                            .padding(start = 56.dp, end = 4.dp, top = offsetTop)
                            .fillMaxWidth()
                            .height(blockHeight)
                            .background(bgColor, RectangleShape)
                            .border(2.dp, borderColor, RectangleShape)
                            .clickable { editingEvent = event } // 1 нажатие -> редактирование
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = event.title,
                                    fontFamily = UndertaleFont,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                if (event.isUrgent) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "🔥", fontSize = 13.sp)
                                }
                            }
                            if (event.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = event.description,
                                    fontFamily = UndertaleFont,
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                        }

                        if (event.priority != TaskPriority.NONE) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = if (event.priority == TaskPriority.HIGH) Color(0xFFFF2A2A) else Color(0xFFFFD600),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Диалог редактирования (1 нажатие на блок)
    if (editingEvent != null) {
        CalendarEventDialog(
            dialogTitle = "Редактировать",
            initial = editingEvent!!,
            onDismiss = { editingEvent = null },
            onSave = { updated ->
                events = events.map { if (it.id == updated.id) updated else it }
                editingEvent = null
            }
        )
    }

    // Диалог создания (по кнопке "+")
    if (showCreateDialog) {
        CalendarEventDialog(
            dialogTitle = "Новая запись",
            initial = Task(id = 0, title = "", dueDate = LocalDate.now(),
                dueTime = null),
            onDismiss = { showCreateDialog = false },
            onSave = { created ->
                if (created.title.isNotBlank()) {
                    val nextId = (events.maxOfOrNull { it.id } ?: 0) + 1
                    events = events + created.copy(id = nextId)
                }
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CalendarEventDialog(
    dialogTitle: String,
    initial: Task,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var desc by remember { mutableStateOf(initial.description) }

    var dateText by remember {
        mutableStateOf(initial.dueDate.toString())
    }

    var timeText by remember {
        mutableStateOf(
            initial.dueTime?.format(
                DateTimeFormatter.ofPattern("HH:mm")
            ).orEmpty()
        )
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RectangleShape,
        containerColor = FieldBgColor,

        title = {
            Text(
                text = dialogTitle,
                fontFamily = UndertaleFont,
                color = CyanAccent,
                fontSize = 20.sp
            )
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RetroTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "название"
                )

                RetroTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = "описание"
                )

                RetroTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    placeholder = "дата (ГГГГ-ММ-ДД)"
                )

                RetroTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    placeholder = "время (ЧЧ:ММ, необязательно)"
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        color = Color(0xFFFF5555),
                        fontFamily = UndertaleFont,
                        fontSize = 12.sp
                    )
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    val date = runCatching {
                        LocalDate.parse(dateText.trim())
                    }.getOrNull()

                    val time = if (timeText.isBlank()) {
                        null
                    } else {
                        runCatching {
                            LocalTime.parse(timeText.trim())
                        }.getOrNull()
                    }

                    when {
                        title.isBlank() -> {
                            errorMessage = "Введите название"
                        }

                        date == null -> {
                            errorMessage = "Некорректная дата"
                        }

                        timeText.isNotBlank() && time == null -> {
                            errorMessage = "Некорректное время"
                        }

                        else -> {
                            onSave(
                                initial.copy(
                                    title = title.trim(),
                                    description = desc,
                                    dueDate = date,
                                    dueTime = time
                                )
                            )
                        }
                    }
                }
            ) {
                Text(
                    text = "СОХРАНИТЬ",
                    fontFamily = MonsterFont,
                    color = CyanAccent,
                    fontSize = 12.sp
                )
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "ОТМЕНА",
                    fontFamily = UndertaleFont,
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    )
}

@Composable
fun ChaosTopTabsBar(
    selectedTab: String,
    onMenuClick: () -> Unit,
    onTabClick: (String) -> Unit
) {
    val tabs = listOf("СПИСОК", "КАЛЕНДАРЬ", "КАНБАН", "ДИАГРАММА")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBgColor)
            .padding(top = 8.dp, bottom = 8.dp, start = 4.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.MoreVert,
                contentDescription = "Меню",
                tint = Color.White
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val tabShape = CutCornerShape(topStart = 6.dp, topEnd = 6.dp)

                Surface(
                    onClick = { onTabClick(tab) },
                    shape = tabShape,
                    color = if (isSelected) CyanAccent else AppBgColor,
                    border = BorderStroke(2.dp, Color.White)
                ) {
                    Text(
                        text = tab,
                        fontFamily = UndertaleFont,
                        fontSize = 13.sp,
                        color = if (isSelected) Color.Black else Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
