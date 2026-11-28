package com.rgi.shopsmart.core.data.repository

import com.rgi.shopsmart.core.common.Resource
import com.rgi.shopsmart.core.data.seed.SeedDataLoader
import com.rgi.shopsmart.core.database.dao.ProductDao
import com.rgi.shopsmart.core.database.dao.WishlistDao
import com.rgi.shopsmart.core.database.entity.ProductEntity
import com.rgi.shopsmart.core.network.api.DummyJsonApiService
import com.rgi.shopsmart.domain.model.Product
import com.rgi.shopsmart.domain.repository.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val wishlistDao: WishlistDao,
    private val apiService: DummyJsonApiService,
    private val seedDataLoader: SeedDataLoader
) : ProductRepository {

    private val supportedCategories = listOf(
        "laptops",
        "smartphones",
        "mens-watches",
        "mens-shirts",
        "furniture",
        "beauty"
    )

    override fun getAllProducts(): Flow<List<Product>> {
        return combine(
            productDao.getAllProducts(),
            wishlistDao.getAllWishlistItems()
        ) { entities, wishlistItems ->
            val wishlistedIds = wishlistItems.map { it.productId }.toSet()
            entities.map { it.toDomain(isWishlisted = it.id in wishlistedIds) }
        }.flowOn(Dispatchers.IO)
    }

    override fun getProductById(productId: Int): Flow<Product?> {
        return combine(
            productDao.getProductById(productId),
            wishlistDao.isProductWishlisted(productId)
        ) { entity, isWishlisted ->
            entity?.toDomain(isWishlisted = isWishlisted)
        }.flowOn(Dispatchers.IO)
    }

    override fun getProductsByCategory(category: String): Flow<List<Product>> {
        return combine(
            productDao.getProductsByCategory(category),
            wishlistDao.getAllWishlistItems()
        ) { entities, wishlistItems ->
            val wishlistedIds = wishlistItems.map { it.productId }.toSet()
            entities.map { it.toDomain(isWishlisted = it.id in wishlistedIds) }
        }.flowOn(Dispatchers.IO)
    }

    override fun searchProducts(query: String): Flow<List<Product>> {
        return combine(
            productDao.searchProducts(query),
            wishlistDao.getAllWishlistItems()
        ) { entities, wishlistItems ->
            val wishlistedIds = wishlistItems.map { it.productId }.toSet()
            entities.map { it.toDomain(isWishlisted = it.id in wishlistedIds) }
        }.flowOn(Dispatchers.IO)
    }

    override fun getFeaturedProducts(): Flow<List<Product>> {
        return combine(
            productDao.getFeaturedProducts(),
            wishlistDao.getAllWishlistItems()
        ) { entities, wishlistItems ->
            val wishlistedIds = wishlistItems.map { it.productId }.toSet()
            entities.map { it.toDomain(isWishlisted = it.id in wishlistedIds) }
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun refreshProducts(): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            seedDataLoader.seedIfNeeded()
            val remoteEntities = mutableListOf<ProductEntity>()
            for (category in supportedCategories) {
                try {
                    val response = apiService.getProductsByCategory(category = category, limit = 5)
                    val entities = response.products.map { dto ->
                        ProductEntity(
                            id = dto.id,
                            title = dto.title,
                            description = dto.description,
                            category = dto.category,
                            price = dto.price,
                            discountPercentage = dto.discountPercentage,
                            rating = dto.rating,
                            stock = dto.stock,
                            brand = dto.brand ?: "Generic",
                            thumbnail = dto.thumbnail,
                            images = dto.images ?: listOf(dto.thumbnail)
                        )
                    }
                    remoteEntities.addAll(entities)
                } catch (catError: Exception) {
                    // If a specific category network call fails, proceed with the others
                }
            }

            if (remoteEntities.isNotEmpty()) {
                productDao.upsertAll(remoteEntities)
                Resource.Success(Unit)
            } else {
                Resource.Error("Failed to refresh products from network")
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to refresh products", e)
        }
    }

    override suspend fun getProductCount(): Int = withContext(Dispatchers.IO) {
        seedDataLoader.seedIfNeeded()
        productDao.getProductCount()
    }

    override suspend fun clearAndReseed(): Resource<Unit> = withContext(Dispatchers.IO) {
        try {
            productDao.deleteAll()
            seedDataLoader.forceSeed()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to reset catalogue data", e)
        }
    }

    private fun ProductEntity.toDomain(isWishlisted: Boolean): Product {
        return Product(
            id = id,
            title = title,
            description = description,
            category = category,
            price = price,
            discountPercentage = discountPercentage,
            rating = rating,
            stock = stock,
            brand = brand,
            thumbnail = thumbnail,
            images = images,
            isWishlisted = isWishlisted
        )
    }
}
