package com.rgi.shopsmart.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.core.common.Resource
import com.rgi.shopsmart.core.network.interceptor.OfflineSimulationInterceptor
import com.rgi.shopsmart.domain.model.Product
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.ProductRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

val canonicalCategories = listOf(
    HomeCategory("Laptops", "laptops", "https://cdn.dummyjson.com/products/images/laptops/Apple%20MacBook%20Pro%2014%20Inch%20Space%20Grey/thumbnail.png"),
    HomeCategory("Smartphones", "smartphones", "https://cdn.dummyjson.com/products/images/smartphones/iPhone%2013%20Pro/thumbnail.png"),
    HomeCategory("Watches", "mens-watches", "https://cdn.dummyjson.com/products/images/mens-watches/Rolex%20Submariner%20Watch/thumbnail.png"),
    HomeCategory("Fashion", "mens-shirts", "https://cdn.dummyjson.com/products/images/mens-shirts/Blue%20&%20Black%20Check%20Shirt/thumbnail.png"),
    HomeCategory("Furniture", "furniture", "https://cdn.dummyjson.com/products/images/furniture/Annibale%20Colombo%20Bed/thumbnail.png"),
    HomeCategory("Beauty", "beauty", "https://cdn.dummyjson.com/products/images/beauty/Essence%20Mascara%20Lash%20Princess/thumbnail.png")
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository,
    private val offlineSimulationInterceptor: OfflineSimulationInterceptor
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(categories = canonicalCategories))
    val uiState = _uiState.asStateFlow()

    init {
        observeProducts()
        refreshData()
    }

    private fun observeProducts() {
        viewModelScope.launch {
            productRepository.getAllProducts().collect { allProducts ->
                val featured = allProducts.filter { it.rating >= 4.7 }.take(6)
                val popular = allProducts.sortedByDescending { it.discountPercentage }.take(8)

                _uiState.update { current ->
                    current.copy(
                        featuredProducts = if (featured.isNotEmpty()) featured else allProducts.take(4),
                        popularProducts = if (popular.isNotEmpty()) popular else allProducts.drop(4).take(6),
                        isSynced = !offlineSimulationInterceptor.isOfflineSimulated()
                    )
                }
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = productRepository.refreshProducts()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSynced = result is Resource.Success && !offlineSimulationInterceptor.isOfflineSimulated(),
                    errorMessage = if (result is Resource.Error) result.message else null
                )
            }
        }
    }

    fun onAddToCart(product: Product) {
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

    fun onToggleWishlist(product: Product) {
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
