
package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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

@Composable
fun TaskCard(
    title: String,
    description: String,
    priority: TaskPriority,
    isCompleted: Boolean,
    deadlineDate: String?,
    deadlineTime: String?,
    onCheckedChange: (Boolean) -> Unit,
    onPriorityClick: () -> Unit,
    onDescriptionClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = CyanAccent
) {
    val textColor = Color(0xFFE6E6E6)
    val descriptionColor = Color(0xFFBDBDBD)

    UndertaleCardBox(
        modifier = modifier.fillMaxWidth(),
        isCompleted = isCompleted,
        accentColor = accentColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelCheckbox(
                checked = isCompleted,
                onCheckedChange = onCheckedChange,
                size = 17.dp,
                checkedHeartColor = accentColor
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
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

                Spacer(modifier = Modifier.height(3.dp))

                if (description.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = description,
                            color = descriptionColor,
                            fontSize = 10.sp,
                            fontFamily = UndertaleFont,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )

                        Text(
                            text = "...",
                            color = descriptionColor,
                            fontSize = 12.sp,
                            fontFamily = UndertaleFont,
                            modifier = Modifier
                                .clickable {
                                    onDescriptionClick()
                                }
                                .padding(start = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(5.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!deadlineDate.isNullOrBlank()) {
                    Text(
                        text = deadlineDate,
                        color = textColor,
                        fontSize = 9.sp,
                        fontFamily = UndertaleFont
                    )
                }

                if (!deadlineTime.isNullOrBlank()) {
                    Text(
                        text = deadlineTime,
                        color = descriptionColor,
                        fontSize = 9.sp,
                        fontFamily = UndertaleFont
                    )
                }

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
                }
            }
        }
    }
}
