// presentation/budget/BudgetScreen.kt
package com.budgetmate.plus.presentation.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.budgetmate.plus.presentation.dashboard.EmptyState
import com.budgetmate.plus.ui.theme.BackgroundDark
import com.budgetmate.plus.ui.theme.TextSecondary

@Composable
fun BudgetScreen(navController: NavController) {
    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundDark).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Budget",
                style = MaterialTheme.typography.headlineSmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(12.dp))
            EmptyState("No budgets yet")
        }
    }
}

