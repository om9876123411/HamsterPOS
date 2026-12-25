package com.example.hamsterpos.ui.screen.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.domain.SalesCsv
import com.example.hamsterpos.domain.repository.SaleRepository
import com.example.hamsterpos.ui.LoadState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.TimeZone

class TransactionHistoryViewModel(
    private val saleRepository: SaleRepository
) : ViewModel() {
    val allTransactions: StateFlow<LoadState<List<Transaction>>> = saleRepository.getAllTransactions()
        .map<List<Transaction>, LoadState<List<Transaction>>> { LoadState.Ready(it) }
        .catch { emit(LoadState.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LoadState.Loading
        )

    // [NEW] ฟังก์ชันสำหรับสร้างเนื้อหาไฟล์ CSV
    suspend fun generateCsvContent(): String {
        val transactions = saleRepository.getAllTransactions().first()
        val items = saleRepository.getAllItems()
        return SalesCsv.build(transactions, items, TimeZone.getDefault())
    }
}
