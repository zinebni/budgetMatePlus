// data/local/entity/BudgetEntity.kt
package com.budgetmate.plus.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: Int,
    val monthYear: String, // "MM-YYYY"
    val limitAmount: Double
)