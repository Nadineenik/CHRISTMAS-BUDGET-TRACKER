package com.nadinee.christmasbudgettracker.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nadinee.christmasbudgettracker.domain.repository.BudgetRepository
import com.nadinee.christmasbudgettracker.presentation.addexpense.AddEditExpenseScreen
import com.nadinee.christmasbudgettracker.presentation.addexpense.AddEditExpenseViewModel
import com.nadinee.christmasbudgettracker.presentation.analytics.AnalyticsScreen
import com.nadinee.christmasbudgettracker.presentation.analytics.AnalyticsViewModel
import com.nadinee.christmasbudgettracker.presentation.components.ChristmasBottomNavBar
import com.nadinee.christmasbudgettracker.presentation.dashboard.DashboardScreen
import com.nadinee.christmasbudgettracker.presentation.dashboard.DashboardViewModel
import com.nadinee.christmasbudgettracker.presentation.settings.BudgetSettingsScreen
import com.nadinee.christmasbudgettracker.presentation.settings.BudgetSettingsViewModel
import com.nadinee.christmasbudgettracker.presentation.transactions.TransactionsScreen
import com.nadinee.christmasbudgettracker.presentation.transactions.TransactionsViewModel
import com.nadinee.christmasbudgettracker.ui.theme.Champagne
import com.nadinee.christmasbudgettracker.ui.theme.Cream
import com.nadinee.christmasbudgettracker.ui.theme.ForestGreen

@Composable
fun AppNavigation(repository: BudgetRepository) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "dashboard"
    val snackbarHostState = remember { SnackbarHostState() }

    val showBottomBar = currentRoute in setOf("dashboard", "transactions", "analytics", "settings")

    fun navigateTopLevel(target: String) {
        if (target == "dashboard") {
            val popped = navController.popBackStack("dashboard", inclusive = false)
            if (!popped) {
                navController.navigate("dashboard") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        } else {
            navController.navigate(target) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ForestGreen,
                    contentColor = Cream,
                    actionColor = Champagne
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                ChristmasBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { target -> navigateTopLevel(target) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = "dashboard"
            ) {
                composable("dashboard") {
                    val vm: DashboardViewModel = viewModel(
                        factory = DashboardViewModel.factory(repository)
                    )
                    DashboardScreen(
                        viewModel = vm,
                        onAddExpense = { navController.navigate("add_expense/-1") },
                        onEditBudget = { navigateTopLevel("settings") },
                        onOpenTransactions = { navigateTopLevel("transactions") },
                        onOpenAnalytics = { navigateTopLevel("analytics") },
                        onEditExpense = { id -> navController.navigate("add_expense/$id") }
                    )
                }

                composable("transactions") {
                    val vm: TransactionsViewModel = viewModel(
                        factory = TransactionsViewModel.factory(repository)
                    )
                    TransactionsScreen(
                        viewModel = vm,
                        snackbarHostState = snackbarHostState,
                        onAddExpense = { navController.navigate("add_expense/-1") },
                        onEditExpense = { id -> navController.navigate("add_expense/$id") }
                    )
                }

                composable("analytics") {
                    val vm: AnalyticsViewModel = viewModel(
                        factory = AnalyticsViewModel.factory(repository)
                    )
                    AnalyticsScreen(
                        viewModel = vm,
                        onBack = { navigateTopLevel("dashboard") }
                    )
                }

                composable("settings") {
                    val vm: BudgetSettingsViewModel = viewModel(
                        factory = BudgetSettingsViewModel.factory(repository)
                    )
                    BudgetSettingsScreen(
                        viewModel = vm,
                        snackbarHostState = snackbarHostState,
                        onSaved = { navigateTopLevel("dashboard") }
                    )
                }

                composable(
                    route = "add_expense/{expenseId}",
                    arguments = listOf(navArgument("expenseId") { type = NavType.LongType })
                ) { entry ->
                    val expenseId = entry.arguments?.getLong("expenseId")?.takeIf { it > 0L }
                    val vm: AddEditExpenseViewModel = viewModel(
                        factory = AddEditExpenseViewModel.factory(repository, expenseId)
                    )
                    AddEditExpenseScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                        onSaved = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
