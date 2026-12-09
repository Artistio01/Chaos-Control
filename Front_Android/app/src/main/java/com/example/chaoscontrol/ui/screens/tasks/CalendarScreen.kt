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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.chaoscontrol.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chaoscontrol.data.Task
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.ResolverStyle
import java.time.format.DateTimeFormatter
import java.time.Duration
import java.util.Locale
import com.example.chaoscontrol.data.TaskPriority
import com.example.chaoscontrol.ui.components.RetroTextField
import com.example.chaoscontrol.ui.theme.*


@Composable
fun CalendarScreen(
    onOpenMenu: () -> Unit = {},
    onSelectTab: (String) -> Unit = {},
    tasksViewModel: TasksViewModel = viewModel(),
    selectedDate: LocalDate = LocalDate.now(),
    onDateChange: (LocalDate) -> Unit = {}
) {
    val uiState by tasksViewModel.uiState.collectAsState()
    val events = uiState.tasks

    LaunchedEffect(Unit) {
        tasksViewModel.loadTasks()
    }

    var editingEvent by remember { mutableStateOf<Task?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val hours = (0..23).toList()
    val hourHeight = 68.dp

    val deadlineFormatter = DateTimeFormatter.ofPattern(
        "d MMMM",
        Locale("ru", "RU")
    )

    val deadlineTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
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
            // Загрузка задач
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = CyanAccent,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp)
                )
            }

// Ошибка подключения к backend
            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = Color(0xFFFF5555),
                    fontFamily = UndertaleFont,
                    fontSize = 13.sp
                )

                TextButton(
                    onClick = {
                        tasksViewModel.loadTasks()
                    },
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = "ПОВТОРИТЬ",
                        fontFamily = UndertaleFont,
                        color = CyanAccent
                    )
                }
            }
            // Задачи без указанного времени
            val tasksWithoutTime = events.filter {
                it.dueDate == selectedDate && it.dueTime == null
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
                            .clickable(enabled = !uiState.isLoading) {
                                editingEvent = event
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = event.title,
                            fontFamily = UndertaleFont,
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                            textDecoration = if (event.isCompleted) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        )

                        if (event.priority != TaskPriority.NONE) {
                            PixelHeartIcon(
                                priority = event.priority,
                                modifier = Modifier.offset(y = 4.dp),
                                size = 16.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val deadlineLaneWidth = 34.dp

                val dayDeadlines = events.filter {
                    it.deadline == selectedDate && !it.isCompleted
                }

                val availableWidth = maxWidth - 60.dp -
                        if (dayDeadlines.isNotEmpty()) {
                            deadlineLaneWidth
                        } else {
                            0.dp
                        }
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
                                text = "$hour:00",
                                fontFamily = MonsterFont,
                                fontSize = 10.sp,
                                color = CyanAccent,
                                modifier = Modifier.padding(
                                    start = 4.dp,
                                    top = 4.dp
                                ).offset(x = (-8).dp, y = (-6).dp)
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
                val dayEvents = events.filter {
                    it.dueDate == selectedDate && it.dueTime != null
                }

                val placements = calculateTaskPlacements(
                    dayEvents,
                    hourHeight.value
                )

                placements.forEach { placement ->

                    val event = placement.task

                    val columnWidth =
                        availableWidth / placement.columnCount.toFloat()

                    val time = event.dueTime!!

                    val offsetTop = hourHeight *
                            (time.hour + time.minute / 60f) + 8.dp

                    // Рассчитываем продолжительность задачи в минутах
                    val durationMinutes = event.dueEndTime?.let { endTime ->
                        Duration.between(time, endTime).toMinutes()
                    } ?: 60L

                    // Высота блока пропорциональна продолжительности
                    val blockHeight = (
                            hourHeight * (durationMinutes / 60f) - 4.dp
                            ).coerceAtLeast(12.dp)

                    val bgColor = AppBgColor

                    val borderColor = Color.White

                    Row(
                        modifier = Modifier
                            .padding(
                                start = 56.dp + columnWidth * placement.column.toFloat(),
                                top = offsetTop
                            )
                            .width(
                                (columnWidth - 4.dp).coerceAtLeast(1.dp)
                            )
                            .height(blockHeight)
                            .background(bgColor, RectangleShape)
                            .border(2.dp, borderColor, RectangleShape)
                            .clickable(enabled = !uiState.isLoading) {
                                editingEvent = event
                            } // 1 нажатие -> редактирование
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
                                    color = Color.White,
                                    textDecoration = if (event.isCompleted) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                )
                            }

                            event.deadline?.let { deadline ->
                                val time = event.deadlineTime?.format(
                                    deadlineTimeFormatter
                                ).orEmpty()

                                Text(
                                    text = "до ${deadline.format(deadlineFormatter)} $time".trim(),
                                    fontFamily = UndertaleFont,
                                    fontSize = 10.sp,
                                    color = if (event.isOverdue) {
                                        Color.Gray
                                    } else {
                                        Color.LightGray
                                    },
                                    maxLines = 1
                                )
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
                            PixelHeartIcon(
                                priority = event.priority,
                                modifier = Modifier.offset(y = 4.dp),
                                size = 16.dp
                            )
                        }
                    }
                }

                // Отображение дедлайнов справа от задач
                dayDeadlines.forEach { task ->

                    val time = task.deadlineTime ?: LocalTime.of(23, 59)

                    val deadlineOffset = (
                            hourHeight * (time.hour + time.minute / 60f) - 38.dp
                            ).coerceIn(
                            0.dp,
                            hourHeight * 24f - 28.dp
                        )

                    PixelFlameIcon(
                        isOverdue = task.isOverdue,
                        size = 38.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = deadlineOffset)
                            .clickable(enabled = !uiState.isLoading) {
                                editingEvent = task
                            }
                    )
                }
            }
        }
    }

    // Диалог редактирования (1 нажатие на блок)
    if (editingEvent != null) {
        CalendarEventDialog(
            dialogTitle = "Редактировать",
            isLoading = uiState.isLoading,
            serverError = uiState.errorMessage,
            initial = editingEvent!!,
            onDismiss = { editingEvent = null },
            onSave = { updated ->
                tasksViewModel.updateTask(updated) {
                    editingEvent = null
                }
            },
            onDelete = {
                editingEvent?.let { task ->
                    tasksViewModel.deleteTask(task.id) {
                        editingEvent = null
                    }
                }
            }
        )
    }

    // Диалог создания (по кнопке "+")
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
}

