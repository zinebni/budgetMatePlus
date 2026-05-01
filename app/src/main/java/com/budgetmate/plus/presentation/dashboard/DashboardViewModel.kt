// presentation/dashboard/DashboardViewModel.kt
package com.budgetmate.plus.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetmate.plus.data.repository.*
import com.budgetmate.plus.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val balance: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val topExpenses: List<Transaction> = emptyList(),
    val expensesByCategory: Map<String, Double> = emptyMap(),
    val budgetWarnings: List<String> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    transactionRepo: TransactionRepository,
    budgetRepo: BudgetRepository,
    categoryRepo: CategoryRepository
) : ViewModel() {

    private val currentMonth = SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Date())

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepo.getTotalIncome(),
        transactionRepo.getTotalExpenses(),
        transactionRepo.getRecent(5),
        transactionRepo.getTopExpenses(3),
        transactionRepo.getAll()
    ) { income, expenses, recent, top, all ->
        val byCategory = all.filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryName }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        DashboardUiState(
            totalIncome = income,
            totalExpenses = expenses,
            balance = income - expenses,
            recentTransactions = recent,
            topExpenses = top,
            expensesByCategory = byCategory
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())
}