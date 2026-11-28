package com.rgi.shopsmart.domain.repository

import com.rgi.shopsmart.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getCartItems(): Flow<List<CartItem>>
    fun getCartItemCount(): Flow<Int>
    suspend fun addToCart(
        productId: Int,
        title: String,
        brand: String,
        price: Double,
        thumbnail: String,
        quantity: Int = 1,
        variant: String = "Default"
    )
    suspend fun updateQuantity(cartItemId: Long, quantity: Int)
    suspend fun removeFromCart(cartItemId: Long)
    suspend fun clearCart()
    suspend fun getCartCount(): Int
}
