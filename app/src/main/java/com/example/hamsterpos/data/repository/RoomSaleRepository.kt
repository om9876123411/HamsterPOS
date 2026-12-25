package com.example.hamsterpos.data.repository

import com.example.hamsterpos.data.dao.TransactionDao
import com.example.hamsterpos.data.dao.TransactionItemDao
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem
import com.example.hamsterpos.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow

class RoomSaleRepository(
    private val transactionDao: TransactionDao,
    private val transactionItemDao: TransactionItemDao
) : SaleRepository {
    override suspend fun insertSale(transaction: Transaction, items: List<TransactionItem>) {
        transactionDao.insertSale(transaction, items)
    }

    override fun getTransactionsForDay(startTime: Long, endTime: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsForDay(startTime, endTime)

    override fun getAllTransactions(): Flow<List<Transaction>> =
        transactionDao.getAllTransactions()

    override fun getItemsForTransaction(transactionId: Long): Flow<List<TransactionItem>> =
        transactionItemDao.getItemsForTransaction(transactionId)

    override suspend fun getAllItems(): List<TransactionItem> =
        transactionItemDao.getAllItems()
}
