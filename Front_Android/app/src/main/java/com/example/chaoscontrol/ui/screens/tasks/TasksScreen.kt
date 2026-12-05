package com.example.chaoscontrol.ui.screens.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Scaffold
import com.example.chaoscontrol.ui.theme.AppBgColor
import com.example.chaoscontrol.ui.theme.ChaosControlTheme
import com.example.chaoscontrol.ui.theme.CyanAccent
import com.example.chaoscontrol.ui.theme.UndertaleFont

@Composable
fun TasksScreen(
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppBgColor,
        topBar = {
            TaskTopBar(
                title = "Сегодня"
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "СПИСОК — шаг 1",
                fontFamily = UndertaleFont,
                color = CyanAccent,
                fontSize = 18.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TasksScreenPreview() {
    ChaosControlTheme {
        TasksScreen()
    }
}