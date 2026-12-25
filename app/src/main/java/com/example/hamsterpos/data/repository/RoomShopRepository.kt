package com.example.hamsterpos.data.repository

import com.example.hamsterpos.data.dao.ShopInfoDao
import com.example.hamsterpos.data.model.ShopInfo
import com.example.hamsterpos.domain.repository.ShopRepository
import kotlinx.coroutines.flow.Flow

class RoomShopRepository(
    private val shopInfoDao: ShopInfoDao
) : ShopRepository {
    override fun getShopInfo(): Flow<ShopInfo?> = shopInfoDao.getShopInfo()

    override suspend fun insertOrUpdate(shopInfo: ShopInfo) {
        shopInfoDao.insertOrUpdate(shopInfo)
    }
}
