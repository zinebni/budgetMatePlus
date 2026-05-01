// presentation/about/AboutScreen.kt
package com.budgetmate.plus.presentation.about

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.budgetmate.plus.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen() {
    Scaffold(
        containerColor = BackgroundDark,
        topBar = {
            TopAppBar(
                title = { Text("À propos", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // App icon
            Box(
                Modifier.size(100.dp).clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(Purple, SavingsBlue))),
                contentAlignment = Alignment.Center
            ) { Text("💰", fontSize = 48.sp) }

            Text("BudgetMate Plus", style = MaterialTheme.typography.headlineMedium,
                color = Color.White, fontWeight = FontWeight.Bold)
            Text("Version 1.0.0", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)

            Text(
                "Gérez vos finances personnelles intelligemment. Suivez vos revenus, dépenses, budget et objectifs d'épargne en toute simplicité.",
                color = TextSecondary, style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            // Features
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Fonctionnalités", color = Color.White, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    FeatureRow(Icons.Filled.AccountBalance, "Gestion des revenus & dépenses", IncomeGreen)
                    FeatureRow(Icons.Filled.PieChart, "Budget mensuel par catégorie", Purple)
                    FeatureRow(Icons.Filled.Savings, "Objectifs d'épargne avec progression", SavingsBlue)
                    FeatureRow(Icons.Filled.Search, "Recherche & filtres avancés", WarningAmber)
                    FeatureRow(Icons.Filled.Dashboard, "Tableau de bord complet", ExpenseRed)
                }
            }

            // Tech stack
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Stack technique", color = Color.White, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    listOf(
                        "Kotlin" to "Langage principal",
                        "Jetpack Compose" to "Interface utilisateur",
                        "Room" to "Base de données locale",
                        "MVVM" to "Architecture",
                        "Hilt" to "Injection de dépendances"
                    ).forEach { (tech, desc) ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(tech, color = Purple, fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium)
                            Text(desc, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Text("Fait avec ❤️ pour la gestion financière",
                color = TextSecondary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun FeatureRow(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(color.copy(0.15f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = color, modifier = Modifier.size(18.dp)) }
        Spacer(Modifier.width(12.dp))
        Text(text, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
    }
}