package com.rgi.shopsmart.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.domain.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeCart()
    }

    private fun observeCart() {
        viewModelScope.launch {
            cartRepository.getCartItems().collect { items ->
                _uiState.update { it.copy(items = items, isLoading = false) }
            }
        }
    }

    fun onQuantityChanged(cartItemId: Long, newQuantity: Int) {
        viewModelScope.launch {
            cartRepository.updateQuantity(cartItemId, newQuantity)
        }
    }

    fun onRemoveItem(cartItemId: Long) {
        viewModelScope.launch {
            cartRepository.removeFromCart(cartItemId)
        }
    }

    fun onVoucherCodeChanged(code: String) {
        _uiState.update { it.copy(voucherCode = code, voucherError = null) }
    }

    fun applyVoucher() {
        val code = _uiState.value.voucherCode.trim().uppercase()
        if (code == "SPRING25") {
            _uiState.update {
                it.copy(
                    isVoucherApplied = true,
                    voucherDiscount = 35.0,
                    voucherError = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isVoucherApplied = false,
                    voucherDiscount = 0.0,
                    voucherError = "Invalid voucher code. Try 'SPRING25'"
                )
            }
        }
    }

    fun removeVoucher() {
        _uiState.update {
            it.copy(
                voucherCode = "",
                isVoucherApplied = false,
                voucherDiscount = 0.0,
                voucherError = null
            )
        }
    }
}
