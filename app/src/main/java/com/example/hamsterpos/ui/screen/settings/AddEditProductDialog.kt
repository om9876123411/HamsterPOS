package com.example.hamsterpos.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hamsterpos.R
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
        title = { Text(stringResource(if (product == null) R.string.products_dialog_add_title else R.string.products_dialog_edit_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.products_name_label)) },
                    isError = name.isBlank() && isError
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text(stringResource(R.string.products_price_label)) },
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
                Text(stringResource(R.string.common_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
