package com.example.hamsterpos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.hamsterpos.data.dao.ExpenseDao
import com.example.hamsterpos.data.dao.ProductDao
import com.example.hamsterpos.data.dao.ShopInfoDao
import com.example.hamsterpos.data.dao.TransactionDao
import com.example.hamsterpos.data.dao.TransactionItemDao
import com.example.hamsterpos.data.model.Expense
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.data.model.ShopInfo
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem

// [แก้ไข] เพิ่ม TransactionItem::class และเปลี่ยน version เป็น 2
@Database(entities = [ShopInfo::class, Product::class, Transaction::class, Expense::class, TransactionItem::class], version = 2, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {

    abstract fun shopInfoDao(): ShopInfoDao
    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionItemDao(): TransactionItemDao // [แก้ไข] เพิ่ม abstract fun สำหรับ Dao ใหม่
    abstract fun expenseDao(): ExpenseDao // [เพิ่ม] บรรทัดนี้

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hamster_pos_database"
                )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
