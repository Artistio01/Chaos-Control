package com.example.chaoscontrol

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.chaoscontrol.data.remote.RetrofitClient
import com.example.chaoscontrol.ui.screens.auth.AuthViewModel
import com.example.chaoscontrol.ui.screens.auth.LoginScreen
import com.example.chaoscontrol.ui.screens.auth.RegisterScreen
import com.example.chaoscontrol.ui.screens.auth.WelcomeScreen
import com.example.chaoscontrol.ui.screens.tasks.CalendarScreen
import com.example.chaoscontrol.ui.screens.tasks.TasksScreen
import com.example.chaoscontrol.ui.theme.AppBgColor
import com.example.chaoscontrol.ui.theme.ChaosControlTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализация сетевого клиента
        RetrofitClient.init(applicationContext)

        // Убираем бирюзовую заливку статус-бара
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        // Полностью скрываем верхнюю системную полосу на всех экранах
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }

        setContent {
            ChaosControlTheme {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppBgColor
                ) {
                    AppNavigation(modifier = Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    var selectedDateText by rememberSaveable {
        mutableStateOf(LocalDate.now().toString())
    }

    val selectedDate = LocalDate.parse(selectedDateText)

    val isAuthorized by RetrofitClient.tokenStorage
        .isAuthorized.collectAsState()

    // Возврат на экран входа при истечении сессии
    LaunchedEffect(isAuthorized) {
        val route = navController.currentDestination?.route

        if (!isAuthorized &&
            (route == "calendar" || route == "tasks")
        ) {
            navController.navigate("login") {
                popUpTo(route!!) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isAuthorized) "calendar" else "welcome",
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

        composable("calendar") {
            CalendarScreen(
                selectedDate = selectedDate,
                onDateChange = {
                    selectedDateText = it.toString()
                },
                onOpenMenu = {
                    RetrofitClient.tokenStorage.clearTokens()

                    navController.navigate("welcome") {
                        popUpTo("calendar") { inclusive = true }
                    }
                },
                onSelectTab = { tab ->
                    if (tab == "СПИСОК") {
                        navController.navigate("tasks") {
                            popUpTo("calendar") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable("tasks") {
            TasksScreen(
                selectedDate = selectedDate,
                onDateChange = {
                    selectedDateText = it.toString()
                },
                onLogout = {
                    RetrofitClient.tokenStorage.clearTokens()

                    navController.navigate("welcome") {
                        popUpTo("tasks") { inclusive = true }
                    }
                },
                onSelectTab = { tab ->
                    if (tab == "КАЛЕНДАРЬ") {
                        navController.navigate("calendar") {
                            popUpTo("tasks") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    }
}
