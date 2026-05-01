// data/local/dao/SavingsGoalDao.kt
package com.budgetmate.plus.data.local.dao

import androidx.room.*
import com.budgetmate.plus.data.local.entity.SavingsGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsGoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(g: SavingsGoalEntity)

    @Update
    suspend fun update(g: SavingsGoalEntity)

    @Delete
    suspend fun delete(g: SavingsGoalEntity)

    @Query("SELECT * FROM savings_goals ORDER BY deadline ASC")
    fun getAll(): Flow<List<SavingsGoalEntity>>
}