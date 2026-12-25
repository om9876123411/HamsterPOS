package com.example.hamsterpos.ui.screen.settings


import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.Expense
import com.example.hamsterpos.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExpenseDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val expenseId: Int = checkNotNull(savedStateHandle["expenseId"])

    val uiState: StateFlow<Expense> = expenseRepository.getExpense(expenseId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Expense(description = "", amountSatang = 0L) // ค่าเริ่มต้น
        )

    fun updateExpense(description: String, amountSatang: Long) {
        viewModelScope.launch {
            val updatedExpense = uiState.value.copy(description = description, amountSatang = amountSatang)
            expenseRepository.updateExpense(updatedExpense)
        }
    }
}