private data class CalendarTaskPlacement(
    val task: Task,
    val column: Int,
    val columnCount: Int
)

// Распределение пересекающихся задач по колонкам
private fun calculateTaskPlacements(
    tasks: List<Task>,
    hourHeightDp: Float
): List<CalendarTaskPlacement> {

    val sortedTasks = tasks
        .filter { it.dueTime != null }
        .sortedBy { it.dueTime }

    val result = mutableListOf<CalendarTaskPlacement>()

    val group = mutableListOf<Pair<Task, Int>>()
    val columnEnds = mutableListOf<Float>()

    fun finishGroup() {
        val count = columnEnds.size

        group.forEach { (task, column) ->
            result.add(
                CalendarTaskPlacement(
                    task = task,
                    column = column,
                    columnCount = count
                )
            )
        }

        group.clear()
        columnEnds.clear()
    }

    sortedTasks.forEach { task ->

        val time = task.dueTime!!

        val start = time.hour * 60f + time.minute

        val duration = task.dueEndTime?.let {
            Duration.between(time, it).toMinutes()
        } ?: 60L

        val height = (
                hourHeightDp * duration / 60f - 4f
                ).coerceAtLeast(12f)

        val end = start + height / hourHeightDp * 60f

        if (group.isNotEmpty() &&
            start >= columnEnds.maxOrNull()!!
        ) {
            finishGroup()
        }

        var column = columnEnds.indexOfFirst {
            it <= start
        }

        if (column == -1) {
            column = columnEnds.size
            columnEnds.add(end)
        } else {
            columnEnds[column] = end
        }

        group.add(task to column)
    }

    finishGroup()

    return result
}

