package com.example.hamsterpos.ui.screen.sales

import com.example.hamsterpos.data.model.PaymentMethod
import androidx.lifecycle.*
import com.example.hamsterpos.R
import com.example.hamsterpos.data.model.BillItem
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.data.model.ShopInfo
import com.example.hamsterpos.domain.Bill
import com.example.hamsterpos.domain.repository.ProductRepository
import com.example.hamsterpos.domain.repository.SaleRepository
import com.example.hamsterpos.domain.repository.ShopRepository
import com.example.hamsterpos.domain.sale.CompleteSaleWorkflow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SalesViewModel(
    productRepository: ProductRepository,
    saleRepository: SaleRepository,
    shopRepository: ShopRepository
) : ViewModel() {

    private val completeSaleWorkflow = CompleteSaleWorkflow(saleRepository)

    private val _billItems = MutableStateFlow<List<BillItem>>(emptyList())
    val billItems: StateFlow<List<BillItem>> = _billItems.asStateFlow()

    private val _isSaving = MutableStateFlow(false)

    private val _saleError = Channel<Int>(Channel.BUFFERED)
    val saleError: Flow<Int> = _saleError.receiveAsFlow()

    val allProducts: StateFlow<List<Product>> = productRepository.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf()
        )

    val shopInfo: StateFlow<ShopInfo?> = shopRepository.getShopInfo()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun updateItemQuantity(productId: Int, change: Int) {
        if (_isSaving.value) return
        _billItems.update { currentItems -> Bill.changeQuantity(currentItems, productId, change) }
    }

    fun addItemToBill(product: Product) {
        if (_isSaving.value) return
        _billItems.update { currentItems -> Bill.addProduct(currentItems, product) }
    }

    fun clearBill() {
        if (_isSaving.value) return
        _billItems.value = emptyList()
    }

    fun completeSale(paymentMethod: PaymentMethod) {
        if (!_isSaving.compareAndSet(expect = false, update = true)) return
        val currentItems = _billItems.value
        if (currentItems.isEmpty()) {
            _isSaving.value = false
            return
        }

        viewModelScope.launch {
            try {
                if (completeSaleWorkflow.run(currentItems, paymentMethod)) {
                    _billItems.value = emptyList()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _saleError.trySend(R.string.sales_save_failed)
            } finally {
                _isSaving.value = false
            }
        }
    }
}
