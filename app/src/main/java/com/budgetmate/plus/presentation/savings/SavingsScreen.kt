// presentation/savings/SavingsScreen.kt
package com.budgetmate.plus.presentation.savings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.budgetmate.plus.domain.model.SavingsGoal
import com.budgetmate.plus.presentation.dashboard.EmptyState
import com.budgetmate.plus.presentation.transactions.BudgetTextField
import com.budgetmate.plus.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(vm: SavingsViewModel = hiltViewModel()) {
    val goals by vm.goals.collectAsState()
    val fmt = NumberFormat.getCurrencyInstance(Locale.FRANCE)
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGoal by remember { mutableStateOf<SavingsGoal?>(null) }

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                title = { Text("Objectifs d'épargne", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = SavingsBlue,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Nouvel objectif") }
            )
        }
    ) { padding ->
        if (goals.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState("Aucun objectif d'épargne")
            }
        } else {
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(goals) { goal ->
                    GoalCard(
                        goal = goal,
                        fmt = fmt,
                        onAddAmount = { selectedGoal = goal },
                        onComplete = { vm.complete(goal) },
                        onDelete = { vm.delete(goal) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddGoalDialog(onDismiss = { showAddDialog = false }) { title, target, deadline ->
            vm.addGoal(title, target, deadline)
        }
    }

    selectedGoal?.let { goal ->
        AddAmountDialog(
            goal = goal,
            onDismiss = { selectedGoal = null },
            onAdd = { amount -> vm.addAmount(goal, amount) }
        )
    }
}

@Composable
fun GoalCard(
    goal: SavingsGoal,
    fmt: NumberFormat,
    onAddAmount: () -> Unit,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val progressColor = when {
        goal.isCompleted -> IncomeGreen
        goal.progress > 0.75f -> SavingsBlue
        goal.progress > 0.5f -> Purple
        else -> WarningAmber
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎯", fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(goal.title, color = Color.White, fontWeight = FontWeight.Bold)
                        if (goal.isCompleted) {
                            Text("✅ Objectif atteint!", color = IncomeGreen,
                                style = MaterialTheme.typography.labelMedium)
                        } else {
                            Text(
                                "Échéance: ${SimpleDateFormat("dd MMM yyyy", Locale.FRANCE).format(Date(goal.deadline))}",
                                color = TextSecondary, style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, null, tint = ExpenseRed.copy(0.7f))
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(fmt.format(goal.savedAmount),
                    color = progressColor, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium)
                Text("/ ${fmt.format(goal.targetAmount)}",
                    color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { goal.progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = progressColor,
                trackColor = progressColor.copy(0.15f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${(goal.progress * 100).toInt()}% — Reste ${fmt.format(goal.remaining)}",
                style = MaterialTheme.typography.labelSmall, color = TextSecondary
            )

            if (!goal.isCompleted) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onAddAmount,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SavingsBlue),
                        border = BorderStroke(1.dp, SavingsBlue.copy(0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Ajouter") }

                    OutlinedButton(
                        onClick = onComplete,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = IncomeGreen),
                        border = BorderStroke(1.dp, IncomeGreen.copy(0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Terminer") }
                }
            }
        }
    }
}

@Composable
fun AddGoalDialog(onDismiss: () -> Unit, onAdd: (String, Double, Long) -> Unit) {
    var title by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    val deadline = remember { System.currentTimeMillis() + 90L * 86400000L }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Nouvel objectif", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BudgetTextField(title, { title = it }, "Titre de l'objectif")
                BudgetTextField(target, { target = it }, "Montant cible (€)", "€ ")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = target.replace(",", ".").toDoubleOrNull() ?: return@Button
                    if (title.isNotBlank() && amt > 0) { onAdd(title, amt, deadline); onDismiss() }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SavingsBlue)
            ) { Text("Créer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler", color = TextSecondary) }
        }
    )
}

@Composable
fun AddAmountDialog(goal: SavingsGoal, onDismiss: () -> Unit, onAdd: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Ajouter à \"${goal.title}\"", color = Color.White) },
        text = { BudgetTextField(amount, { amount = it }, "Montant (€)", "€ ") },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.replace(",", ".").toDoubleOrNull() ?: return@Button
                    if (amt > 0) { onAdd(amt); onDismiss() }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SavingsBlue)
            ) { Text("Ajouter") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler", color = TextSecondary) }
        }
    )
}