// presentation/budget/BudgetViewModel.kt
package com.budgetmate.plus.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetmate.plus.data.local.entity.BudgetEntity
import com.budgetmate.plus.data.repository.BudgetRepository
import com.budgetmate.plus.data.repository.CategoryRepository
import com.budgetmate.plus.domain.model.Budget
import com.budgetmate.plus.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class BudgetUiState(
    val budgets: List<Budget> = emptyList(),
    val categories: List<Category> = emptyList(),
    val currentMonth: String = SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Date())
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepo: BudgetRepository,
    private val categoryRepo: CategoryRepository
) : ViewModel() {

    private val _currentMonth = MutableStateFlow(SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Date()))
    val currentMonth: StateFlow<String> = _currentMonth

    val uiState: StateFlow<BudgetUiState> = combine(
        _currentMonth.flatMapLatest { month -> budgetRepo.getAllByMonth(month) },
        categoryRepo.getAll().map { list -> list.map { Category(it.id, it.name, it.colorHex, it.emoji) } },
        _currentMonth
    ) { budgets, categories, month ->
        BudgetUiState(budgets, categories, month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BudgetUiState())

    fun setBudget(categoryId: Int, amount: Double) = viewModelScope.launch {
        budgetRepo.insertOrUpdate(
            BudgetEntity(
                categoryId = categoryId,
                monthYear = _currentMonth.value,
                limitAmount = amount
            )
        )
    }

    fun deleteBudget(id: Int) = viewModelScope.launch {
        budgetRepo.delete(id)
    }
}
