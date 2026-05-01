// presentation/categories/CategoryScreen.kt
package com.budgetmate.plus.presentation.categories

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.budgetmate.plus.domain.model.Category
import com.budgetmate.plus.presentation.dashboard.EmptyState
import com.budgetmate.plus.presentation.transactions.BudgetTextField
import com.budgetmate.plus.ui.theme.*

val PRESET_COLORS = listOf(
    "#4CAF50","#2196F3","#9C27B0","#F44336","#FF9800",
    "#00BCD4","#E91E63","#607D8B","#8BC34A","#FF5722"
)
val PRESET_EMOJIS = listOf(
    "🍔","🚗","🎮","💊","💼","🏠","✈️","📚","💅","🐾",
    "🎵","💡","🛒","☕","🏋️","📱","💰","🎁","🏥","🌿"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(vm: CategoryViewModel = hiltViewModel()) {
    val categories by vm.categories.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editingCat by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                title = { Text("Catégories", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editingCat = null; showDialog = true },
                containerColor = Purple,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Ajouter") }
            )
        }
    ) { padding ->
        if (categories.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState("Aucune catégorie")
            }
        } else {
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    CategoryCard(
                        cat = cat,
                        onEdit = { editingCat = it; showDialog = true },
                        onDelete = { vm.delete(it) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        CategoryDialog(
            initial = editingCat,
            onDismiss = { showDialog = false },
            onSave = { name, color, emoji ->
                if (editingCat != null) vm.update(editingCat!!.copy(name = name, colorHex = color, emoji = emoji))
                else vm.add(name, color, emoji)
            }
        )
    }
}

@Composable
fun CategoryCard(cat: Category, onEdit: (Category) -> Unit, onDelete: (Category) -> Unit) {
    val color = try { Color(android.graphics.Color.parseColor(cat.colorHex)) } catch (e: Exception) { Purple }
    Card(
        colors = CardDefaults.cardColors(containerColor = CardDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(color.copy(0.2f)),
                contentAlignment = Alignment.Center
            ) { Text(cat.emoji, fontSize = 22.sp) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(cat.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                    Spacer(Modifier.width(6.dp))
                    Text(cat.colorHex, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
            }
            IconButton(onClick = { onEdit(cat) }) {
                Icon(Icons.Filled.Edit, null, tint = Purple.copy(0.8f))
            }
            IconButton(onClick = { onDelete(cat) }) {
                Icon(Icons.Filled.Delete, null, tint = ExpenseRed.copy(0.7f))
            }
        }
    }
}

@Composable
fun CategoryDialog(initial: Category?, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var selectedColor by remember { mutableStateOf(initial?.colorHex ?: PRESET_COLORS[0]) }
    var selectedEmoji by remember { mutableStateOf(initial?.emoji ?: PRESET_EMOJIS[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text(if (initial == null) "Nouvelle catégorie" else "Modifier", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BudgetTextField(name, { name = it }, "Nom de la catégorie")
                Text("Couleur", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PRESET_COLORS.take(5).forEach { hex ->
                        val c = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Purple }
                        Box(
                            Modifier.size(32.dp).clip(CircleShape).background(c)
                                .then(if (selectedColor == hex) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                                .clickable { selectedColor = hex }
                        )
                    }
                }
                Text("Emoji", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PRESET_EMOJIS.take(8).forEach { emoji ->
                        Text(
                            emoji, fontSize = 24.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .then(if (selectedEmoji == emoji) Modifier.background(Purple.copy(0.2f)) else Modifier)
                                .clickable { selectedEmoji = emoji }
                                .padding(4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) { onSave(name, selectedColor, selectedEmoji); onDismiss() }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Purple)
            ) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler", color = TextSecondary) }
        }
    )
}