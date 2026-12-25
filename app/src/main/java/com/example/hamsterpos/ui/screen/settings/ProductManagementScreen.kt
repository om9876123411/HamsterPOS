package com.example.hamsterpos.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.ui.components.ConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductManagementScreen(
    navController: androidx.navigation.NavController,
    viewModel: ProductManagementViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val products by viewModel.allProducts.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("จัดการสินค้าขายเร็ว") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                productToEdit = null // Ensure we're adding a new product
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, "Add Product")
            }
        }
    ) { paddingValues ->
        if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("ยังไม่มีสินค้า\nกดปุ่ม + เพื่อเพิ่มสินค้าชิ้นแรก", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 8.dp)
            ) {
                items(products, key = { it.id }) { product ->
                    ProductListItem(
                        product = product,
                        onEdit = {
                            // [FIXED] Use the correct 'product' variable
                            productToEdit = product
                            showDialog = true
                        },
                        onDelete = {
                            productToDelete = product
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        AddEditProductDialog(
            product = productToEdit,
            onDismiss = { showDialog = false },
            onConfirm = { name, price ->
                if (productToEdit == null) {
                    viewModel.addProduct(name, price)
                } else {
                    viewModel.updateProduct(productToEdit!!.copy(name = name, priceSatang = price))
                }
                showDialog = false
            }
        )
    }

    productToDelete?.let { product ->
        ConfirmDialog(
            title = "ลบสินค้า",
            message = "ต้องการลบสินค้า \"${product.name}\" ใช่หรือไม่?",
            confirmText = "ลบ",
            onConfirm = {
                viewModel.deleteProduct(product)
                productToDelete = null
            },
            onDismiss = { productToDelete = null }
        )
    }
}
