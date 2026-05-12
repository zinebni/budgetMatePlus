// data/repository/TransactionRepository.kt
package com.budgetmate.plus.data.repository

import com.budgetmate.plus.data.local.dao.CategoryDao
import com.budgetmate.plus.data.local.dao.TransactionDao
import com.budgetmate.plus.data.local.entity.CategoryEntity
import com.budgetmate.plus.data.local.entity.TransactionEntity
import com.budgetmate.plus.domain.model.Transaction
import com.budgetmate.plus.domain.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) {
    suspend fun insert(t: TransactionEntity) = transactionDao.insert(t)
    suspend fun update(t: TransactionEntity) = transactionDao.update(t)
    suspend fun delete(t: TransactionEntity) = transactionDao.delete(t)
    
    suspend fun getById(id: Int): Transaction? {
        val entity = transactionDao.getById(id) ?: return null
        val categories = categoryDao.getAllSync() // Need to add this to CategoryDao
        val catMap = categories.associateBy { it.id }
        return entity.toDomain(catMap)
    }

    fun getAll(): Flow<List<Transaction>> = 
        combine(transactionDao.getAll(), categoryDao.getAll()) { list, cats ->
            val catMap = cats.associateBy { it.id }
            list.map { it.toDomain(catMap) }
        }.flowOn(Dispatchers.IO)

    fun search(query: String): Flow<List<Transaction>> =
        combine(transactionDao.searchTransactions(query), categoryDao.getAll()) { list, cats ->
            val catMap = cats.associateBy { it.id }
            list.map { it.toDomain(catMap) }
        }.flowOn(Dispatchers.IO)

    fun getCount(): Flow<Int> = transactionDao.getCount().flowOn(Dispatchers.IO)

    fun getRecent(limit: Int): Flow<List<Transaction>> =
        combine(transactionDao.getRecent(limit), categoryDao.getAll()) { list, cats ->
            val catMap = cats.associateBy { it.id }
            list.map { it.toDomain(catMap) }
        }.flowOn(Dispatchers.IO)

    fun getTopExpenses(limit: Int): Flow<List<Transaction>> =
        combine(transactionDao.getTopExpenses(limit), categoryDao.getAll()) { list, cats ->
            val catMap = cats.associateBy { it.id }
            list.map { it.toDomain(catMap) }
        }.flowOn(Dispatchers.IO)

    fun getByMonth(monthYear: String): Flow<List<Transaction>> =
        combine(transactionDao.getByMonth(monthYear), categoryDao.getAll()) { list, cats ->
            val catMap = cats.associateBy { it.id }
            list.map { it.toDomain(catMap) }
        }.flowOn(Dispatchers.IO)

    fun getTotalIncome(): Flow<Double> = transactionDao.getTotalByType("INCOME").flowOn(Dispatchers.IO)
    fun getTotalExpenses(): Flow<Double> = transactionDao.getTotalByType("EXPENSE").flowOn(Dispatchers.IO)

    private fun TransactionEntity.toDomain(catMap: Map<Int, CategoryEntity>): Transaction {
        val cat = catMap[categoryId]
        return Transaction(
            id = id, title = title, amount = amount,
            type = if (type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE,
            categoryId = categoryId,
            categoryName = cat?.name ?: "Autre",
            categoryEmoji = cat?.emoji ?: "📦",
            categoryColor = cat?.colorHex ?: "#888888",
            date = date, note = note
        )
    }
}