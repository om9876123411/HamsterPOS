package com.example.hamsterpos.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.hamsterpos.R
import com.example.hamsterpos.domain.PromptPayId
import com.example.hamsterpos.ui.AppViewModelProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopSettingsScreen(
    navController: NavController,
    viewModel: ShopSettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val currentShopInfo by viewModel.shopInfo.collectAsState()

    // State สำหรับเก็บค่าใน TextField
    var shopName by rememberSaveable { mutableStateOf("") }
    var promptPayId by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }
    var initialized by rememberSaveable { mutableStateOf(false) }
    val normalizedPromptPay = PromptPayId.normalize(promptPayId)
    val isPromptPayError = (promptPayId.isNotEmpty() || showError) && normalizedPromptPay == null

    // เมื่อข้อมูลร้านค้าจากฐานข้อมูลโหลดเสร็จครั้งแรก ให้ตั้งค่าใน TextField
    LaunchedEffect(currentShopInfo) {
        if (!initialized) {
            currentShopInfo?.let {
                shopName = it.shopName
                promptPayId = it.promptPayId
                initialized = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shop_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (normalizedPromptPay != null) {
                    viewModel.updateShopInfo(shopName, normalizedPromptPay)
                    navController.navigateUp() // บันทึกแล้วกลับไปหน้าก่อนหน้า
                } else {
                    showError = true
                }
            }) {
                Icon(Icons.Filled.Check, stringResource(R.string.shop_settings_save_cd))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = shopName,
                onValueChange = { shopName = it },
                label = { Text(stringResource(R.string.shop_settings_name_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = promptPayId,
                onValueChange = { promptPayId = it },
                label = { Text(stringResource(R.string.promptpay_label)) },
                isError = isPromptPayError,
                supportingText = if (isPromptPayError) {
                    { Text(stringResource(R.string.promptpay_invalid)) }
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}