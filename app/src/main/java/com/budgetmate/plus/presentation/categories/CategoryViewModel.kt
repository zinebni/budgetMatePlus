// presentation/categories/CategoryViewModel.kt
package com.budgetmate.plus.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetmate.plus.data.local.entity.CategoryEntity
import com.budgetmate.plus.data.repository.CategoryRepository
import com.budgetmate.plus.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repo: CategoryRepository
) : ViewModel() {

    val categories: StateFlow<List<Category>> =
        repo.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(name: String, color: String, emoji: String) = viewModelScope.launch {
        repo.insert(CategoryEntity(name = name, colorHex = color, emoji = emoji))
    }

    fun update(cat: Category) = viewModelScope.launch {
        repo.update(CategoryEntity(cat.id, cat.name, cat.colorHex, cat.emoji))
    }

    fun delete(cat: Category) = viewModelScope.launch {
        repo.delete(CategoryEntity(cat.id, cat.name, cat.colorHex, cat.emoji))
    }
}