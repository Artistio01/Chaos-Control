package com.example.chaoscontrol.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaoscontrol.ui.components.*
import com.example.chaoscontrol.ui.theme.*

// 1. ПРИВЕТСТВЕННЫЙ ЭКРАН (Welcome Page)
@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgColor)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1.2f))

        ChaosLogo()

        Spacer(modifier = Modifier.weight(0.8f))

        UnderlinedLink(text = "Войти", onClick = onNavigateToLogin, fontSize = 18)
        Spacer(modifier = Modifier.height(16.dp))
        UnderlinedLink(text = "Зарегистрироваться", onClick = onNavigateToRegister, fontSize = 18)

        Spacer(modifier = Modifier.weight(0.6f))
    }
}
