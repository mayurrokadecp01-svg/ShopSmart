package com.rgi.shopsmart.core.data.repository

import androidx.room.withTransaction
import com.rgi.shopsmart.core.database.ShopSmartDatabase
import com.rgi.shopsmart.core.database.dao.CartDao
import com.rgi.shopsmart.core.database.dao.OrderDao
import com.rgi.shopsmart.core.database.entity.OrderEntity
import com.rgi.shopsmart.domain.model.CartItem
import com.rgi.shopsmart.domain.model.Order
import com.rgi.shopsmart.domain.model.OrderItem
import com.rgi.shopsmart.domain.repository.OrderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val database: ShopSmartDatabase,
    private val orderDao: OrderDao,
    private val cartDao: CartDao
) : OrderRepository {

    override fun getAllOrders(): Flow<List<Order>> {
        return orderDao.getAllOrders().map { list ->
            list.map { it.toDomain() }
        }.flowOn(Dispatchers.IO)
    }

    override fun getOrderById(orderId: String): Flow<Order?> {
        return orderDao.getOrderById(orderId).map { it?.toDomain() }.flowOn(Dispatchers.IO)
    }

    override suspend fun placeOrder(
        cartItems: List<CartItem>,
        subtotal: Double,
        discountAmount: Double,
        shippingFee: Double,
        totalAmount: Double,
        shippingAddress: String
    ): Result<Order> = withContext(Dispatchers.IO) {
        try {
            if (cartItems.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Cannot place an order with an empty cart"))
            }

            val randomSuffix = (1000..9999).random()
            val orderNumber = String.format(Locale.US, "#SM-%06d-DB", System.currentTimeMillis() % 1000000)

            val orderItems = cartItems.map {
                OrderItem(
                    productId = it.productId,
                    title = it.title,
                    price = it.price,
                    quantity = it.quantity,
                    thumbnail = it.thumbnail
                )
            }

            val orderEntity = OrderEntity(
                orderId = orderNumber,
                placedAt = System.currentTimeMillis(),
                totalAmount = totalAmount,
                subtotal = subtotal,
                discountAmount = discountAmount,
                shippingFee = shippingFee,
                items = orderItems,
                paymentLabel = "Demo Payment • Test Mode",
                shippingAddress = shippingAddress,
                status = "Confirmed"
            )

            database.withTransaction {
                orderDao.insertOrder(orderEntity)
                cartDao.clearCart()
            }

            Result.success(orderEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getOrderCount(): Int = withContext(Dispatchers.IO) {
        orderDao.getOrderCount()
    }

    private fun OrderEntity.toDomain(): Order {
        return Order(
            orderId = orderId,
            placedAt = placedAt,
            totalAmount = totalAmount,
            subtotal = subtotal,
            discountAmount = discountAmount,
            shippingFee = shippingFee,
            items = items,
            paymentLabel = paymentLabel,
            shippingAddress = shippingAddress,
            status = status
        )
    }
}
