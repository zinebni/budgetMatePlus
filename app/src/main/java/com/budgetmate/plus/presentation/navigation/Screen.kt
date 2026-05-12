// presentation/navigation/Screen.kt
package com.budgetmate.plus.presentation.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Transactions : Screen("transactions")
    object AddTransaction : Screen("add_transaction?transactionId={transactionId}") {
        fun createRoute(transactionId: Int = -1) = "add_transaction?transactionId=$transactionId"
    }
    object TransactionDetail : Screen("transaction_detail/{transactionId}") {
        fun createRoute(transactionId: Int) = "transaction_detail/$transactionId"
    }
    object Budget : Screen("budget")
    object Savings : Screen("savings")
    object Categories : Screen("categories")
    object About : Screen("about")
}