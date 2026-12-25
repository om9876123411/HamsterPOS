package com.example.hamsterpos.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hamsterpos.R
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.ui.AppViewModelProvider
import com.example.hamsterpos.ui.LoadState
import com.example.hamsterpos.ui.components.ConfirmDialog
import com.example.hamsterpos.ui.components.EmptyStateView
import com.example.hamsterpos.ui.components.ErrorStateView
import com.example.hamsterpos.ui.components.LoadingStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductManagementScreen(
    navController: androidx.navigation.NavController,
    viewModel: ProductManagementViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val productsState by viewModel.allProducts.collectAsState()
    val products = (productsState as? LoadState.Ready)?.data.orEmpty()
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var editingProductId by rememberSaveable { mutableStateOf<Int?>(null) }
    val productToEdit = editingProductId?.let { id -> products.find { it.id == id } }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.products_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingProductId = null // Ensure we're adding a new product
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, stringResource(R.string.products_add_cd))
            }
        }
    ) { paddingValues ->
        when (val state = productsState) {
            LoadState.Loading -> LoadingStateView(Modifier.padding(paddingValues))
            LoadState.Error -> ErrorStateView(Modifier.padding(paddingValues))
            is LoadState.Ready -> if (state.data.isEmpty()) {
                EmptyStateView(
                    message = stringResource(R.string.products_empty),
                    modifier = Modifier.padding(paddingValues)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 8.dp)
                ) {
                    items(state.data, key = { it.id }) { product ->
                        ProductListItem(
                            product = product,
                            onEdit = {
                                // [FIXED] Use the correct 'product' variable
                                editingProductId = product.id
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
    }

    if (showDialog && (editingProductId == null || productToEdit != null)) {
        AddEditProductDialog(
            product = productToEdit,
            onDismiss = {
                showDialog = false
                editingProductId = null
            },
            onConfirm = { name, price ->
                if (productToEdit == null) {
                    viewModel.addProduct(name, price)
                } else {
                    viewModel.updateProduct(productToEdit.copy(name = name, priceSatang = price))
                }
                showDialog = false
                editingProductId = null
            }
        )
    }

    productToDelete?.let { product ->
        ConfirmDialog(
            title = stringResource(R.string.products_delete_title),
            message = stringResource(R.string.products_delete_message, product.name),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = {
                viewModel.deleteProduct(product)
                productToDelete = null
            },
            onDismiss = { productToDelete = null }
        )
    }
}
