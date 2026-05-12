// data/local/dao/BudgetDao.kt
package com.budgetmate.plus.data.local.dao

import androidx.room.*
import com.budgetmate.plus.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(b: BudgetEntity)

    @Delete
    suspend fun delete(b: BudgetEntity)

    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun getById(id: Int): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE categoryId = :catId AND monthYear = :monthYear LIMIT 1")
    fun getBudgetByCategory(catId: Int, monthYear: String): Flow<BudgetEntity?>

    @Query("SELECT * FROM budgets WHERE monthYear = :monthYear")
    fun getAllByMonth(monthYear: String): Flow<List<BudgetEntity>>
}