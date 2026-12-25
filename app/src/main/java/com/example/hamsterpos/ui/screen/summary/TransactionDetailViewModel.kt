package com.example.hamsterpos.ui.screen.summary

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.TransactionItem
import com.example.hamsterpos.domain.repository.SaleRepository
import kotlinx.coroutines.flow.*

class TransactionDetailViewModel(
    savedStateHandle: SavedStateHandle,
    saleRepository: SaleRepository
) : ViewModel() {

    private val transactionId: Long = checkNotNull(savedStateHandle["transactionId"])

    val transactionItems: StateFlow<List<TransactionItem>> =
        saleRepository.getItemsForTransaction(transactionId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = listOf()
            )
}
