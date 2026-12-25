package com.example.hamsterpos.ui.screen.summary

import com.example.hamsterpos.data.model.PaymentMethod
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.domain.dayRangeOf
import com.example.hamsterpos.domain.repository.ExpenseRepository
import com.example.hamsterpos.domain.repository.SaleRepository
import com.example.hamsterpos.ui.LoadState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.TimeZone

// Data class สำหรับเก็บสถานะของ UI หน้าสรุปยอด
data class SummaryUiState(
    val totalSales: Long = 0L,
    val cashSales: Long = 0L,
    val qrSales: Long = 0L,
    val totalExpenses: Long = 0L, // สำหรับอนาคต
    val recentTransactions: List<Transaction> = listOf()
)

class SummaryViewModel(
    saleRepository: SaleRepository,
    expenseRepository: ExpenseRepository
) : ViewModel() {

    private val currentDayRange = flow {
        while (true) {
            emit(dayRangeOf(System.currentTimeMillis(), TimeZone.getDefault()))
            delay(60_000L)
        }
    }.distinctUntilChanged()

    // StateFlow ที่จะปล่อย SummaryUiState ออกไปให้ UI อัปเดตอัตโนมัติ
    @OptIn(ExperimentalCoroutinesApi::class)
    val summaryUiState: StateFlow<LoadState<SummaryUiState>> =
        currentDayRange.flatMapLatest { range ->
            saleRepository.getTransactionsForDay(range.start, range.end)
                .combine(expenseRepository.getTotalExpensesForDay(range.start, range.end)) { transactions, totalExpenses ->
                    val total = transactions.sumOf { it.totalSatang }
                    val cash = transactions.filter { it.paymentMethod == PaymentMethod.CASH }.sumOf { it.totalSatang }
                    val qr = transactions.filter { it.paymentMethod == PaymentMethod.QR }.sumOf { it.totalSatang }

                    SummaryUiState(
                        totalSales = total,
                        cashSales = cash,
                        qrSales = qr,
                        totalExpenses = totalExpenses ?: 0L, // ถ้าไม่มีรายจ่าย ให้เป็น 0
                        recentTransactions = transactions.take(3)
                    )
                }
        }
            .map<SummaryUiState, LoadState<SummaryUiState>> { LoadState.Ready(it) }
            .catch { emit(LoadState.Error) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = LoadState.Loading
            )
}
