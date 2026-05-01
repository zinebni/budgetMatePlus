// data/repository/BudgetRepository.kt
package com.budgetmate.plus.data.repository

import com.budgetmate.plus.data.local.dao.BudgetDao
import com.budgetmate.plus.data.local.dao.TransactionDao
import com.budgetmate.plus.data.local.entity.BudgetEntity
import com.budgetmate.plus.domain.model.Budget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao
) {
    fun getAllByMonth(monthYear: String): Flow<List<Budget>> =
        budgetDao.getAllByMonth(monthYear).map { list ->
            list.map { Budget(it.id, it.categoryId, it.monthYear, it.limitAmount) }
        }

    fun getBudgetWithSpending(catId: Int, monthYear: String): Flow<Budget?> =
        combine(
            budgetDao.getBudgetByCategory(catId, monthYear),
            transactionDao.getTotalExpensesByCategory(catId)
        ) { budget, spent ->
            budget?.let { Budget(it.id, it.categoryId, it.monthYear, it.limitAmount, spent) }
        }

    suspend fun insertOrUpdate(b: BudgetEntity) = budgetDao.insert(b)
}