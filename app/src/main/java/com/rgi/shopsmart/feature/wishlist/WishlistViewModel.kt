package com.rgi.shopsmart.feature.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.domain.model.WishlistItem
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WishlistUiState(
    val items: List<WishlistItem> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val wishlistRepository: WishlistRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeWishlist()
    }

    private fun observeWishlist() {
        viewModelScope.launch {
            wishlistRepository.getWishlistItems().collect { items ->
                _uiState.update { it.copy(items = items, isLoading = false) }
            }
        }
    }

    fun removeItem(productId: Int) {
        viewModelScope.launch {
            wishlistRepository.removeFromWishlist(productId)
        }
    }

    fun moveToCart(item: WishlistItem) {
        viewModelScope.launch {
            cartRepository.addToCart(
                productId = item.productId,
                title = item.title,
                brand = item.brand,
                price = item.price,
                thumbnail = item.thumbnail
            )
            wishlistRepository.removeFromWishlist(item.productId)
        }
    }
}
