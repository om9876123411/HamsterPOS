package com.example.hamsterpos

import android.app.Application
import com.example.hamsterpos.data.AppDatabase
import com.example.hamsterpos.data.repository.RoomExpenseRepository
import com.example.hamsterpos.data.repository.RoomProductRepository
import com.example.hamsterpos.data.repository.RoomSaleRepository
import com.example.hamsterpos.data.repository.RoomShopRepository
import com.example.hamsterpos.domain.repository.ExpenseRepository
import com.example.hamsterpos.domain.repository.ProductRepository
import com.example.hamsterpos.domain.repository.SaleRepository
import com.example.hamsterpos.domain.repository.ShopRepository

class HamsterPOSApplication : Application() {
    // ใช้ lazy เพื่อให้ database ถูกสร้างขึ้นเมื่อมีการเรียกใช้ครั้งแรกเท่านั้น
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    val productRepository: ProductRepository by lazy {
        RoomProductRepository(database.productDao())
    }
    val saleRepository: SaleRepository by lazy {
        RoomSaleRepository(database.transactionDao(), database.transactionItemDao())
    }
    val expenseRepository: ExpenseRepository by lazy {
        RoomExpenseRepository(database.expenseDao())
    }
    val shopRepository: ShopRepository by lazy {
        RoomShopRepository(database.shopInfoDao())
    }
}