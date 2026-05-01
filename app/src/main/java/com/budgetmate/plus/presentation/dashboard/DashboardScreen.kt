// presentation/dashboard/DashboardScreen.kt
package com.budgetmate.plus.presentation.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.budgetmate.plus.domain.model.Transaction
import com.budgetmate.plus.domain.model.TransactionType
import com.budgetmate.plus.presentation.navigation.Screen
import com.budgetmate.plus.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    navController: NavController,
    vm: DashboardViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()
    val fmt = NumberFormat.getCurrencyInstance(Locale.FRANCE)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundDark),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // Header gradient
        item {
            Box(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.verticalGradient(listOf(Purple.copy(0.8f), BackgroundDark))
                ).padding(24.dp)
            ) {
                Column {
                    Text("BudgetMate Plus", style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(0.7f))
                    Spacer(Modifier.height(4.dp))
                    Text("Tableau de bord", style = MaterialTheme.typography.headlineMedium,
                        color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    // Balance card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (state.balance >= 0) IncomeGreen.copy(0.15f)
                            else ExpenseRed.copy(0.15f)
                        )
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Solde total", color = Color.White.copy(0.7f),
                                style = MaterialTheme.typography.bodyMedium)
                            Text(fmt.format(state.balance),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (state.balance >= 0) IncomeGreen else ExpenseRed)
                            Spacer(Modifier.height(16.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                MiniStatCard("Revenus", fmt.format(state.totalIncome), IncomeGreen, Icons.Filled.ArrowUpward)
                                MiniStatCard("Dépenses", fmt.format(state.totalExpenses), ExpenseRed, Icons.Filled.ArrowDownward)
                            }
                        }
                    }
                }
            }
        }

        // Budget warnings
        if (state.budgetWarnings.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = WarningAmber.copy(0.15f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = WarningAmber)
                        Spacer(Modifier.width(8.dp))
                        Text("Budget dépassé dans ${state.budgetWarnings.size} catégorie(s)",
                            color = WarningAmber, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Recent transactions
        item {
            SectionHeader("5 dernières opérations") {
                navController.navigate(Screen.Transactions.route)
            }
        }

        if (state.recentTransactions.isEmpty()) {
            item { EmptyState("Aucune opération") }
        } else {
            items(state.recentTransactions) { t ->
                TransactionRow(t, fmt)
            }
        }

        // Top expenses
        item { SectionHeader("Plus grosses dépenses", null) }

        if (state.topExpenses.isEmpty()) {
            item { EmptyState("Aucune dépense") }
        } else {
            items(state.topExpenses) { t ->
                TransactionRow(t, fmt)
            }
        }

        // Expenses by category
        item { SectionHeader("Dépenses par catégorie", null) }

        if (state.expensesByCategory.isEmpty()) {
            item { EmptyState("Aucune dépense") }
        } else {
            items(state.expensesByCategory.entries.toList()) { (cat, amount) ->
                val total = state.totalExpenses.coerceAtLeast(1.0)
                val ratio = (amount / total).toFloat().coerceIn(0f, 1f)
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cat, color = Color.White, fontWeight = FontWeight.Medium)
                            Text(fmt.format(amount), color = ExpenseRed, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = ExpenseRed,
                            trackColor = ExpenseRed.copy(0.15f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("${(ratio * 100).toInt()}% du total",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun MiniStatCard(label: String, value: String, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(color.copy(0.2f)),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.bodyMedium,
                color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium,
            color = Color.White, fontWeight = FontWeight.Bold)
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text("Voir tout", color = Purple, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun TransactionRow(t: Transaction, fmt: NumberFormat) {
    val color = try { Color(android.graphics.Color.parseColor(t.categoryColor)) }
    catch (e: Exception) { Purple }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(color.copy(0.2f)),
                contentAlignment = Alignment.Center) {
                Text(t.categoryEmoji, fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, color = Color.White, fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium)
                Text(
                    SimpleDateFormat("dd MMM yyyy", Locale.FRANCE).format(Date(t.date)),
                    style = MaterialTheme.typography.labelSmall, color = TextSecondary
                )
            }
            Text(
                "${if (t.type == TransactionType.INCOME) "+" else "-"}${fmt.format(t.amount)}",
                color = if (t.type == TransactionType.INCOME) IncomeGreen else ExpenseRed,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun EmptyState(message: String) {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📭", fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(message, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}