@Composable
private fun CalendarEventDialog(
    dialogTitle: String,
    initial: Task,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit,
    onDelete: (() -> Unit)? = null,
    isLoading: Boolean = false,
    serverError: String? = null
) {
    var title by remember { mutableStateOf(initial.title) }
    var desc by remember { mutableStateOf(initial.description) }
    var priority by remember {
        mutableStateOf(initial.priority)
    }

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

    var endTimeText by remember {
        mutableStateOf(
            initial.dueEndTime?.format(
                DateTimeFormatter.ofPattern("HH:mm")
            ).orEmpty()
        )
    }

    var deadlineText by remember {
        mutableStateOf(
            initial.deadline?.toString().orEmpty()
        )
    }

    var deadlineTimeText by remember {
        mutableStateOf(
            initial.deadlineTime?.format(
                DateTimeFormatter.ofPattern("HH:mm")
            ).orEmpty()
        )
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = {
            if (!isLoading) onDismiss()
        },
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
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),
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
                    placeholder = "начало (ЧЧ:ММ)"
                )

                RetroTextField(
                    value = endTimeText,
                    onValueChange = { endTimeText = it },
                    placeholder = "конец (ЧЧ:ММ)"
                )

                Text(
                    text = "Дедлайн",
                    fontFamily = UndertaleFont,
                    fontSize = 14.sp,
                    color = Color.White
                )

                RetroTextField(
                    value = deadlineText,
                    onValueChange = { deadlineText = it },
                    placeholder = "дата дедлайна (ГГГГ-ММ-ДД)"
                )

                RetroTextField(
                    value = deadlineTimeText,
                    onValueChange = { deadlineTimeText = it },
                    placeholder = "время дедлайна (ЧЧ:ММ)"
                )

                Text(
                    text = "Приоритет",
                    fontFamily = UndertaleFont,
                    fontSize = 14.sp,
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TaskPriority.entries.forEach { item ->
                        Box(
                            modifier = Modifier
                                .border(
                                    width = 2.dp,
                                    color = if (priority == item)
                                        CyanAccent else Color.Transparent
                                )
                                .clickable(enabled = !isLoading) {
                                    priority = item
                                }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelHeartIcon(
                                priority = item,
                                size = 22.dp
                            )
                        }
                    }
                }

                (errorMessage ?: serverError)?.let {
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
                enabled = !isLoading,
                onClick = {
                    val date = runCatching {
                        LocalDate.parse(dateText.trim())
                    }.getOrNull()

                    val time = if (timeText.isBlank()) {
                        null
                    } else {
                        runCatching {
                            LocalTime.parse(
                                timeText.trim(),
                                DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT)
                            )
                        }.getOrNull()
                    }

                    val endTime = if (endTimeText.isBlank()) {
                        null
                    } else {
                        runCatching {
                            LocalTime.parse(
                                endTimeText.trim(),
                                DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT)
                            )
                        }.getOrNull()
                    }

                    val deadlineDate = if (deadlineText.isBlank()) {
                        null
                    } else {
                        runCatching {
                            LocalDate.parse(deadlineText.trim())
                        }.getOrNull()
                    }

                    val deadlineTime = if (deadlineTimeText.isBlank()) {
                        null
                    } else {
                        runCatching {
                            LocalTime.parse(
                                deadlineTimeText.trim(),
                                DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT)
                            )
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

                        endTimeText.isNotBlank() && endTime == null -> {
                            errorMessage = "Некорректное время окончания"
                        }

                        endTime != null && time == null -> {
                            errorMessage = "Укажите время начала"
                        }

                        endTime != null && time != null && !endTime.isAfter(time) -> {
                            errorMessage = "Конец должен быть позже начала"
                        }

                        deadlineText.isNotBlank() && deadlineDate == null -> {
                            errorMessage = "Некорректная дата дедлайна"
                        }

                        deadlineTimeText.isNotBlank() && deadlineTime == null -> {
                            errorMessage = "Некорректное время дедлайна"
                        }

                        deadlineTime != null && deadlineDate == null -> {
                            errorMessage = "Укажите дату дедлайна"
                        }

                        else -> {
                            onSave(
                                initial.copy(
                                    title = title.trim(),
                                    description = desc,
                                    dueDate = date,
                                    dueTime = time,
                                    dueEndTime = endTime,
                                    priority = priority,
                                    deadline = deadlineDate,
                                    deadlineTime = deadlineTime
                                )
                            )
                        }
                    }
                }
            ) {
                Text(
                    text = if (isLoading) "СОХРАНЕНИЕ..." else "СОХРАНИТЬ",
                    fontFamily = UndertaleFont,
                    color = CyanAccent,
                    fontSize = 12.sp
                )
            }
        },

        dismissButton = {
            Row {
                if (onDelete != null) {

                    TextButton(
                        enabled = !isLoading,
                        onClick = {
                            showDeleteConfirmation = true
                        }
                    ) {
                        Text(
                            text = "УДАЛИТЬ",
                            fontFamily = UndertaleFont,
                            color = Color(0xFFFF5555),
                            fontSize = 13.sp
                        )
                    }
                }

                TextButton(enabled = !isLoading, onClick = onDismiss) {
                    Text(
                        text = "ОТМЕНА",
                        fontFamily = UndertaleFont,
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }
            }
        }
    )
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    showDeleteConfirmation = false
                }
            },
            shape = RectangleShape,
            containerColor = FieldBgColor,

            title = {
                Text(
                    text = "Удалить задачу?",
                    fontFamily = UndertaleFont,
                    color = Color.White
                )
            },

            text = {
                Text(
                    text = "Это действие нельзя отменить",
                    fontFamily = UndertaleFont,
                    color = Color.Gray
                )
            },

            confirmButton = {

                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete?.invoke()
                    }
                ) {
                    Text(
                        text = "УДАЛИТЬ",
                        fontFamily = UndertaleFont,
                        color = Color(0xFFFF5555)
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        showDeleteConfirmation = false
                    }
                ) {
                    Text(
                        text = "ОТМЕНА",
                        fontFamily = UndertaleFont,
                        color = CyanAccent
                    )
                }
            }
        )
    }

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
            Canvas(modifier = Modifier.size(18.dp)) {
                val pixels = listOf(
                    "000100000",
                    "001100000",
                    "011000000",
                    "111111111",
                    "111111111",
                    "011000000",
                    "001100000",
                    "000100000"
                )

                val pixel = size.width / 9f

                pixels.forEachIndexed { y, row ->
                    row.forEachIndexed { x, value ->
                        if (value == '1') {
                            drawRect(
                                color = CyanAccent,
                                topLeft = Offset(x * pixel, y * pixel),
                                size = Size(pixel, pixel)
                            )
                        }
                    }
                }
            }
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
