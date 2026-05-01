// presentation/transactions/AddTransactionScreen.kt
package com.budgetmate.plus.presentation.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.budgetmate.plus.presentation.categories.CategoryViewModel
import com.budgetmate.plus.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    navController: NavController,
    vm: TransactionViewModel = hiltViewModel(),
    catVm: CategoryViewModel = hiltViewModel()
) {
    val categories by catVm.categories.collectAsState()
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("EXPENSE") }
    var selectedCatId by remember { mutableIntStateOf(categories.firstOrNull()?.id ?: 1) }
    var note by remember { mutableStateOf("") }
    var catMenuExpanded by remember { mutableStateOf(false) }
    val selectedCat = categories.find { it.id == selectedCatId }

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                title = { Text("Nouvelle opération", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize()
                .background(BackgroundDark)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Type toggle
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("EXPENSE" to "💸 Dépense", "INCOME" to "💰 Revenu").forEach { (key, label) ->
                    Button(
                        onClick = { type = key },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == key) {
                                if (key == "EXPENSE") ExpenseRed else IncomeGreen
                            } else CardDark
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(label, color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }

            BudgetTextField(value = title, onValueChange = { title = it }, label = "Titre")

            BudgetTextField(
                value = amount, onValueChange = { amount = it },
                label = "Montant (€)", prefix = "€ "
            )

            // Category picker
            ExposedDropdownMenuBox(
                expanded = catMenuExpanded,
                onExpandedChange = { catMenuExpanded = !catMenuExpanded }
            ) {
                OutlinedTextField(
                    value = "${selectedCat?.emoji ?: ""} ${selectedCat?.name ?: "Choisir"}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Catégorie") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catMenuExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple,
                        focusedLabelColor = Purple,
                        unfocusedBorderColor = TextSecondary.copy(0.5f),
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                ExposedDropdownMenu(
                    expanded = catMenuExpanded,
                    onDismissRequest = { catMenuExpanded = false },
                    modifier = Modifier.background(CardDark)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text("${cat.emoji} ${cat.name}", color = Color.White) },
                            onClick = { selectedCatId = cat.id; catMenuExpanded = false }
                        )
                    }
                }
            }

            BudgetTextField(value = note, onValueChange = { note = it }, label = "Note (optionnel)")

            Button(
                onClick = {
                    val amt = amount.replace(",", ".").toDoubleOrNull() ?: return@Button
                    if (title.isNotBlank() && amt > 0) {
                        vm.addTransaction(title, amt, type, selectedCatId, note)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Enregistrer", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun BudgetTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    prefix: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        prefix = if (prefix.isNotEmpty()) ({ Text(prefix, color = TextSecondary) }) else null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple,
            focusedLabelColor = Purple,
            unfocusedBorderColor = TextSecondary.copy(0.5f),
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Purple
        )
    )
}