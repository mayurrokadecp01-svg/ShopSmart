package com.rgi.shopsmart.domain.repository

import com.rgi.shopsmart.domain.model.WishlistItem
import kotlinx.coroutines.flow.Flow

interface WishlistRepository {
    fun getWishlistItems(): Flow<List<WishlistItem>>
    fun getWishlistItemCount(): Flow<Int>
    fun isProductWishlisted(productId: Int): Flow<Boolean>
    suspend fun toggleWishlist(
        productId: Int,
        title: String,
        brand: String,
        price: Double,
        thumbnail: String
    ): Boolean
    suspend fun removeFromWishlist(productId: Int)
    suspend fun clearWishlist()
    suspend fun getWishlistCount(): Int
}
