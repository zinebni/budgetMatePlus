// data/local/dao/TransactionDao.kt
package com.budgetmate.plus.data.local.dao

import androidx.room.*
import com.budgetmate.plus.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(t: TransactionEntity)

    @Delete
    suspend fun delete(t: TransactionEntity)

    @Query("DELETE FROM transactions WHERE categoryId = :categoryId")
    suspend fun deleteAllByCategory(categoryId: Int)

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE strftime('%m-%Y', date/1000, 'unixepoch') = :monthYear ORDER BY date DESC")
    fun getByMonth(monthYear: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE type = 'EXPENSE' ORDER BY amount DESC LIMIT :limit")
    fun getTopExpenses(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT COALESCE(SUM(amount),0.0) FROM transactions WHERE type = :type")
    fun getTotalByType(type: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount),0.0) FROM transactions WHERE categoryId = :catId AND type='EXPENSE'")
    fun getTotalExpensesByCategory(catId: Int): Flow<Double>

    @Query("SELECT * FROM transactions WHERE type='EXPENSE' AND categoryId = :catId ORDER BY date DESC")
    fun getExpensesByCategory(catId: Int): Flow<List<TransactionEntity>>
}