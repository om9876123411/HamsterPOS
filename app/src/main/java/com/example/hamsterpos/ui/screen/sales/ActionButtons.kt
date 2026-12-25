package com.example.hamsterpos.ui.screen.sales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hamsterpos.R
import com.example.hamsterpos.ui.theme.LocalAppDimens

// [FIXED] แก้ไขปุ่ม ActionButtons
@Composable
fun ActionButtons(onCashClick: () -> Unit, onQrClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onCashClick,
            modifier = Modifier
                .weight(1f)
                // [FIXED] ใช้ขนาดจาก Dimens
                .height(LocalAppDimens.current.actionButtonHeight),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27AE60)) // สีเขียวใหม่
        ) {
            Text(
                stringResource(R.string.sales_cash_button),
                // [FIXED] ใช้ขนาดจาก Dimens
                fontSize = LocalAppDimens.current.actionButtonText,
                fontWeight = FontWeight.Bold,
                softWrap = false // ป้องกันการขึ้นบรรทัดใหม่
            )
        }
        Button(
            onClick = onQrClick,
            modifier = Modifier
                .weight(1f)
                // [FIXED] ใช้ขนาดจาก Dimens
                .height(LocalAppDimens.current.actionButtonHeight),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2980B9)) // สีน้ำเงินใหม่
        ) {
            Text(
                stringResource(R.string.sales_qr_button),
                fontSize = LocalAppDimens.current.actionButtonText,
                fontWeight = FontWeight.Bold,
                softWrap = false // ป้องกันการขึ้นบรรทัดใหม่
            )
        }
    }
}
