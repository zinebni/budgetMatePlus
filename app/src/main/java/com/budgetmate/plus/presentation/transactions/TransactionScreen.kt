// presentation/transactions/TransactionScreen.kt
package com.budgetmate.plus.presentation.transactions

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.budgetmate.plus.domain.model.TransactionType
import com.budgetmate.plus.presentation.dashboard.EmptyState
import com.budgetmate.plus.presentation.dashboard.TransactionRow
import com.budgetmate.plus.presentation.navigation.Screen
import com.budgetmate.plus.ui.theme.*
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(
    navController: NavController,
    vm: TransactionViewModel = hiltViewModel()
) {
    val transactions by vm.transactions.collectAsState()
    val filterType by vm.filterType.collectAsState()
    val sortBy by vm.sortBy.collectAsState()
    val fmt = NumberFormat.getCurrencyInstance(Locale.FRANCE)
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                title = { Text("Opérations", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark),
                actions = {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Filled.Sort, "Trier", tint = Color.White)
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(CardDark)
                    ) {
                        listOf(
                            "DATE_DESC" to "Plus récent",
                            "DATE_ASC" to "Plus ancien",
                            "AMOUNT_DESC" to "Montant ↓",
                            "AMOUNT_ASC" to "Montant ↑"
                        ).forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label, color = if (sortBy == key) Purple else Color.White) },
                                onClick = { vm.setSortBy(key); showSortMenu = false }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.AddTransaction.route) },
                containerColor = Purple,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Ajouter") }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            // Filter chips
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to "Tout", "INCOME" to "Revenus", "EXPENSE" to "Dépenses")
                    .forEach { (key, label) ->
                        FilterChip(
                            selected = filterType == key,
                            onClick = { vm.setFilterType(key) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Purple.copy(0.2f),
                                selectedLabelColor = Purple
                            )
                        )
                    }
            }

            if (transactions.isEmpty()) {
                EmptyState("Aucune opération trouvée")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(transactions, key = { it.id }) { t ->
                        Box {
                            TransactionRow(t, fmt)
                        }
                    }
                }
            }
        }
    }
}