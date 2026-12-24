package com.example.hamsterpos.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val totalSatang: Long,
    val paymentMethod: PaymentMethod,
    val createdAt: Long = System.currentTimeMillis()
)