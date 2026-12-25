package com.example.hamsterpos.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.Expense
import com.example.hamsterpos.domain.repository.ExpenseRepository
import com.example.hamsterpos.ui.LoadState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseViewModel(private val expenseRepository: ExpenseRepository) : ViewModel() {
    val allExpenses: StateFlow<LoadState<List<Expense>>> = expenseRepository.getAllExpenses()
        .map<List<Expense>, LoadState<List<Expense>>> { LoadState.Ready(it) }
        .catch { emit(LoadState.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LoadState.Loading
        )

    fun addExpense(description: String, amountSatang: Long) {
        viewModelScope.launch {
            expenseRepository.insertExpense(Expense(description = description, amountSatang = amountSatang))
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }
}
