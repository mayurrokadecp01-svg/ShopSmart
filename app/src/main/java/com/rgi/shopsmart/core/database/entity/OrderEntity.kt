package com.rgi.shopsmart.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rgi.shopsmart.domain.model.OrderItem

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey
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
