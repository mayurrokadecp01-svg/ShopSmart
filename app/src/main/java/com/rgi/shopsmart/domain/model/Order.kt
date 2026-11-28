package com.rgi.shopsmart.domain.model

data class OrderItem(
    val productId: Int,
    val title: String,
    val price: Double,
    val quantity: Int,
    val thumbnail: String
)

data class Order(
    val orderId: String,
    val placedAt: Long = System.currentTimeMillis(),
    val totalAmount: Double,
    val subtotal: Double,
    val discountAmount: Double = 0.0,
    val shippingFee: Double = 0.0,
    val items: List<OrderItem>,
    val paymentLabel: String = "Demo Payment • Test Mode",
    val shippingAddress: String,
    val status: String = "Confirmed"
)
