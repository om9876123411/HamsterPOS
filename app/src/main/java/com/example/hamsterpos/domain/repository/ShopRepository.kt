package com.example.hamsterpos.domain.repository

import com.example.hamsterpos.data.model.ShopInfo
import kotlinx.coroutines.flow.Flow

interface ShopRepository {
    fun getShopInfo(): Flow<ShopInfo?>
    suspend fun insertOrUpdate(shopInfo: ShopInfo)
}
