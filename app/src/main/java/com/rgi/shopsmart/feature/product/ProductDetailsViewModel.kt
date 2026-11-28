package com.rgi.shopsmart.feature.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.domain.model.Product
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.ProductRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductDetailsUiState(
    val product: Product? = null,
    val selectedQuantity: Int = 1,
    val selectedVariant: String = "Standard",
    val isLoading: Boolean = true
)

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    private val productId: Int = savedStateHandle.get<String>("productId")?.toIntOrNull() ?: 1

    private val _uiState = MutableStateFlow(ProductDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            productRepository.getProductById(productId).collect { product ->
                _uiState.update {
                    it.copy(
                        product = product,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onQuantityChanged(quantity: Int) {
        if (quantity in 1..99) {
            _uiState.update { it.copy(selectedQuantity = quantity) }
        }
    }

    fun onVariantSelected(variant: String) {
        _uiState.update { it.copy(selectedVariant = variant) }
    }

    fun toggleWishlist() {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            wishlistRepository.toggleWishlist(
                productId = product.id,
                title = product.title,
                brand = product.brand,
                price = product.price,
                thumbnail = product.thumbnail
            )
        }
    }

    fun addToCart(onSuccess: () -> Unit) {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            cartRepository.addToCart(
                productId = product.id,
                title = product.title,
                brand = product.brand,
                price = product.price,
                thumbnail = product.thumbnail,
                quantity = _uiState.value.selectedQuantity,
                variant = _uiState.value.selectedVariant
            )
            onSuccess()
        }
    }
}
