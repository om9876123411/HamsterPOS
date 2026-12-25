package com.example.hamsterpos.domain

import com.example.hamsterpos.data.model.BillItem
import com.example.hamsterpos.data.model.Product
import org.junit.Assert.assertEquals
import org.junit.Test

class BillTest {
    @Test fun keepsProductsWithSameNameAndDifferentIdsSeparate() {
        val p1 = Product(id = 1, name = "กาแฟ", priceSatang = 4000L)
        val p2 = Product(id = 2, name = "กาแฟ", priceSatang = 5000L)

        val items = Bill.addProduct(Bill.addProduct(emptyList(), p1), p2)

        assertEquals(2, items.size)
        assertEquals(1, items[0].productId)
        assertEquals(2, items[1].productId)
    }

    @Test fun incrementsQuantityWhenAddingSameProductAgain() {
        val product = Product(id = 1, name = "ชาเย็น", priceSatang = 3500L)

        val items = Bill.addProduct(Bill.addProduct(emptyList(), product), product)

        assertEquals(1, items.size)
        assertEquals(2, items[0].quantity)
    }

    @Test fun removesItemWhenQuantityDropsToZeroOrBelow() {
        val product = Product(id = 1, name = "ขนมปัง", priceSatang = 2000L)
        val initial = Bill.addProduct(emptyList(), product)

        val afterDecrement = Bill.changeQuantity(initial, productId = 1, change = -1)

        assertEquals(emptyList<BillItem>(), afterDecrement)
    }

    @Test fun calculatesTotalSatang() {
        val items = listOf(
            BillItem(productId = 1, name = "น้ำดื่ม", unitPriceSatang = 1250L, quantity = 3)
        )

        assertEquals(3750L, Bill.totalSatang(items))
    }
}
