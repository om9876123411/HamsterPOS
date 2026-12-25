package com.example.hamsterpos.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hamsterpos.data.model.Product
import com.example.hamsterpos.domain.repository.ProductRepository
import com.example.hamsterpos.ui.LoadState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductManagementViewModel(private val productRepository: ProductRepository) : ViewModel() {

    val allProducts: StateFlow<LoadState<List<Product>>> = productRepository.getAllProducts()
        .map<List<Product>, LoadState<List<Product>>> { LoadState.Ready(it) }
        .catch { emit(LoadState.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LoadState.Loading
        )

    fun addProduct(name: String, priceSatang: Long) {
        viewModelScope.launch {
            productRepository.insertProduct(Product(name = name, priceSatang = priceSatang))
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            productRepository.updateProduct(product)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            productRepository.deleteProduct(product)
        }
    }
}