// presentation/transactions/TransactionViewModel.kt
package com.budgetmate.plus.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetmate.plus.data.local.entity.TransactionEntity
import com.budgetmate.plus.data.repository.TransactionRepository
import com.budgetmate.plus.domain.model.Transaction
import com.budgetmate.plus.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repo: TransactionRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filterMonth = MutableStateFlow("")
    private val _filterType = MutableStateFlow("ALL")
    private val _sortBy = MutableStateFlow("DATE_DESC")

    val filterMonth: StateFlow<String> = _filterMonth
    val filterType: StateFlow<String> = _filterType
    val sortBy: StateFlow<String> = _sortBy

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactions: StateFlow<List<Transaction>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isEmpty()) repo.getAll() else repo.search(query)
        }
        .combine(_filterMonth) { list, month ->
            if (month.isEmpty()) list else list.filter {
                SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Date(it.date)) == month
            }
        }
        .combine(_filterType) { list, type ->
            if (type == "ALL") list else list.filter {
                it.type == if (type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE
            }
        }
        .combine(_sortBy) { list, sort ->
            when (sort) {
                "DATE_ASC" -> list.sortedBy { it.date }
                "AMOUNT_DESC" -> list.sortedByDescending { it.amount }
                "AMOUNT_ASC" -> list.sortedBy { it.amount }
                else -> list.sortedByDescending { it.date }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setFilterMonth(m: String) { _filterMonth.value = m }
    fun setFilterType(t: String) { _filterType.value = t }
    fun setSortBy(s: String) { _sortBy.value = s }

    fun addOrUpdateTransaction(
        id: Int = 0, title: String, amount: Double, type: String,
        categoryId: Int, date: Long = System.currentTimeMillis(), note: String
    ) = viewModelScope.launch {
        val entity = TransactionEntity(
            id = id, title = title, amount = amount, type = type,
            categoryId = categoryId, date = date, note = note
        )
        if (id == 0) repo.insert(entity) else repo.update(entity)
    }

    suspend fun getTransactionById(id: Int): Transaction? {
        return repo.getById(id)
    }

    fun delete(t: Transaction) = viewModelScope.launch {
        repo.delete(TransactionEntity(t.id, t.title, t.amount, t.type.name, t.categoryId, t.date, t.note))
    }
}