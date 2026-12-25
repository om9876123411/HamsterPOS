package com.example.hamsterpos.ui.screen.sales

import com.example.hamsterpos.data.model.PaymentMethod
import androidx.lifecycle.*
import com.example.hamsterpos.data.dao.ProductDao
import com.example.hamsterpos.data.dao.ShopInfoDao
import com.example.hamsterpos.data.dao.TransactionDao
import com.example.hamsterpos.data.dao.TransactionItemDao
import com.example.hamsterpos.data.model.BillItem
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.data.model.ShopInfo
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

// [EDITED] เพิ่ม transactionItemDao เข้ามาใน Constructor
class SalesViewModel(
    private val productDao: ProductDao,
    private val transactionDao: TransactionDao,
    private val shopInfoDao: ShopInfoDao,
    private val transactionItemDao: TransactionItemDao // เพิ่ม Dao ใหม่
) : ViewModel() {

    private val _billItems = MutableStateFlow<List<BillItem>>(emptyList())
    val billItems: StateFlow<List<BillItem>> = _billItems.asStateFlow()

    val allProducts: StateFlow<List<Product>> = productDao.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf()
        )

    val shopInfo: StateFlow<ShopInfo?> = shopInfoDao.getShopInfo()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun updateItemQuantity(productName: String, change: Int) {
        _billItems.update { currentItems ->
            val existingItem = currentItems.find { it.name == productName } ?: return@update currentItems
            val newQuantity = existingItem.quantity + change
            if (newQuantity > 0) {
                currentItems.map { item ->
                    if (item === existingItem) item.copy(quantity = newQuantity) else item
                }
            } else {
                currentItems.filterNot { it === existingItem }
            }
        }
    }

    fun addItemToBill(product: Product) {
        _billItems.update { currentItems ->
            val existingItem = currentItems.find { it.name == product.name }
            if (existingItem != null) {
                currentItems.map { item ->
                    if (item === existingItem) item.copy(quantity = existingItem.quantity + 1) else item
                }
            } else {
                currentItems + BillItem(
                    id = Random.nextInt(),
                    name = product.name,
                    unitPriceSatang = product.priceSatang,
                    quantity = 1
                )
            }
        }
    }

    fun clearBill() {
        _billItems.value = emptyList()
    }

    // [EDITED] อ่านรายการสินค้าจาก ViewModel เอง บันทึก TransactionItem แล้วล้างบิลทันที
    fun completeSale(paymentMethod: PaymentMethod) {
        val currentItems = _billItems.getAndUpdate { emptyList() }
        if (currentItems.isEmpty()) return

        val totalSatang = currentItems.sumOf { it.unitPriceSatang * it.quantity }

        viewModelScope.launch {
            // 1. สร้าง Transaction หลัก
            val newTransaction = Transaction(totalSatang = totalSatang, paymentMethod = paymentMethod)
            // 2. แปลง BillItem เป็น TransactionItem
            val transactionItems = currentItems.map { billItem ->
                TransactionItem(
                    transactionId = 0, // insertSale ใส่เลขจริงให้
                    productName = billItem.name,
                    unitPriceSatang = billItem.unitPriceSatang,
                    quantity = billItem.quantity
                )
            }

            // 3. บันทึกทั้งบิลใน transaction เดียว
            transactionDao.insertSale(newTransaction, transactionItems)
        }
    }
}


/*
// Factory สำหรับสร้าง SalesViewModel
class SalesViewModelFactory(
    private val productDao: ProductDao,
    private val transactionDao: TransactionDao,
    private val shopInfoDao: ShopInfoDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SalesViewModel(productDao, transactionDao, shopInfoDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}*/
