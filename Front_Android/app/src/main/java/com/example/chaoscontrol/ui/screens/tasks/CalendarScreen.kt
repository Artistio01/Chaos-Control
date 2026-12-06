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
import com.example.chaoscontrol.data.CalendarEvent
import com.example.chaoscontrol.data.TaskPriority
import com.example.chaoscontrol.ui.components.RetroTextField
import com.example.chaoscontrol.ui.theme.*

@Composable
fun CalendarScreen(
    onOpenMenu: () -> Unit = {},
    onSelectTab: (String) -> Unit = {}
) {
    // Тестовые события по макету из Figma и комментариям тимлида
    var events by remember {
        mutableStateOf(
            listOf(
                CalendarEvent(
                    id = 1,
                    title = "Пары / Школа",
                    description = "Жёсткое расписание (не двигается)",
                    startHour = 9,
                    durationHours = 3,
                    isSchedule = true
                ),
                CalendarEvent(
                    id = 2,
                    title = "Задача А",
                    description = "Сделать экран календаря",
                    startHour = 13,
                    durationHours = 2,
                    isSchedule = false,
                    priority = TaskPriority.HIGH,
                    isUrgent = true // Горит огонек (< 3 часов)
                ),
                CalendarEvent(
                    id = 3,
                    title = "Задача Б",
                    description = "Созвон с командой",
                    startHour = 16,
                    durationHours = 1,
                    isSchedule = false,
                    priority = TaskPriority.MEDIUM
                )
            )
        )
    }

    var editingEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val hours = (9..19).toList() // Сетка с 9:00 до 19:00 как на макете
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
                events.forEach { event ->
                    val offsetTop = hourHeight * (event.startHour - 9) + 8.dp
                    val blockHeight = hourHeight * event.durationHours - 4.dp

                    // По комментарию тимлида: бирюзовый полупрозрачный — расписание, чёрный с рамкой — задача
                    val bgColor = if (event.isSchedule) CyanAccent.copy(alpha = 0.25f) else AppBgColor
                    val borderColor = when {
                        event.isSchedule -> CyanAccent
                        event.isUrgent -> CyanAccent
                        else -> Color.White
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
                                    color = if (event.isSchedule) CyanAccent else Color.White
                                )
                                if (event.isUrgent && !event.isSchedule) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "🔥", fontSize = 13.sp)
                                }
                            }
                            if (event.description.isNotBlank() && event.durationHours >= 2) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = event.description,
                                    fontFamily = UndertaleFont,
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                        }

                        if (!event.isSchedule && event.priority != TaskPriority.NONE) {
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
            initial = CalendarEvent(id = 0, title = "", startHour = 12, durationHours = 1),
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
    initial: CalendarEvent,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var desc by remember { mutableStateOf(initial.description) }
    var hourText by remember { mutableStateOf(initial.startHour.toString()) }
    var durationText by remember { mutableStateOf(initial.durationHours.toString()) }
    var isSchedule by remember { mutableStateOf(initial.isSchedule) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RectangleShape,
        containerColor = FieldBgColor,
        title = { Text(dialogTitle, fontFamily = UndertaleFont, color = CyanAccent, fontSize = 20.sp) },
        text = {
            Column {
                RetroTextField(value = title, onValueChange = { title = it }, placeholder = "название")
                RetroTextField(value = desc, onValueChange = { desc = it }, placeholder = "описание")
                RetroTextField(value = hourText, onValueChange = { hourText = it }, placeholder = "час начала (9-19)")
                RetroTextField(value = durationText, onValueChange = { durationText = it }, placeholder = "длительность (часов)")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isSchedule,
                        onCheckedChange = { isSchedule = it },
                        colors = CheckboxDefaults.colors(checkedColor = CyanAccent)
                    )
                    Text("Это жёсткое расписание", fontFamily = UndertaleFont, color = Color.White, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val start = hourText.toIntOrNull()?.coerceIn(9, 19) ?: 12
                val dur = durationText.toIntOrNull()?.coerceIn(1, 20 - start) ?: 1
                onSave(
                    initial.copy(
                        title = title,
                        description = desc,
                        startHour = start,
                        durationHours = dur,
                        isSchedule = isSchedule
                    )
                )
            }) {
                Text("СОХРАНИТЬ", fontFamily = MonsterFont, color = CyanAccent, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ОТМЕНА", fontFamily = UndertaleFont, color = Color.Gray, fontSize = 13.sp)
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
