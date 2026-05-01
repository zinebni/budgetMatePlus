// presentation/navigation/AppNavHost.kt
package com.budgetmate.plus.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.budgetmate.plus.presentation.about.AboutScreen
import com.budgetmate.plus.presentation.budget.BudgetScreen
import com.budgetmate.plus.presentation.categories.CategoryScreen
import com.budgetmate.plus.presentation.dashboard.DashboardScreen
import com.budgetmate.plus.presentation.savings.SavingsScreen
import com.budgetmate.plus.presentation.transactions.AddTransactionScreen
import com.budgetmate.plus.presentation.transactions.TransactionScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) { DashboardScreen(navController) }
        composable(Screen.Transactions.route) { TransactionScreen(navController) }
        composable(Screen.AddTransaction.route) { AddTransactionScreen(navController) }
        composable(Screen.Budget.route) { BudgetScreen(navController) }
        composable(Screen.Savings.route) { SavingsScreen() }
        composable(Screen.Categories.route) { CategoryScreen() }
        composable(Screen.About.route) { AboutScreen() }
    }
}