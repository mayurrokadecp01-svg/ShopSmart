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

enum class ProductSortOption(val label: String) {
    DEFAULT("All"),
    PRICE_LOW_TO_HIGH("Price: Low to High"),
    PRICE_HIGH_TO_LOW("Price: High to Low"),
    RATING("Highest Rated")
}

data class ProductListingUiState(
    val categoryName: String = "",
    val categorySlug: String = "",
    val products: List<Product> = emptyList(),
    val selectedSort: ProductSortOption = ProductSortOption.DEFAULT,
    val isLoading: Boolean = false
)

@HiltViewModel
class ProductListingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    private val categoryName: String = savedStateHandle.get<String>("categoryName") ?: "Products"
    private val categorySlug: String = savedStateHandle.get<String>("categorySlug") ?: ""

    private val _uiState = MutableStateFlow(
        ProductListingUiState(categoryName = categoryName, categorySlug = categorySlug)
    )
    val uiState = _uiState.asStateFlow()

    private var rawProducts: List<Product> = emptyList()

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val flow = if (categorySlug.isNotBlank()) {
                productRepository.getProductsByCategory(categorySlug)
            } else {
                productRepository.getAllProducts()
            }

            flow.collect { list ->
                rawProducts = list
                applySort(_uiState.value.selectedSort)
            }
        }
    }

    fun onSortSelected(sort: ProductSortOption) {
        _uiState.update { it.copy(selectedSort = sort) }
        applySort(sort)
    }

    private fun applySort(sort: ProductSortOption) {
        val sorted = when (sort) {
            ProductSortOption.DEFAULT -> rawProducts
            ProductSortOption.PRICE_LOW_TO_HIGH -> rawProducts.sortedBy { it.price }
            ProductSortOption.PRICE_HIGH_TO_LOW -> rawProducts.sortedByDescending { it.price }
            ProductSortOption.RATING -> rawProducts.sortedByDescending { it.rating }
        }
        _uiState.update { it.copy(products = sorted, isLoading = false) }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            cartRepository.addToCart(
                productId = product.id,
                title = product.title,
                brand = product.brand,
                price = product.price,
                thumbnail = product.thumbnail
            )
        }
    }

    fun toggleWishlist(product: Product) {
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
}
