// ui/theme/Theme.kt
package com.budgetmate.plus.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple,
    secondary = SavingsBlue,
    tertiary = IncomeGreen,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = CardDark,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = ExpenseRed
)

@Composable
fun BudgetMatePlusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography(),
        content = content
    )
}