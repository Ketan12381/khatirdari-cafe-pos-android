package com.khatirdaricafe.pos.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.khatirdaricafe.pos.ui.screens.customers.CustomersScreen
import com.khatirdaricafe.pos.ui.screens.history.InvoiceHistoryScreen
import com.khatirdaricafe.pos.ui.screens.pos.PosScreen
import com.khatirdaricafe.pos.ui.screens.pos.PosViewModel
import com.khatirdaricafe.pos.ui.theme.CreamSurface
import com.khatirdaricafe.pos.ui.theme.DeepEspresso
import com.khatirdaricafe.pos.ui.theme.RoyalMaroon
import com.khatirdaricafe.pos.ui.theme.WarmGold

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Pos : Screen("pos", "Menu", Icons.Default.Restaurant)
    data object Customers : Screen("customers", "Customers", Icons.Default.People)
    data object History : Screen("history", "Bills", Icons.Default.Receipt)
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val posViewModel: PosViewModel = viewModel()
    val screens = listOf(Screen.Pos, Screen.Customers, Screen.History)

    Scaffold(
        containerColor = CreamSurface,
        bottomBar = {
            NavigationBar(containerColor = DeepEspresso) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                screens.forEach { screen ->
                    val selected =
                        currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = WarmGold,
                            selectedTextColor = WarmGold,
                            unselectedIconColor = CreamSurface.copy(alpha = 0.6f),
                            unselectedTextColor = CreamSurface.copy(alpha = 0.6f),
                            indicatorColor = RoyalMaroon
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Pos.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Pos.route) { PosScreen(viewModel = posViewModel) }
            composable(Screen.Customers.route) {
                CustomersScreen(
                    onEditBill = { invoice ->
                        posViewModel.loadInvoiceForEdit(invoice)
                        navController.navigate(Screen.Pos.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Screen.History.route) {
                InvoiceHistoryScreen(
                    onEditBill = { invoice ->
                        posViewModel.loadInvoiceForEdit(invoice)
                        navController.navigate(Screen.Pos.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
