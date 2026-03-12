package com.example.eventosya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eventosya.data.preferences.ThemePreferences
import com.example.eventosya.ui.screens.admin.AdminNavigation
import com.example.eventosya.ui.screens.login.LoginScreen
import com.example.eventosya.ui.screens.login.LoginViewModel
import com.example.eventosya.ui.screens.register.RegisterScreen
import com.example.eventosya.ui.screens.register.RegisterViewModel
import com.example.eventosya.ui.theme.EventosYATheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val preferences = remember { ThemePreferences(context.applicationContext) }
            val dynamicColorEnabled by preferences.dynamicColorEnabled.collectAsState(initial = false)
            val highContrastEnabled by preferences.highContrastEnabled.collectAsState(initial = false)

            EventosYATheme(
                dynamicColor = dynamicColorEnabled
            ) {
                val navController = rememberNavController()
                val auth = FirebaseAuth.getInstance()
                
                val startDestination = if (auth.currentUser != null) "admin" else "login"

                NavHost(navController = navController, startDestination = startDestination) {
                    composable("login") {
                        val loginViewModel: LoginViewModel = viewModel()
                        val loginState = loginViewModel.uiState

                        LaunchedEffect(loginState.isLoginSuccess) {
                            if(loginState.isLoginSuccess) {
                                navController.navigate("admin") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        }

                        LoginScreen(
                            viewModel = loginViewModel,
                            onNavigateToRegister = {
                                navController.navigate("register")
                            }
                        )
                    }
                    composable("register") {
                        val registerViewModel: RegisterViewModel = viewModel()
                        RegisterScreen(
                            viewModel = registerViewModel,
                            onRegisterSuccess = {
                                navController.navigate("admin") {
                                    popUpTo("register") { inclusive = true }
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("admin") {
                        AdminNavigation(
                            onLogout = {
                                auth.signOut()
                                navController.navigate("login") {
                                    popUpTo("admin") { inclusive = true }
                                }
                            },
                            dynamicColor = dynamicColorEnabled,
                            onDynamicColorChange = { enabled ->
                                scope.launch { preferences.setDynamicColorEnabled(enabled) }
                            },
                            highContrast = highContrastEnabled,
                            onHighContrastChange = { enabled ->
                                scope.launch { preferences.setHighContrastEnabled(enabled) }
                            }
                        )
                    }
                }
            }
        }
    }
}
