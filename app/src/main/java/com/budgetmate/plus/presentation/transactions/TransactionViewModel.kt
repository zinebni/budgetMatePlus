// presentation/transactions/TransactionViewModel.kt
package com.budgetmate.plus.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetmate.plus.data.local.entity.TransactionEntity
import com.budgetmate.plus.data.repository.TransactionRepository
import com.budgetmate.plus.domain.model.Transaction
import com.budgetmate.plus.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repo: TransactionRepository
) : ViewModel() {

    private val _filterMonth = MutableStateFlow("")
    private val _filterType = MutableStateFlow("ALL")
    private val _sortBy = MutableStateFlow("DATE_DESC")

    val filterMonth: StateFlow<String> = _filterMonth
    val filterType: StateFlow<String> = _filterType
    val sortBy: StateFlow<String> = _sortBy

    val transactions: StateFlow<List<Transaction>> = combine(
        repo.getAll(), _filterMonth, _filterType, _sortBy
    ) { all, month, type, sort ->
        var list = all
        if (month.isNotEmpty()) list = list.filter {
            SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Date(it.date)) == month
        }
        if (type != "ALL") list = list.filter {
            it.type == if (type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE
        }
        when (sort) {
            "DATE_ASC" -> list.sortedBy { it.date }
            "AMOUNT_DESC" -> list.sortedByDescending { it.amount }
            "AMOUNT_ASC" -> list.sortedBy { it.amount }
            else -> list.sortedByDescending { it.date }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilterMonth(m: String) { _filterMonth.value = m }
    fun setFilterType(t: String) { _filterType.value = t }
    fun setSortBy(s: String) { _sortBy.value = s }

    fun addTransaction(
        title: String, amount: Double, type: String,
        categoryId: Int, note: String
    ) = viewModelScope.launch {
        repo.insert(TransactionEntity(
            title = title, amount = amount, type = type,
            categoryId = categoryId, date = System.currentTimeMillis(), note = note
        ))
    }

    fun delete(t: Transaction) = viewModelScope.launch {
        repo.delete(TransactionEntity(t.id, t.title, t.amount, t.type.name, t.categoryId, t.date, t.note))
    }

    fun deleteAllByCategory(catId: Int) = viewModelScope.launch {
        repo.deleteAllByCategory(catId)
    }
}