// presentation/navigation/AppNavHost.kt
package com.budgetmate.plus.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.budgetmate.plus.presentation.about.AboutScreen
import com.budgetmate.plus.presentation.budget.BudgetScreen
import com.budgetmate.plus.presentation.categories.CategoryScreen
import com.budgetmate.plus.presentation.dashboard.DashboardScreen
import com.budgetmate.plus.presentation.savings.SavingsScreen
import com.budgetmate.plus.presentation.transactions.AddTransactionScreen
import com.budgetmate.plus.presentation.transactions.TransactionDetailScreen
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
        
        composable(
            route = Screen.AddTransaction.route,
            arguments = listOf(navArgument("transactionId") { 
                type = NavType.IntType
                defaultValue = -1 
            })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getInt("transactionId") ?: -1
            AddTransactionScreen(navController, transactionId)
        }

        composable(
            route = Screen.TransactionDetail.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.IntType })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getInt("transactionId") ?: -1
            TransactionDetailScreen(navController, transactionId)
        }

        composable(Screen.Budget.route) { BudgetScreen(navController) }
        composable(Screen.Savings.route) { SavingsScreen() }
        composable(Screen.Categories.route) { CategoryScreen() }
        composable(Screen.About.route) { AboutScreen() }
    }
}