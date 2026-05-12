// presentation/budget/BudgetScreen.kt
package com.budgetmate.plus.presentation.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.budgetmate.plus.domain.model.Budget
import com.budgetmate.plus.domain.model.Category
import com.budgetmate.plus.ui.theme.*
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    navController: NavController,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val fmt = NumberFormat.getCurrencyInstance(Locale.FRANCE)
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var budgetAmount by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                title = { Text("Budgets mensuels", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    selectedCategory = null
                    budgetAmount = ""
                    showAddDialog = true 
                },
                containerColor = Purple,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Définir un budget")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Text(
                text = "Mois : ${state.currentMonth}",
                modifier = Modifier.padding(16.dp),
                color = TextSecondary,
                style = MaterialTheme.typography.titleMedium
            )

            if (state.budgets.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aucun budget défini pour ce mois.", color = TextSecondary)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.budgets) { budget ->
                        val category = state.categories.find { it.id == budget.categoryId }
                        BudgetProgressItem(
                            budget = budget, 
                            category = category, 
                            fmt = fmt,
                            onEdit = {
                                selectedCategory = category
                                budgetAmount = budget.limitAmount.toString()
                                showAddDialog = true
                            },
                            onDelete = {
                                viewModel.deleteBudget(budget.id)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CardDark,
            title = { Text("Définir un budget", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    var expanded by remember { mutableStateOf(false) }
                    
                    Box(Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            onClick = { expanded = true },
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedCategory?.let { "${it.emoji} ${it.name}" } ?: "Choisir une catégorie",
                                    color = if (selectedCategory == null) TextSecondary else Color.White
                                )
                                Icon(Icons.Default.Edit, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                        
                        DropdownMenu(
                            expanded = expanded, 
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(SurfaceDark).fillMaxWidth(0.8f)
                        ) {
                            state.categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text("${cat.emoji} ${cat.name}", color = Color.White) },
                                    onClick = {
                                        selectedCategory = cat
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = budgetAmount,
                        onValueChange = { budgetAmount = it },
                        label = { Text("Limite (€)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Purple,
                            unfocusedBorderColor = TextSecondary,
                            focusedLabelColor = Purple,
                            unfocusedLabelColor = TextSecondary
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = budgetAmount.toDoubleOrNull() ?: 0.0
                    selectedCategory?.let {
                        viewModel.setBudget(it.id, amt)
                        showAddDialog = false
                    }
                }) {
                    Text("Enregistrer", color = Purple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annuler", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun BudgetProgressItem(
    budget: Budget,
    category: Category?,
    fmt: NumberFormat,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(category?.emoji ?: "📦", modifier = Modifier.padding(end = 8.dp))
                    Text(category?.name ?: "Inconnu", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Purple, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Gray.copy(0.7f), modifier = Modifier.size(20.dp))
                    }
                }
            }
            
            Spacer(Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = { budget.progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = if (budget.isExceeded) ExpenseRed else IncomeGreen,
                trackColor = Color.White.copy(0.1f)
            )
            
            Spacer(Modifier.height(8.dp))
            
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "Dépensé : ${fmt.format(budget.spentAmount)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (budget.isExceeded) ExpenseRed else TextSecondary
                )
                Text(
                    "Limite : ${fmt.format(budget.limitAmount)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
            
            if (budget.isExceeded) {
                Text(
                    "Budget dépassé de ${fmt.format(budget.spentAmount - budget.limitAmount)} !",
                    color = ExpenseRed,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                Text(
                    "Reste : ${fmt.format(budget.limitAmount - budget.spentAmount)}",
                    color = IncomeGreen,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
