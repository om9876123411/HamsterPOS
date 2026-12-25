package com.example.hamsterpos.ui.screen.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.dao.TransactionDao
import com.example.hamsterpos.data.dao.TransactionItemDao
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.domain.SalesCsv
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import java.util.TimeZone

class TransactionHistoryViewModel(
    private val transactionDao: TransactionDao,
    private val transactionItemDao: TransactionItemDao
) : ViewModel() {
    val allTransactions: StateFlow<List<Transaction>> = transactionDao.getAllTransactions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf()
        )

    // [NEW] ฟังก์ชันสำหรับสร้างเนื้อหาไฟล์ CSV
    suspend fun generateCsvContent(): String {
        val transactions = transactionDao.getAllTransactions().first()
        val items = transactionItemDao.getAllItems()
        return SalesCsv.build(transactions, items, TimeZone.getDefault())
    }
}
