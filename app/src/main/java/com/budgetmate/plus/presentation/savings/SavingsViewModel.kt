// presentation/savings/SavingsViewModel.kt
package com.budgetmate.plus.presentation.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.budgetmate.plus.data.local.entity.SavingsGoalEntity
import com.budgetmate.plus.data.repository.SavingsGoalRepository
import com.budgetmate.plus.domain.model.SavingsGoal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val repo: SavingsGoalRepository
) : ViewModel() {

    val goals: StateFlow<List<SavingsGoal>> =
        repo.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addGoal(title: String, target: Double, deadline: Long) = viewModelScope.launch {
        repo.insert(SavingsGoalEntity(title = title, targetAmount = target, deadline = deadline))
    }

    fun addAmount(goal: SavingsGoal, amount: Double) = viewModelScope.launch {
        val newSaved = (goal.savedAmount + amount).coerceAtMost(goal.targetAmount)
        repo.update(SavingsGoalEntity(
            id = goal.id, title = goal.title, targetAmount = goal.targetAmount,
            savedAmount = newSaved, deadline = goal.deadline,
            isCompleted = newSaved >= goal.targetAmount
        ))
    }

    fun complete(goal: SavingsGoal) = viewModelScope.launch {
        repo.update(SavingsGoalEntity(
            id = goal.id, title = goal.title, targetAmount = goal.targetAmount,
            savedAmount = goal.targetAmount, deadline = goal.deadline, isCompleted = true
        ))
    }

    fun delete(goal: SavingsGoal) = viewModelScope.launch {
        repo.delete(SavingsGoalEntity(
            id = goal.id, title = goal.title, targetAmount = goal.targetAmount,
            savedAmount = goal.savedAmount, deadline = goal.deadline, isCompleted = goal.isCompleted
        ))
    }
}