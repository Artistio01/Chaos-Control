package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.R
import com.example.chaoscontrol.ui.theme.UndertaleFont

private val HeaderLineColor = Color(0xFFE6E6E6)
private val ActiveTabFill = Color(0xFF42E8E0)
private val ActiveTabText = Color(0xFF121212)

@Composable
fun TaskTopBar(
    title: String = "Сегодня",
    onCategoryClick: () -> Unit = {},
    onSortClick: () -> Unit = {},
    onPeriodClick: () -> Unit = {},
    selectedTabIndex: Int = 0,
    onMenuClick: () -> Unit = {},
    onTabSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tabs = listOf("СПИСОК", "КАЛЕНДАРЬ", "КАНБАН", "ДИАГРАММА")
    val tabShape = steppedTabShape(step = 6f)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 12.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(bottom = 10.dp, end = 4.dp)
                    .clickable(onClick = onMenuClick),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(HeaderLineColor)
                    )
                }
            }

            tabs.forEachIndexed { index, label ->
                val isSelected = index == selectedTabIndex
                val bgColor = if (isSelected) ActiveTabFill else Color.Transparent
                val textColor = if (isSelected) ActiveTabText else HeaderLineColor

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(bgColor, shape = tabShape)
                        .border(width = 1.5.dp, color = HeaderLineColor, shape = tabShape)
                        .clickable { onTabSelected(index) }
                        .padding(vertical = 8.dp, horizontal = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = textColor,
                        fontSize = 11.sp,
                        lineHeight = 11.sp,
                        letterSpacing = 0.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = UndertaleFont,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 1.5.dp,
            color = HeaderLineColor
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = HeaderLineColor,
                fontSize = 22.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
                fontFamily = UndertaleFont
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable(onClick = onCategoryClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_category),
                        contentDescription = "Выбор категории",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable(onClick = onSortClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.sliders),
                        contentDescription = "Выбор сортировки",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable(onClick = onPeriodClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.calendar_month),
                        contentDescription = "Выбор периода времени",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 1.5.dp,
            color = HeaderLineColor
        )
    }
}

private fun steppedTabShape(step: Float = 6f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val s = step.coerceAtMost(minOf(w, h) / 2f)

    moveTo(s, 0f)
    lineTo(w - s, 0f)
    lineTo(w - s, s)
    lineTo(w, s)
    lineTo(w, h)
    lineTo(0f, h)
    lineTo(0f, s)
    lineTo(s, s)
    close()
}