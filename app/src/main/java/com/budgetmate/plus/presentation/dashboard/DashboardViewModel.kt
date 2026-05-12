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
    val transactionCount: Int = 0,
    val savingsGoalCount: Int = 0,
    val totalSaved: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val topExpenses: List<Transaction> = emptyList(),
    val expensesByCategory: Map<String, Double> = emptyMap(),
    val budgetWarnings: List<String> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepo: TransactionRepository,
    private val budgetRepo: BudgetRepository,
    private val categoryRepo: CategoryRepository,
    private val savingsRepo: SavingsGoalRepository
) : ViewModel() {

    private val currentMonth = SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Date())

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepo.getTotalIncome(),
        transactionRepo.getTotalExpenses(),
        transactionRepo.getRecent(5),
        transactionRepo.getTopExpenses(3),
        transactionRepo.getAll(),
        transactionRepo.getCount(),
        savingsRepo.getAll()
    ) { args ->
        val income = args[0] as Double
        val expenses = args[1] as Double
        val recent = args[2] as List<Transaction>
        val top = args[3] as List<Transaction>
        val all = args[4] as List<Transaction>
        val count = args[5] as Int
        val savings = args[6] as List<SavingsGoal>

        val byCategory = all.filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryName }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
        
        val totalSaved = savings.sumOf { it.savedAmount }

        DashboardUiState(
            totalIncome = income,
            totalExpenses = expenses,
            balance = income - expenses,
            transactionCount = count,
            savingsGoalCount = savings.size,
            totalSaved = totalSaved,
            recentTransactions = recent,
            topExpenses = top,
            expensesByCategory = byCategory
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())
}