// domain/model/Models.kt
package com.budgetmate.plus.domain.model

data class Transaction(
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val categoryId: Int,
    val categoryName: String = "",
    val categoryEmoji: String = "",
    val categoryColor: String = "#888888",
    val date: Long,
    val note: String = ""
)

enum class TransactionType { INCOME, EXPENSE }

data class Category(
    val id: Int = 0,
    val name: String,
    val colorHex: String,
    val emoji: String
)

data class Budget(
    val id: Int = 0,
    val categoryId: Int,
    val monthYear: String,
    val limitAmount: Double,
    val spentAmount: Double = 0.0
) {
    val isExceeded: Boolean get() = spentAmount > limitAmount
    val progress: Float get() = if (limitAmount > 0) (spentAmount / limitAmount).coerceIn(0.0, 1.0).toFloat() else 0f
}

data class SavingsGoal(
    val id: Int = 0,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val deadline: Long,
    val isCompleted: Boolean = false
) {
    val progress: Float get() = if (targetAmount > 0) (savedAmount / targetAmount).coerceIn(0.0, 1.0).toFloat() else 0f
    val remaining: Double get() = (targetAmount - savedAmount).coerceAtLeast(0.0)
}