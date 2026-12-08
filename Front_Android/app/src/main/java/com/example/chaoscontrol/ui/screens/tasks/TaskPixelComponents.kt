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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
import com.example.chaoscontrol.R
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.ColorMatrix
import com.example.chaoscontrol.ui.theme.CyanAccent
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import com.example.chaoscontrol.data.TaskPriority



//Pixel heart
@Composable
fun PixelHeartIcon(
    priority: TaskPriority,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    heartColorOverride: Color? = null
) {
    val heartColor = heartColorOverride ?: when (priority) {
        TaskPriority.HIGH -> Color(0xFFFF0000)
        TaskPriority.MEDIUM -> Color(0xFFFFBF00)
        TaskPriority.LOW -> Color(0xFF45CC61)
        TaskPriority.NONE -> Color.White
    }

    val imageId = if (
        priority == TaskPriority.NONE &&
        heartColorOverride == null
    ) {
        R.drawable.pixel_heart_outline
    } else {
        R.drawable.pixel_heart
    }

    val bitmap = ImageBitmap.imageResource(imageId)

    Canvas(modifier = modifier.size(size)) {
        drawImage(
            image = bitmap,
            dstSize = IntSize(
                width = this.size.width.toInt(),
                height = this.size.height.toInt()
            ),
            colorFilter = if (
                priority == TaskPriority.NONE &&
                heartColorOverride == null
            ) {
                null
            } else {
                ColorFilter.tint(heartColor)
            },
            filterQuality = FilterQuality.None
        )
    }
}

@Composable
fun PixelFlameIcon(
    isOverdue: Boolean = false,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val bitmap = ImageBitmap.imageResource(
        R.drawable.pixel_flame
    )

    val flameColorFilter = if (isOverdue) {
        ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToSaturation(0f)
            }
        )
    } else {
        null
    }

    val colorFilter = if (isOverdue) {
        ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToSaturation(0f)
            }
        )
    } else {
        null
    }

    Canvas(modifier = modifier.size(size)) {
        val scale = minOf(
            this.size.width / bitmap.width,
            this.size.height / bitmap.height
        )

        val imageWidth = (bitmap.width * scale).toInt()
        val imageHeight = (bitmap.height * scale).toInt()

        drawImage(
            image = bitmap,
            dstSize = IntSize(imageWidth, imageHeight),
            dstOffset = IntOffset(
                ((this.size.width - imageWidth) / 2).toInt(),
                ((this.size.height - imageHeight) / 2).toInt()
            ),
            colorFilter = colorFilter,
            filterQuality = FilterQuality.None
        )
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
