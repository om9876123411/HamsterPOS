package com.example.hamsterpos.domain.sale

import com.example.hamsterpos.data.model.BillItem
import com.example.hamsterpos.data.model.PaymentMethod
import com.example.hamsterpos.data.model.Transaction
import com.example.hamsterpos.data.model.TransactionItem
import com.example.hamsterpos.domain.Bill
import com.example.hamsterpos.domain.repository.SaleRepository

class CompleteSaleWorkflow(
    private val saleRepository: SaleRepository
) {
    suspend fun run(items: List<BillItem>, method: PaymentMethod): Boolean {
        if (!validate(items)) return false
        val (transaction, transactionItems) = buildSaleData(items, method)
        persist(transaction, transactionItems)
        return true
    }

    private fun validate(items: List<BillItem>): Boolean = items.isNotEmpty()

    private fun buildSaleData(
        items: List<BillItem>,
        method: PaymentMethod
    ): Pair<Transaction, List<TransactionItem>> {
        val totalSatang = Bill.totalSatang(items)
        val transaction = Transaction(totalSatang = totalSatang, paymentMethod = method)
        val transactionItems = items.map { billItem ->
            TransactionItem(
                transactionId = 0, // insertSale ใส่เลขจริงให้
                productName = billItem.name,
                unitPriceSatang = billItem.unitPriceSatang,
                quantity = billItem.quantity
            )
        }
        return transaction to transactionItems
    }

    private suspend fun persist(transaction: Transaction, items: List<TransactionItem>) {
        saleRepository.insertSale(transaction, items)
    }
}
