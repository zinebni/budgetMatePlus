// data/repository/CategoryRepository.kt
package com.budgetmate.plus.data.repository

import com.budgetmate.plus.data.local.dao.CategoryDao
import com.budgetmate.plus.data.local.entity.CategoryEntity
import com.budgetmate.plus.domain.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(private val dao: CategoryDao) {
    fun getAll(): Flow<List<Category>> = dao.getAll().map { list ->
        list.map { Category(it.id, it.name, it.colorHex, it.emoji) }
    }
    suspend fun insert(c: CategoryEntity) = dao.insert(c)
    suspend fun update(c: CategoryEntity) = dao.update(c)
    suspend fun delete(c: CategoryEntity) = dao.delete(c)
}