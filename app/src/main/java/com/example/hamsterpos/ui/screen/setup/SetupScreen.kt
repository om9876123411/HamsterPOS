// Path: app/src/main/java/com/example/hamsterpos/ui/screen/setup/SetupScreen.kt
package com.example.hamsterpos.ui.screen.setup

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hamsterpos.R
import com.example.hamsterpos.domain.PromptPayId
import com.example.hamsterpos.ui.AppViewModelProvider
import com.example.hamsterpos.ui.theme.LocalAppDimens

@Composable
fun SetupScreen(
    onNavigateToMain: () -> Unit,
    viewModel: SetupViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    var shopName by rememberSaveable { mutableStateOf("") }
    var promptPayInfo by rememberSaveable { mutableStateOf("") }
    val normalizedPromptPay = PromptPayId.normalize(promptPayInfo)
    val isPromptPayError = promptPayInfo.isNotEmpty() && normalizedPromptPay == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.setup_welcome),
            // [FIXED] ใช้ขนาดจาก Dimens ที่เลือกให้
            fontSize = LocalAppDimens.current.welcomeTitle,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 40.sp, // เพิ่มระยะห่างระหว่างบรรทัด
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.setup_subtitle),
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        // ... ส่วนที่เหลือของ UI เหมือนเดิม ...
        OutlinedTextField(
            value = shopName,
            onValueChange = { shopName = it },
            label = { Text(stringResource(R.string.setup_shop_name_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = promptPayInfo,
            onValueChange = { promptPayInfo = it },
            label = { Text(stringResource(R.string.promptpay_label)) },
            isError = isPromptPayError,
            supportingText = if (isPromptPayError) {
                { Text(stringResource(R.string.promptpay_invalid)) }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.setup_promptpay_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp).fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = {
                normalizedPromptPay?.let { validPromptPay ->
                    viewModel.saveShopInfo(shopName, validPromptPay, onNavigateToMain)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = normalizedPromptPay != null
        ) {
            Text(stringResource(R.string.setup_start_button), fontSize = 18.sp)
        }
    }
}