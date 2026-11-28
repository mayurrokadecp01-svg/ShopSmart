package com.rgi.shopsmart.core.data.repository

import com.rgi.shopsmart.core.database.dao.CartDao
import com.rgi.shopsmart.core.database.entity.CartEntity
import com.rgi.shopsmart.domain.model.CartItem
import com.rgi.shopsmart.domain.repository.CartRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {

    override fun getCartItems(): Flow<List<CartItem>> {
        return cartDao.getAllCartItems().map { list ->
            list.map { entity ->
                CartItem(
                    id = entity.id,
                    productId = entity.productId,
                    title = entity.title,
                    brand = entity.brand,
                    price = entity.price,
                    thumbnail = entity.thumbnail,
                    quantity = entity.quantity,
                    selectedVariant = entity.selectedVariant,
                    addedAt = entity.addedAt
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getCartItemCount(): Flow<Int> {
        return cartDao.getCartItemCountFlow().flowOn(Dispatchers.IO)
    }

    override suspend fun addToCart(
        productId: Int,
        title: String,
        brand: String,
        price: Double,
        thumbnail: String,
        quantity: Int,
        variant: String
    ) {
        withContext(Dispatchers.IO) {
            val existing = cartDao.getCartItemByProductId(productId)
            if (existing != null) {
                cartDao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
            } else {
                cartDao.insertCartItem(
                    CartEntity(
                        productId = productId,
                        title = title,
                        brand = brand,
                        price = price,
                        thumbnail = thumbnail,
                        quantity = quantity,
                        selectedVariant = variant
                    )
                )
            }
        }
    }

    override suspend fun updateQuantity(cartItemId: Long, quantity: Int) {
        withContext(Dispatchers.IO) {
            if (quantity <= 0) {
                cartDao.deleteCartItem(cartItemId)
            } else {
                cartDao.updateQuantity(cartItemId, quantity)
            }
        }
    }

    override suspend fun removeFromCart(cartItemId: Long) {
        withContext(Dispatchers.IO) {
            cartDao.deleteCartItem(cartItemId)
        }
    }

    override suspend fun clearCart() {
        withContext(Dispatchers.IO) {
            cartDao.clearCart()
        }
    }

    override suspend fun getCartCount(): Int = withContext(Dispatchers.IO) {
        cartDao.getCartItemCount()
    }
}
