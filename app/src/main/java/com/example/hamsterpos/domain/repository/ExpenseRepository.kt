package com.example.hamsterpos.domain.repository

import com.example.hamsterpos.data.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpense(id: Int): Flow<Expense>
    fun getTotalExpensesForDay(startTime: Long, endTime: Long): Flow<Long?>
    suspend fun insertExpense(expense: Expense)
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
}
