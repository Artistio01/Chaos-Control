package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.chaoscontrol.ui.theme.CyanAccent
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import com.example.chaoscontrol.data.TaskPriority


// Пиксельное сердечко 9x8 для отображения приоритета задачи
@Composable
fun PixelHeartIcon(
    priority: TaskPriority,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    heartColorOverride: Color? = null
) {
    // 1 = заливка, 2 = белый контур (для пустого сердечка)
    val filledGrid = listOf(
        "011000110",
        "111101111",
        "111111111",
        "111111111",
        "011111110",
        "001111100",
        "000111000",
        "000010000"
    )

    val outlineGrid = listOf(
        "011000110",
        "100101001",
        "100010001",
        "100000001",
        "010000010",
        "001000100",
        "000101000",
        "000010000"
    )

    val heartColor = heartColorOverride ?: when (priority) {
        TaskPriority.HIGH -> Color(0xFFFF0000)
        TaskPriority.MEDIUM -> Color(0xFFFFBF00)
        TaskPriority.LOW -> Color(0xFF45CC61)
        TaskPriority.NONE -> Color.White
    }

    val grid = if (
        priority == TaskPriority.NONE && heartColorOverride == null
    ) {
        outlineGrid
    } else {
        filledGrid
    }

    Canvas(modifier = modifier.size(size)) {
        val cols = 9f
        val rows = 8f
        val pixelW = this.size.width / cols
        val pixelH = this.size.height / rows

        for (r in grid.indices) {
            for (c in grid[r].indices) {
                if (grid[r][c] == '1') {
                    drawRect(
                        color = heartColor,
                        topLeft = Offset(c * pixelW, r * pixelH),
                        size = Size(pixelW + 0.5f, pixelH + 0.5f)
                    )
                }
            }
        }
    }
}

// Пиксельный квадратный чекбокс для отметки выполнения задачи
@Composable
fun PixelCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 19.dp,
    borderWidth: Dp = 2.dp,
    borderColor: Color = Color(0xFFE6E6E6),
    checkedHeartColor: Color = CyanAccent
) {
    Box(
        modifier = modifier
            .size(size)
            .border(borderWidth, borderColor, RectangleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            PixelHeartIcon(
                priority = TaskPriority.NONE,
                size = 13.dp,
                heartColorOverride = checkedHeartColor
            )
        }
    }
}

// Карточка-контейнер со строгой прямоугольной белой рамкой в стиле Undertale

@Composable
fun UndertaleCardBox(
    modifier: Modifier = Modifier,
    isCompleted: Boolean = false,
    accentColor: Color = CyanAccent,
    content: @Composable () -> Unit
) {
    val borderColor = if (isCompleted) {
        accentColor
    } else {
        Color(0xFFE6E6E6)
    }

    val backgroundColor = if (isCompleted) {
        accentColor.copy(alpha = 0.15f)
    } else {
        Color(0xFF171717)
    }

    val step = with(LocalDensity.current) {
        3.dp.toPx()
    }

    val cardShape = GenericShape { size, _ ->
        val w = size.width
        val h = size.height

        moveTo(step, 0f)
        lineTo(w - step, 0f)
        lineTo(w - step, step)
        lineTo(w, step)

        lineTo(w, h - step)
        lineTo(w - step, h - step)
        lineTo(w - step, h)

        lineTo(step, h)
        lineTo(step, h - step)
        lineTo(0f, h - step)

        lineTo(0f, step)
        lineTo(step, step)
        close()
    }

    Box(
        modifier = modifier
            .background(backgroundColor, cardShape)
            .border(
                width = 2.dp,
                color = borderColor,
                shape = cardShape
            )
            .padding(
                horizontal = 9.dp,
                vertical = 8.dp
            )
    ) {
        content()
    }
}
