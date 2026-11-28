package com.rgi.shopsmart.feature.cart

import com.rgi.shopsmart.domain.model.CartItem

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val voucherCode: String = "",
    val isVoucherApplied: Boolean = false,
    val voucherDiscount: Double = 0.0,
    val voucherError: String? = null,
    val isLoading: Boolean = true
) {
    val subtotal: Double
        get() = items.sumOf { it.totalPrice }

    val shippingFee: Double
        get() = if (items.isEmpty() || subtotal > 150.0) 0.0 else 15.0

    val total: Double
        get() = (subtotal - voucherDiscount + shippingFee).coerceAtLeast(0.0)
}
