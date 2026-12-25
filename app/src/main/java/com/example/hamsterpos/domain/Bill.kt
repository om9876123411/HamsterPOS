package com.example.hamsterpos.domain

import com.example.hamsterpos.data.model.BillItem
import com.example.hamsterpos.data.model.Product

object Bill {
    fun addProduct(items: List<BillItem>, product: Product): List<BillItem> {
        val existingItem = items.find { it.productId == product.id }
        return if (existingItem != null) {
            items.map { item ->
                if (item.productId == product.id) item.copy(quantity = item.quantity + 1) else item
            }
        } else {
            items + BillItem(
                productId = product.id,
                name = product.name,
                unitPriceSatang = product.priceSatang,
                quantity = 1
            )
        }
    }

    fun changeQuantity(items: List<BillItem>, productId: Int, change: Int): List<BillItem> {
        val existingItem = items.find { it.productId == productId } ?: return items
        val newQuantity = existingItem.quantity + change
        return if (newQuantity > 0) {
            items.map { item ->
                if (item.productId == productId) item.copy(quantity = newQuantity) else item
            }
        } else {
            items.filterNot { it.productId == productId }
        }
    }

    fun totalSatang(items: List<BillItem>): Long =
        items.sumOf { it.unitPriceSatang * it.quantity }
}
