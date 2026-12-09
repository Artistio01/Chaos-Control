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

@Composable
fun ChaosLogo(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Верхний кусок — CHAOS
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                id = com.example.chaoscontrol.R.drawable.chaos_logo
            ),
            contentDescription = "Chaos",
            modifier = Modifier.width(195.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.FillWidth
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Нижний кусок — CTRL
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                id = com.example.chaoscontrol.R.drawable.cntr_logo
            ),
            contentDescription = "Control",
            modifier = Modifier.width(220.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.FillWidth
        )
    }
}


// 2. ЭКРАН ВХОДА (Login Screen)
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showForgotDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgColor)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Вход",
            fontFamily = UndertaleFont,
            fontSize = 32.sp,
            color = CyanAccent
        )

        Spacer(modifier = Modifier.height(16.dp))

        RetroTextField(
            value = username,
            onValueChange = { username = it; viewModel.clearMessages() },
            placeholder = "имя пользователя"
        )

        RetroTextField(
            value = password,
            onValueChange = { password = it; viewModel.clearMessages() },
            placeholder = "пароль",
            isPassword = true
        )

        UnderlinedLink(
            text = "Забыли пароль?",
            onClick = { showForgotDialog = true },
            fontSize = 13
        )

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.errorMessage!!,
                fontFamily = UndertaleFont,
                color = ErrorRed,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EnterButton(
                onClick = { viewModel.login(username, password, onLoginSuccess) },
                isLoading = uiState.isLoading
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            UnderlinedLink(
                text = "Нет аккаунта?",
                onClick = {
                    viewModel.clearMessages()
                    onNavigateToRegister()
                },
                fontSize = 15
            )
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            shape = RectangleShape,
            containerColor = FieldBgColor,
            title = { Text("Восстановление", fontFamily = UndertaleFont, color = CyanAccent) },
            text = {
                Text(
                    "Функция сброса пароля в разработке. Для тестового входа используйте логин admin и пароль 123456.",
                    fontFamily = UndertaleFont,
                    color = Color.White,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("ОК", fontFamily = MonsterFont, color = CyanAccent)
                }
            }
        )
    }
}

// 3. ЭКРАН РЕГИСТРАЦИИ (вариант 2 с повтором пароля)
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBgColor)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Регистрация",
            fontFamily = UndertaleFont,
            fontSize = 30.sp,
            color = CyanAccent
        )

        Spacer(modifier = Modifier.height(16.dp))

        RetroTextField(
            value = username,
            onValueChange = { username = it; viewModel.clearMessages() },
            placeholder = "имя пользователя"
        )

        RetroTextField(
            value = password,
            onValueChange = { password = it; viewModel.clearMessages() },
            placeholder = "пароль",
            isPassword = true
        )

        RetroTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; viewModel.clearMessages() },
            placeholder = "повторите пароль",
            isPassword = true
        )

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.errorMessage!!,
                fontFamily = UndertaleFont,
                color = ErrorRed,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EnterButton(
                onClick = { viewModel.register(username, password, confirmPassword, onRegisterSuccess) },
                isLoading = uiState.isLoading
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            UnderlinedLink(
                text = "Уже есть аккаунт?",
                onClick = {
                    viewModel.clearMessages()
                    onNavigateToLogin()
                },
                fontSize = 15
            )
        }
    }
}
