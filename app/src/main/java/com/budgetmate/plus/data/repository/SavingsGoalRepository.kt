// data/repository/SavingsGoalRepository.kt
package com.budgetmate.plus.data.repository

import com.budgetmate.plus.data.local.dao.SavingsGoalDao
import com.budgetmate.plus.data.local.entity.SavingsGoalEntity
import com.budgetmate.plus.domain.model.SavingsGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavingsGoalRepository @Inject constructor(private val dao: SavingsGoalDao) {
    fun getAll(): Flow<List<SavingsGoal>> = dao.getAll().map { list ->
        list.map { SavingsGoal(it.id, it.title, it.targetAmount, it.savedAmount, it.deadline, it.isCompleted) }
    }
    suspend fun insert(g: SavingsGoalEntity) = dao.insert(g)
    suspend fun update(g: SavingsGoalEntity) = dao.update(g)
    suspend fun delete(g: SavingsGoalEntity) = dao.delete(g)
}