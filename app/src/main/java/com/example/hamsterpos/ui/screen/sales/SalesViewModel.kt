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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// [EDITED] เพิ่ม transactionItemDao เข้ามาใน Constructor
class SalesViewModel(
    private val productDao: ProductDao,
    private val transactionDao: TransactionDao,
    private val shopInfoDao: ShopInfoDao,
    private val transactionItemDao: TransactionItemDao // เพิ่ม Dao ใหม่
) : ViewModel() {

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

    // [EDITED] แก้ไขฟังก์ชัน completeSale ให้รับรายการสินค้าเข้ามา และบันทึก TransactionItem
    fun completeSale(billItems: List<BillItem>, paymentMethod: PaymentMethod) {
        if (billItems.isEmpty()) return

        val totalSatang = billItems.sumOf { it.unitPriceSatang * it.quantity }

        viewModelScope.launch {
            // 1. สร้าง Transaction หลัก
            val newTransaction = Transaction(totalSatang = totalSatang, paymentMethod = paymentMethod)
            // 2. แปลง BillItem เป็น TransactionItem
            val transactionItems = billItems.map { billItem ->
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
