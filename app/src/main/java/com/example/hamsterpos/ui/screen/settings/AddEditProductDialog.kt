package com.example.hamsterpos.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.domain.Money

@Composable
fun AddEditProductDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onConfirm: (String, Long) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(product?.name ?: "") }
    var price by rememberSaveable { mutableStateOf(product?.priceSatang?.let { Money.plain(it) } ?: "") }
    var isError by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "เพิ่มสินค้าใหม่" else "แก้ไขสินค้า") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ชื่อสินค้า") },
                    isError = name.isBlank() && isError
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("ราคา") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = price.isBlank() && isError
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val priceSatang = Money.parse(price)
                if (name.isNotBlank() && priceSatang != null) {
                    onConfirm(name, priceSatang)
                } else {
                    isError = true
                }
            }) {
                Text("บันทึก")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        }
    )
}
