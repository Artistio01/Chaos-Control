package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.R

@Composable
fun TaskTopBar(
    title: String = "Сегодня",
    onCategoryClick: () -> Unit = {},
    onSortClick: () -> Unit = {},
    onPeriodClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = Color(0xFFE6E6E6),
                fontSize = 24.sp,
                fontFamily = FontFamily.Monospace
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onCategoryClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_category),
                        contentDescription = "Выбор категории",
                        tint = Color.Unspecified
                    )
                }
                IconButton(onClick = onSortClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.sliders),
                        contentDescription = "Выбор сортировки",
                        tint = Color.Unspecified
                    )
                }
                IconButton(onClick = onPeriodClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.calendar_month),
                        contentDescription = "Выбор периода времени",
                        tint = Color.Unspecified
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = Color(0xFFE6E6E6)
        )
    }
}