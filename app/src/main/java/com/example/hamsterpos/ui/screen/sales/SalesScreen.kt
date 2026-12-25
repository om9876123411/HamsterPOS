// Path: app/src/main/java/com/example/hamsterpos/ui/screen/sales/SalesScreen.kt
package com.example.hamsterpos.ui.screen.sales

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hamsterpos.R
import com.example.hamsterpos.data.model.PaymentMethod
import com.example.hamsterpos.domain.Bill
import com.example.hamsterpos.domain.PromptPayQr
import com.example.hamsterpos.ui.AppViewModelProvider
import com.example.hamsterpos.ui.components.ConfirmDialog
import com.example.hamsterpos.ui.theme.HamsterPOSTheme

// --- Main Composable for the Sales Screen ---
@Composable
fun SalesScreen(
    viewModel: SalesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val billItems by viewModel.billItems.collectAsState()
    val showQrDialog = rememberSaveable { mutableStateOf(false) }
    var showClearBillDialog by rememberSaveable { mutableStateOf(false) }
    val totalAmount = remember(viewModel) { derivedStateOf { Bill.totalSatang(billItems) } }

    val quickSaleProducts by viewModel.allProducts.collectAsState()
    val shopInfo by viewModel.shopInfo.collectAsState()
    val promptPayId = shopInfo?.promptPayId ?: ""
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.saleError.collect { messageRes ->
            Toast.makeText(context, context.getString(messageRes), Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        // [FIXED] ปรับสัดส่วน weight ใหม่
        BillDisplay(
            modifier = Modifier.weight(1.4f), // เพิ่มพื้นที่ให้ส่วนแสดงบิล
            items = billItems,
            total = totalAmount.value,
            onClearBill = { showClearBillDialog = true },
            onQuantityChange = { productId, change -> viewModel.updateItemQuantity(productId, change) }
        )
        QuickItemsGrid(
            modifier = Modifier.weight(1f), // ลดพื้นที่ของตารางสินค้าลง
            products = quickSaleProducts,
            onProductClick = { product -> viewModel.addItemToBill(product) }
        )
        ActionButtons(
            onCashClick = { if (billItems.isNotEmpty()) viewModel.completeSale(PaymentMethod.CASH) },
            onQrClick = { if (billItems.isNotEmpty()) showQrDialog.value = true }
        )
    }

//    // [NEW] ใช้ LaunchedEffect เพื่อตรวจสอบการชำระเงินเป็นระยะ
//    LaunchedEffect(Unit) {
//        while (true) {
//            // ตรวจสอบว่ายอดเงินที่ได้รับตรงกับยอดที่รอหรือไม่
//            if (PaymentNotificationListener.lastReceivedAmount == totalAmount.value) {
//                PaymentNotificationListener.lastReceivedAmount = null // เคลียร์ค่า
//                showQrDialog.value = false
//                completeSale(PaymentMethod.QR)
//                break // ออกจาก Loop
//            }
//            delay(1500) // รอ 1 วินาทีแล้วเช็คใหม่
//        }
//    }

    if (showQrDialog.value) {
        val payload = remember(promptPayId, totalAmount.value) {
            PromptPayQr.payload(promptPayId, totalAmount.value)
        }
        val qrBitmap = remember(payload) { if (payload.isNotBlank()) generateQrBitmap(payload) else null }
        QrCodeDialog(
            qrBitmap = qrBitmap,
            amount = totalAmount.value,
            hasPromptPayId = promptPayId.isNotBlank(),
            onConfirm = {
                showQrDialog.value = false
                viewModel.completeSale(PaymentMethod.QR)
            },
            onDismiss = { showQrDialog.value = false }
        )
    }

    if (showClearBillDialog) {
        ConfirmDialog(
            title = stringResource(R.string.sales_clear_bill),
            message = stringResource(R.string.sales_clear_bill_confirm),
            confirmText = stringResource(R.string.sales_clear_bill),
            onConfirm = {
                viewModel.clearBill()
                showClearBillDialog = false
            },
            onDismiss = { showClearBillDialog = false }
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun SalesScreenPreview() { HamsterPOSTheme { SalesScreen() } }
