package com.example.chaoscontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.chaoscontrol.ui.screens.auth.AuthViewModel
import com.example.chaoscontrol.ui.screens.auth.LoginScreen
import com.example.chaoscontrol.ui.screens.auth.RegisterScreen
import com.example.chaoscontrol.ui.screens.auth.WelcomeScreen
import com.example.chaoscontrol.ui.screens.tasks.CalendarScreen
import com.example.chaoscontrol.ui.theme.AppBgColor
import com.example.chaoscontrol.ui.theme.ChaosControlTheme
import com.example.chaoscontrol.ui.theme.CyanAccent
import com.example.chaoscontrol.ui.components.UnderlinedLink
import com.example.chaoscontrol.ui.screens.auth.*
import com.example.chaoscontrol.ui.theme.*
import com.example.chaoscontrol.ui.screens.tasks.TasksScreen
import com.example.chaoscontrol.data.remote.RetrofitClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализация сетевого клиента
        RetrofitClient.init(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                CyanAccent.toArgb(),
                CyanAccent.toArgb()
            )
        )
        setContent {
            ChaosControlTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = AppBgColor
                ) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    val isAuthorized by RetrofitClient.tokenStorage
        .isAuthorized.collectAsState()

// Возврат на экран входа при истечении сессии
    LaunchedEffect(isAuthorized) {
        if (!isAuthorized &&
            navController.currentDestination?.route == "calendar"
        ) {
            navController.navigate("login") {
                popUpTo("calendar") {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "welcome",
        modifier = modifier
    ) {
        composable("welcome") {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate("login") },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }

        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate("register") {
                        popUpTo("welcome")
                    }
                },
                onLoginSuccess = {
                    navController.navigate("calendar") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("welcome")
                    }
                },
                onRegisterSuccess = {
                    navController.navigate("calendar") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }

        // Главный экран с календарем
        composable("calendar") {
            CalendarScreen(
                onOpenMenu = {
                    // Удаляем токены при выходе из аккаунта
                    RetrofitClient.tokenStorage.clearTokens()

                    navController.navigate("welcome") {
                        popUpTo("calendar") { inclusive = true }
                    }
                }
            )
        }
    }
}
