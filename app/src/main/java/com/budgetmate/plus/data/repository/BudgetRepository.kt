// data/repository/BudgetRepository.kt
package com.budgetmate.plus.data.repository

import com.budgetmate.plus.data.local.dao.BudgetDao
import com.budgetmate.plus.data.local.dao.TransactionDao
import com.budgetmate.plus.data.local.entity.BudgetEntity
import com.budgetmate.plus.domain.model.Budget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun getAllByMonth(monthYear: String): Flow<List<Budget>> =
        budgetDao.getAllByMonth(monthYear).flatMapLatest { budgets ->
            if (budgets.isEmpty()) flowOf(emptyList())
            else {
                val flows = budgets.map { b ->
                    transactionDao.getTotalExpensesByCategoryAndMonth(b.categoryId, monthYear).map { spent ->
                        Budget(
                            id = b.id,
                            categoryId = b.categoryId,
                            monthYear = b.monthYear,
                            limitAmount = b.limitAmount,
                            spentAmount = spent
                        )
                    }
                }
                combine(flows) { it.toList() }
            }
        }

    fun getBudgetWithSpending(catId: Int, monthYear: String): Flow<Budget?> =
        combine(
            budgetDao.getBudgetByCategory(catId, monthYear),
            transactionDao.getTotalExpensesByCategoryAndMonth(catId, monthYear)
        ) { budget, spent ->
            budget?.let { 
                Budget(
                    id = it.id, 
                    categoryId = it.categoryId, 
                    monthYear = it.monthYear, 
                    limitAmount = it.limitAmount, 
                    spentAmount = spent
                ) 
            }
        }

    suspend fun insertOrUpdate(b: BudgetEntity) = budgetDao.insert(b)

    suspend fun delete(id: Int) {
        val budget = budgetDao.getById(id)
        budget?.let { budgetDao.delete(it) }
    }
}
