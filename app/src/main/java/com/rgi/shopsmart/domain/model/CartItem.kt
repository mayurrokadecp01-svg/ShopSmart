package com.rgi.shopsmart.domain.model

data class CartItem(
    val id: Long = 0,
    val productId: Int,
    val title: String,
    val brand: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int = 1,
    val selectedVariant: String = "Default",
    val addedAt: Long = System.currentTimeMillis()
) {
    val totalPrice: Double
        get() = price * quantity
}
