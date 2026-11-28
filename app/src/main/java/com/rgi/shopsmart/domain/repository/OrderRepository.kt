package com.rgi.shopsmart.domain.repository

import com.rgi.shopsmart.domain.model.CartItem
import com.rgi.shopsmart.domain.model.Order
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun getAllOrders(): Flow<List<Order>>
    fun getOrderById(orderId: String): Flow<Order?>
    suspend fun placeOrder(
        cartItems: List<CartItem>,
        subtotal: Double,
        discountAmount: Double,
        shippingFee: Double,
        totalAmount: Double,
        shippingAddress: String
    ): Result<Order>
    suspend fun getOrderCount(): Int
}
