// data/local/dao/TransactionDao.kt
package com.budgetmate.plus.data.local.dao

import androidx.room.*
import com.budgetmate.plus.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(t: TransactionEntity)

    @Update
    suspend fun update(t: TransactionEntity)

    @Delete
    suspend fun delete(t: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Int): TransactionEntity?

    @Query("DELETE FROM transactions WHERE categoryId = :categoryId")
    suspend fun deleteAllByCategory(categoryId: Int)

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAll(): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions 
        WHERE title LIKE '%' || :query || '%' 
        OR note LIKE '%' || :query || '%'
        ORDER BY date DESC
    """)
    fun searchTransactions(query: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE strftime('%m-%Y', date/1000, 'unixepoch') = :monthYear ORDER BY date DESC")
    fun getByMonth(monthYear: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE type = 'EXPENSE' ORDER BY amount DESC LIMIT :limit")
    fun getTopExpenses(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT COALESCE(SUM(amount),0.0) FROM transactions WHERE type = :type")
    fun getTotalByType(type: String): Flow<Double>

    @Query("SELECT COUNT(*) FROM transactions")
    fun getCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount),0.0) FROM transactions WHERE categoryId = :catId AND type='EXPENSE' AND strftime('%m-%Y', date/1000, 'unixepoch') = :monthYear")
    fun getTotalExpensesByCategoryAndMonth(catId: Int, monthYear: String): Flow<Double>

    @Query("SELECT * FROM transactions WHERE type='EXPENSE' AND categoryId = :catId ORDER BY date DESC")
    fun getExpensesByCategory(catId: Int): Flow<List<TransactionEntity>>
}