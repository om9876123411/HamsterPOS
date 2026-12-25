package com.example.hamsterpos.ui.screen.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.domain.SalesCsv
import com.example.hamsterpos.domain.repository.SaleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import java.util.TimeZone

class TransactionHistoryViewModel(
    private val saleRepository: SaleRepository
) : ViewModel() {
    val allTransactions: StateFlow<List<Transaction>> = saleRepository.getAllTransactions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf()
        )

    // [NEW] ฟังก์ชันสำหรับสร้างเนื้อหาไฟล์ CSV
    suspend fun generateCsvContent(): String {
        val transactions = saleRepository.getAllTransactions().first()
        val items = saleRepository.getAllItems()
        return SalesCsv.build(transactions, items, TimeZone.getDefault())
    }
}
