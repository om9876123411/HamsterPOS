package com.example.hamsterpos.domain.repository

import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem
import kotlinx.coroutines.flow.Flow

interface SaleRepository {
    suspend fun insertSale(transaction: Transaction, items: List<TransactionItem>)
    fun getTransactionsForDay(startTime: Long, endTime: Long): Flow<List<Transaction>>
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getItemsForTransaction(transactionId: Long): Flow<List<TransactionItem>>
    suspend fun getAllItems(): List<TransactionItem>
}
