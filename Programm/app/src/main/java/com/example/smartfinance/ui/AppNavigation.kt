package com.example.smartfinance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun SmartFinanceApp(viewModel: TransactionViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Проверяем, открыта ли сейчас клавиатура
    val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // Показываем нижнюю капсулу только на основных экранах и только когда закрыта клавиатура
    val showBottomBar = currentRoute in listOf("home", "subscriptions", "ai_chat") && !isKeyboardOpen

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                FloatingPillNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onAddTransactionClick = { type, category ->
                        navController.navigate("add_transaction/$type/$category")
                    }
                )
            }

            composable(
                route = "add_transaction/{type}/{category}",
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("category") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: "expense"
                val category = backStackEntry.arguments?.getString("category") ?: "Еда"

                AddTransactionScreen(
                    initialType = type,
                    initialCategory = category,
                    onSave = { amount, finalType, finalCategory, note ->
                        viewModel.addTransaction(
                            amount = amount,
                            type = finalType,
                            category = finalCategory,
                            note = note.ifBlank { null }
                        )
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("subscriptions") {
                SubscriptionsScreen(viewModel = viewModel)
            }

            composable("ai_chat") {
                AiAssistantScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun FloatingPillNavigationBar(navController: NavHostController) {
    val items = listOf(
        Triple("home", "Обзор", Icons.Default.DonutLarge),
        Triple("subscriptions", "Подписки", Icons.Default.Subscriptions),
        Triple("ai_chat", "ИИ-Советник", Icons.Default.AutoAwesome)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (route, title, icon) ->
                    val isSelected = currentRoute == route
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                            )
                            .clickable {
                                if (!isSelected) {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = title,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}