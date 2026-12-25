package com.example.hamsterpos.ui.screen.sales

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hamsterpos.R
import com.example.hamsterpos.data.model.BillItem
import com.example.hamsterpos.domain.Money
import com.example.hamsterpos.ui.theme.LocalAppDimens

// --- [REVISED] BillDisplay และ BillListItem ---
@Composable
fun BillDisplay(
    modifier: Modifier = Modifier,
    items: List<BillItem>,
    total: Long,
    onClearBill: () -> Unit,
    onQuantityChange: (productId: Int, change: Int) -> Unit
) {

    Card(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        shape = RoundedCornerShape(24.dp), // ขอบมนขึ้น
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 24.dp)) {
                Text(
                    text = Money.baht(total),
                    // [FIXED] ใช้ขนาดจาก Dimens
                    fontSize = LocalAppDimens.current.displayTotal,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(
                    onClick = onClearBill,
                    modifier = Modifier.align(Alignment.TopEnd),
                    enabled = items.isNotEmpty()
                ) {
                    Text(stringResource(R.string.sales_clear_bill))
                }
            }
            Divider(color = MaterialTheme.colorScheme.background)
            if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.sales_empty_bill), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(items, key = { it.productId }) { item ->
                        BillListItem(
                            item = item,
                            onIncrease = { onQuantityChange(item.productId, 1) },
                            onDecrease = { onQuantityChange(item.productId, -1) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BillListItem(item: BillItem, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Bold,
                // [FIXED] ใช้ขนาดจาก Dimens
                fontSize = LocalAppDimens.current.billItemTitle
            )
            Text(
                stringResource(R.string.sales_item_quantity, item.quantity),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = Money.number(item.unitPriceSatang * item.quantity),
            fontWeight = FontWeight.SemiBold,
            // [FIXED] ใช้ขนาดจาก Dimens
            fontSize = LocalAppDimens.current.displayTotal,
            color = MaterialTheme.colorScheme.primary
        )
        // ปุ่มลดจำนวน
        OutlinedIconButton(
            onClick = onDecrease,
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant)
        ) {
            Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.sales_decrease_quantity), modifier = Modifier.size(18.dp))
        }
        // ปุ่มเพิ่มจำนวน
        IconButton(
            onClick = onIncrease,
            modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary, CircleShape)
        ) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.sales_increase_quantity), tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}
