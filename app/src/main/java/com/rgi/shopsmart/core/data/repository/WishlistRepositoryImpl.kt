package com.rgi.shopsmart.core.data.repository

import com.rgi.shopsmart.core.database.dao.WishlistDao
import com.rgi.shopsmart.core.database.entity.WishlistEntity
import com.rgi.shopsmart.domain.model.WishlistItem
import com.rgi.shopsmart.domain.repository.WishlistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishlistRepositoryImpl @Inject constructor(
    private val wishlistDao: WishlistDao
) : WishlistRepository {

    override fun getWishlistItems(): Flow<List<WishlistItem>> {
        return wishlistDao.getAllWishlistItems().map { list ->
            list.map { entity ->
                WishlistItem(
                    id = entity.id,
                    productId = entity.productId,
                    title = entity.title,
                    brand = entity.brand,
                    price = entity.price,
                    thumbnail = entity.thumbnail,
                    addedAt = entity.addedAt
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    override fun getWishlistItemCount(): Flow<Int> {
        return wishlistDao.getWishlistItemCountFlow().flowOn(Dispatchers.IO)
    }

    override fun isProductWishlisted(productId: Int): Flow<Boolean> {
        return wishlistDao.isProductWishlisted(productId).flowOn(Dispatchers.IO)
    }

    override suspend fun toggleWishlist(
        productId: Int,
        title: String,
        brand: String,
        price: Double,
        thumbnail: String
    ): Boolean = withContext(Dispatchers.IO) {
        val isWishlisted = wishlistDao.isWishlisted(productId)
        if (isWishlisted) {
            wishlistDao.deleteByProductId(productId)
            false
        } else {
            wishlistDao.insertWishlistItem(
                WishlistEntity(
                    productId = productId,
                    title = title,
                    brand = brand,
                    price = price,
                    thumbnail = thumbnail
                )
            )
            true
        }
    }

    override suspend fun removeFromWishlist(productId: Int) {
        withContext(Dispatchers.IO) {
            wishlistDao.deleteByProductId(productId)
        }
    }

    override suspend fun clearWishlist() {
        withContext(Dispatchers.IO) {
            wishlistDao.clearWishlist()
        }
    }

    override suspend fun getWishlistCount(): Int = withContext(Dispatchers.IO) {
        wishlistDao.getWishlistItemCount()
    }
}
