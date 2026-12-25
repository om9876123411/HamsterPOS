package com.example.hamsterpos.data.repository

import com.example.hamsterpos.data.dao.ExpenseDao
import com.example.hamsterpos.data.model.Expense
import com.example.hamsterpos.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow

class RoomExpenseRepository(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {
    override fun getAllExpenses(): Flow<List<Expense>> = expenseDao.getAllExpenses()

    override fun getExpense(id: Int): Flow<Expense> = expenseDao.getExpense(id)

    override fun getTotalExpensesForDay(startTime: Long, endTime: Long): Flow<Long?> =
        expenseDao.getTotalExpensesForDay(startTime, endTime)

    override suspend fun insertExpense(expense: Expense) {
        expenseDao.insertExpense(expense)
    }

    override suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }
}
