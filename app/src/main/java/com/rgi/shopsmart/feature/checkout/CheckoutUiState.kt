package com.rgi.shopsmart.feature.checkout

import com.rgi.shopsmart.core.designsystem.component.CheckoutStep
import com.rgi.shopsmart.domain.model.CartItem

data class CheckoutUiState(
    val currentStep: CheckoutStep = CheckoutStep.SHIPPING,
    val fullName: String = "Demo Shopper",
    val addressLine: String = "123 Market Street, Apt 4B",
    val city: String = "San Francisco",
    val postalCode: String = "94103",
    val cardNumber: String = "•••• •••• •••• 4242",
    val cardExpiry: String = "12/28",
    val paymentLabel: String = "Demo Payment • Test Mode",
    val cartItems: List<CartItem> = emptyList(),
    val isPlacingOrder: Boolean = false,
    val error: String? = null
) {
    val subtotal: Double
        get() = cartItems.sumOf { it.totalPrice }

    val shippingFee: Double
        get() = if (cartItems.isEmpty() || subtotal > 150.0) 0.0 else 15.0

    val totalAmount: Double
        get() = subtotal + shippingFee

    val formattedAddress: String
        get() = "$fullName, $addressLine, $city $postalCode"
}
