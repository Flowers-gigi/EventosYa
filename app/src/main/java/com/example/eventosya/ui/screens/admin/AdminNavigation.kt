package com.example.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.BoxWithConstraints

sealed class AdminScreen(val route: String, val title: String, val icon: ImageVector) {
    object Events : AdminScreen("admin_events", "Eventos", Icons.Default.Event)
    object Tickets : AdminScreen("admin_tickets", "Tickets", Icons.Default.ConfirmationNumber)
    object Profile : AdminScreen("admin_profile", "Perfil", Icons.Default.Person)
}

@Composable
fun AdminNavigation(
    onLogout: () -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(AdminScreen.Events, AdminScreen.Tickets, AdminScreen.Profile)

    BoxWithConstraints {
        val useRail = maxWidth >= 600.dp
        
        Scaffold(
            bottomBar = {
                if (!useRail) {
                    AdminBottomBar(navController, items)
                }
            }
        ) { paddingValues ->
            Row(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                if (useRail) {
                    AdminNavRail(navController, items)
                }
                
                Box(modifier = Modifier.weight(1f)) {
                    AdminNavHost(
                        navController = navController,
                        onLogout = onLogout,
                        dynamicColor = dynamicColor,
                        onDynamicColorChange = onDynamicColorChange,
                        highContrast = highContrast,
                        onHighContrastChange = onHighContrastChange
                    )
                }
            }
        }
    }
}

@Composable
fun AdminNavHost(
    navController: NavHostController,
    onLogout: () -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit
) {
    NavHost(navController, startDestination = AdminScreen.Events.route) {
        composable(AdminScreen.Events.route) {
            AdminHomeScreen(
                onCreateEvent = { navController.navigate("create_event") }
            )
        }
        composable("create_event") {
            CreateEventScreen(onBack = { navController.popBackStack() })
        }
        composable(AdminScreen.Tickets.route) {
            AdminTicketsScreen()
        }
        composable(AdminScreen.Profile.route) {
            AdminProfileScreen(
                onLogout = onLogout,
                dynamicColor = dynamicColor,
                onDynamicColorChange = onDynamicColorChange,
                highContrast = highContrast,
                onHighContrastChange = onHighContrastChange
            )
        }
    }
}

@Composable
fun AdminBottomBar(navController: NavHostController, items: List<AdminScreen>) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Composable
fun AdminNavRail(navController: NavHostController, items: List<AdminScreen>) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationRail {
        items.forEach { screen ->
            NavigationRailItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
