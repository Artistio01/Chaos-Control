
package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.ui.theme.CyanAccent
import com.example.chaoscontrol.ui.theme.UndertaleFont
import androidx.compose.foundation.layout.widthIn
import com.example.chaoscontrol.data.TaskPriority
import com.example.chaoscontrol.data.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TaskCard(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onPriorityClick: () -> Unit,
    onDescriptionClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = CyanAccent
) {
    val title = task.title
    val description = task.description
    val priority = task.priority
    val isCompleted = task.isCompleted

    val today = LocalDate.now()

    val deadlineDate = task.deadline?.let { date ->
        when (date) {
            today -> "Сегодня"
            today.plusDays(1) -> "Завтра"
            else -> date.format(
                DateTimeFormatter.ofPattern("dd/MM")
            )
        }
    }

    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    val deadlineTime = task.deadlineTime?.format(timeFormatter)

    val textColor = Color(0xFFE6E6E6)
    val descriptionColor = Color(0xFFBDBDBD)

    UndertaleCardBox(
        modifier = modifier
            .fillMaxWidth()
            .height(67.dp)
            .clickable {
                onDescriptionClick()
            },
        isCompleted = isCompleted,
        accentColor = accentColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Левая часть карточки
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                // Первая строка: квадратик и название
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelCheckbox(
                        checked = isCompleted,
                        onCheckedChange = onCheckedChange,
                        size = 19.dp,
                        checkedHeartColor = accentColor
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = title,
                        color = textColor,
                        fontSize = 14.sp,
                        fontFamily = UndertaleFont,
                        textDecoration = if (isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Вторая строка: описание под квадратиком
                if (description.isNotBlank()) {
                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = description,
                            color = descriptionColor,
                            fontSize = 10.sp,
                            lineHeight = 10.sp,
                            fontFamily = UndertaleFont,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.widthIn(max = 197.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "...",
                            color = descriptionColor,
                            fontSize = 10.sp,
                            lineHeight = 10.sp,
                            fontFamily = UndertaleFont
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(5.dp))

            // Правая часть: дедлайн и сердечко
            Column(
                modifier = Modifier.width(34.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.size(
                        width = 34.dp,
                        height = 28.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (!deadlineDate.isNullOrBlank()) {
                        Text(
                            text = deadlineDate,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontFamily = UndertaleFont,
                            lineHeight = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    if (!deadlineTime.isNullOrBlank()) {
                        Text(
                            text = deadlineTime,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontFamily = UndertaleFont,
                            lineHeight = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                if (!isCompleted) {
                    PixelHeartIcon(
                        priority = priority,
                        modifier = Modifier
                            .clickable {
                                onPriorityClick()
                            }
                            .padding(3.dp),
                        size = 14.dp
                    )
                } else {
                    Spacer(modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
