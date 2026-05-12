// presentation/transactions/TransactionDetailScreen.kt
package com.budgetmate.plus.presentation.transactions

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.budgetmate.plus.domain.model.Transaction
import com.budgetmate.plus.domain.model.TransactionType
import com.budgetmate.plus.presentation.navigation.Screen
import com.budgetmate.plus.ui.theme.BackgroundDark
import com.budgetmate.plus.ui.theme.SurfaceDark
import com.budgetmate.plus.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    navController: NavController,
    transactionId: Int,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var transaction by remember { mutableStateOf<Transaction?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(transactionId) {
        transaction = viewModel.getTransactionById(transactionId)
    }

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                title = { Text("Détails de l'opération", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        navController.navigate(Screen.AddTransaction.createRoute(transactionId))
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = Color.White)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        }
    ) { padding ->
        transaction?.let { tx ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DetailItem(label = "Titre", value = tx.title)
                DetailItem(
                    label = "Montant", 
                    value = "${if (tx.type == TransactionType.INCOME) "+" else "-"} ${tx.amount} €",
                    color = if (tx.type == TransactionType.INCOME) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
                DetailItem(label = "Type", value = if (tx.type == TransactionType.INCOME) "Revenu" else "Dépense")
                DetailItem(label = "Catégorie", value = "${tx.categoryEmoji} ${tx.categoryName}")
                DetailItem(
                    label = "Date", 
                    value = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(tx.date))
                )
                if (tx.note.isNotEmpty()) {
                    DetailItem(label = "Note", value = tx.note)
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmer la suppression") },
            text = { Text("Voulez-vous vraiment supprimer cette transaction ?") },
            confirmButton = {
                TextButton(onClick = {
                    transaction?.let { 
                        viewModel.delete(it)
                        Toast.makeText(context, "Transaction supprimée", Toast.LENGTH_SHORT).show()
                    }
                    showDeleteDialog = false
                    navController.popBackStack()
                }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun DetailItem(label: String, value: String, color: Color = Color.White) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = color)
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = TextSecondary.copy(alpha = 0.2f))
    }
}