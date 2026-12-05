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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.ui.theme.CyanAccent

@Composable
fun TaskCard(
    title: String,
    description: String,
    priority: TaskPriority,
    isCompleted: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onPriorityClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = CyanAccent
) {
    val textColor = Color(0xFFE6E6E6)
    val descriptionColor = Color(0xFFBDBDBD)
    val titleDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None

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
                checkedHeartColor = accentColor
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = textColor,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    textDecoration = titleDecoration,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        color = descriptionColor,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            PixelHeartIcon(
                priority = priority,
                modifier = Modifier
                    .clickable { onPriorityClick() }
                    .padding(4.dp)
            )
        }
    }
}
