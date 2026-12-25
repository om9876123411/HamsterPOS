package com.example.hamsterpos.data.repository

import com.example.hamsterpos.data.dao.ProductDao
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

class RoomProductRepository(
    private val productDao: ProductDao
) : ProductRepository {
    override fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()

    override suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product)
    }

    override suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    override suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }
}
