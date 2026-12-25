package com.example.hamsterpos.domain.sale

import com.example.hamsterpos.data.model.BillItem
import com.example.hamsterpos.data.model.PaymentMethod
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem
import com.example.hamsterpos.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CompleteSaleWorkflowTest {

    private class FakeSaleRepository(
        private val errorToThrow: Throwable? = null
    ) : SaleRepository {
        var insertCallCount = 0
        var savedTransaction: Transaction? = null
        var savedItems: List<TransactionItem>? = null

        override suspend fun insertSale(transaction: Transaction, items: List<TransactionItem>) {
            insertCallCount++
            errorToThrow?.let { throw it }
            savedTransaction = transaction
            savedItems = items
        }

        override fun getTransactionsForDay(startTime: Long, endTime: Long): Flow<List<Transaction>> = emptyFlow()
        override fun getAllTransactions(): Flow<List<Transaction>> = emptyFlow()
        override fun getItemsForTransaction(transactionId: Long): Flow<List<TransactionItem>> = emptyFlow()
        override suspend fun getAllItems(): List<TransactionItem> = emptyList()
    }

    @Test fun emptyBillReturnsFalseWithoutInserting() = runBlocking {
        val repo = FakeSaleRepository()
        val workflow = CompleteSaleWorkflow(repo)

        val result = workflow.run(emptyList(), PaymentMethod.CASH)

        assertFalse(result)
        assertEquals(0, repo.insertCallCount)
    }

    @Test fun calculatesTotalSatangAndSavesAllItems() = runBlocking {
        val repo = FakeSaleRepository()
        val workflow = CompleteSaleWorkflow(repo)
        val bill = listOf(
            BillItem(productId = 1, name = "น้ำดื่ม", unitPriceSatang = 1250L, quantity = 3),
            BillItem(productId = 2, name = "ขนมปัง", unitPriceSatang = 2000L, quantity = 1)
        )

        val result = workflow.run(bill, PaymentMethod.CASH)

        assertTrue(result)
        assertEquals(1, repo.insertCallCount)
        assertEquals(5750L, repo.savedTransaction?.totalSatang)
        assertEquals(2, repo.savedItems?.size)
        assertEquals("น้ำดื่ม", repo.savedItems?.get(0)?.productName)
        assertEquals(3, repo.savedItems?.get(0)?.quantity)
        assertEquals(1250L, repo.savedItems?.get(0)?.unitPriceSatang)
        assertEquals("ขนมปัง", repo.savedItems?.get(1)?.productName)
        assertEquals(1, repo.savedItems?.get(1)?.quantity)
        assertEquals(2000L, repo.savedItems?.get(1)?.unitPriceSatang)
    }

    @Test fun savesQrPaymentMethod() = runBlocking {
        val repo = FakeSaleRepository()
        val workflow = CompleteSaleWorkflow(repo)
        val bill = listOf(
            BillItem(productId = 1, name = "กาแฟ", unitPriceSatang = 4500L, quantity = 1)
        )

        val result = workflow.run(bill, PaymentMethod.QR)

        assertTrue(result)
        assertEquals(PaymentMethod.QR, repo.savedTransaction?.paymentMethod)
    }

    @Test fun rethrowsExceptionFromRepository() = runBlocking {
        val expected = IllegalStateException("disk full")
        val repo = FakeSaleRepository(errorToThrow = expected)
        val workflow = CompleteSaleWorkflow(repo)
        val bill = listOf(
            BillItem(productId = 1, name = "กาแฟ", unitPriceSatang = 4500L, quantity = 1)
        )

        try {
            workflow.run(bill, PaymentMethod.CASH)
            fail("Expected exception to be rethrown")
        } catch (actual: IllegalStateException) {
            assertEquals("disk full", actual.message)
        }
    }
}
