package com.rgi.shopsmart.core.data.repository

import android.content.Context
import com.google.gson.Gson
import com.rgi.shopsmart.core.common.Resource
import com.rgi.shopsmart.core.data.seed.SeedDataLoader
import com.rgi.shopsmart.core.database.dao.ProductDao
import com.rgi.shopsmart.core.database.dao.WishlistDao
import com.rgi.shopsmart.core.database.entity.ProductEntity
import com.rgi.shopsmart.core.database.entity.WishlistEntity
import com.rgi.shopsmart.core.network.api.DummyJsonApiService
import com.rgi.shopsmart.core.network.model.AuthLoginRequestDto
import com.rgi.shopsmart.core.network.model.AuthUserDto
import com.rgi.shopsmart.core.network.model.DummyProductDto
import com.rgi.shopsmart.core.network.model.DummyProductsResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ProductRepositoryImplTest {

    private lateinit var fakeProductDao: FakeProductDao
    private lateinit var fakeWishlistDao: FakeWishlistDao
    private lateinit var fakeApiService: FakeDummyJsonApiService
    private lateinit var seedDataLoader: SeedDataLoader
    private lateinit var repository: ProductRepositoryImpl

    @Before
    fun setUp() {
        fakeProductDao = FakeProductDao()
        fakeWishlistDao = FakeWishlistDao()
        fakeApiService = FakeDummyJsonApiService()

        val dummyContext = object : android.content.ContextWrapper(null) {}

        seedDataLoader = SeedDataLoader(dummyContext, fakeProductDao, Gson())
        repository = ProductRepositoryImpl(
            productDao = fakeProductDao,
            wishlistDao = fakeWishlistDao,
            apiService = fakeApiService,
            seedDataLoader = seedDataLoader
        )
    }

    @Test
    fun `scenario 1 - all category API requests succeed returns Resource Success and upserts all`() = runBlocking {
        fakeApiService.categoryBehavior = { category ->
            DummyProductsResponseDto(
                products = listOf(
                    DummyProductDto(
                        id = category.hashCode(),
                        title = "Item in $category",
                        description = "Desc",
                        category = category,
                        price = 49.99,
                        thumbnail = "https://thumb.png"
                    )
                ),
                total = 1,
                skip = 0,
                limit = 5
            )
        }

        val result = repository.refreshProducts()

        assertTrue("Expected Resource.Success, got $result", result is Resource.Success)
        assertEquals(1, fakeProductDao.upsertedBatches.size)
        // Supported categories has 6 categories, so 6 products upserted
        assertEquals(6, fakeProductDao.items.size)
    }

    @Test
    fun `scenario 2 - all category API requests fail returns Resource Error and skips upsert`() = runBlocking {
        fakeApiService.categoryBehavior = { _ ->
            throw IOException("Network connection unreachable")
        }

        val result = repository.refreshProducts()

        assertTrue("Expected Resource.Error, got $result", result is Resource.Error)
        assertEquals("Failed to refresh products from network", (result as Resource.Error).message)
        assertEquals(0, fakeProductDao.upsertedBatches.size)
        assertEquals(0, fakeProductDao.items.size)
    }

    @Test
    fun `scenario 3 - partial category API failure returns Resource Success and upserts successful items`() = runBlocking {
        fakeApiService.categoryBehavior = { category ->
            if (category == "laptops" || category == "furniture") {
                throw IOException("Server 500 error for $category")
            } else {
                DummyProductsResponseDto(
                    products = listOf(
                        DummyProductDto(
                            id = category.hashCode(),
                            title = "Valid $category",
                            description = "Desc",
                            category = category,
                            price = 29.99,
                            thumbnail = "https://thumb.png"
                        )
                    ),
                    total = 1,
                    skip = 0,
                    limit = 5
                )
            }
        }

        val result = repository.refreshProducts()

        assertTrue("Expected Resource.Success for partial success, got $result", result is Resource.Success)
        assertEquals(1, fakeProductDao.upsertedBatches.size)
        // 6 categories minus 2 failed = 4 items
        assertEquals(4, fakeProductDao.items.size)
    }

    @Test
    fun `scenario 4 - local Room catalogue remains usable when network fails`() = runBlocking {
        // Pre-populate Room DAO with existing cached products
        fakeProductDao.items.add(
            ProductEntity(
                id = 999,
                title = "Cached Offline Smartphone",
                description = "Locally available offline item",
                category = "smartphones",
                price = 399.99,
                rating = 4.8
            )
        )

        // Simulate complete network failure
        fakeApiService.categoryBehavior = { throw IOException("Device in Airplane mode") }

        val refreshResult = repository.refreshProducts()
        assertTrue(refreshResult is Resource.Error)

        // Read products from local catalogue Flow
        val localProducts = repository.getAllProducts().first()
        assertEquals(1, localProducts.size)
        val product = localProducts[0]
        assertEquals(999, product.id)
        assertEquals("Cached Offline Smartphone", product.title)
        assertEquals(399.99, product.price, 0.001)
    }

    @Test
    fun `scenario 5 - repository returns correct Resource result and preserves data integrity`() = runBlocking {
        // Test single product observation with wishlist state
        fakeProductDao.items.add(
            ProductEntity(
                id = 55,
                title = "Watch",
                description = "Watch desc",
                category = "mens-watches",
                price = 150.0
            )
        )

        val product = repository.getProductById(55).first()
        assertNotNull(product)
        assertEquals(55, product?.id)
        assertEquals(false, product?.isWishlisted)
    }
}

// ---------------- Test Doubles ----------------

class FakeProductDao : ProductDao {
    val items = mutableListOf<ProductEntity>()
    val upsertedBatches = mutableListOf<List<ProductEntity>>()

    override fun getAllProducts(): Flow<List<ProductEntity>> = flowOf(items)
    override fun getProductById(productId: Int): Flow<ProductEntity?> = flowOf(items.find { it.id == productId })
    override fun getProductsByCategory(category: String): Flow<List<ProductEntity>> =
        flowOf(items.filter { it.category == category })
    override fun searchProducts(query: String): Flow<List<ProductEntity>> =
        flowOf(items.filter { it.title.contains(query, ignoreCase = true) })
    override fun getFeaturedProducts(): Flow<List<ProductEntity>> =
        flowOf(items.filter { it.rating >= 4.7 })
    override suspend fun getProductCount(): Int = if (items.isNotEmpty()) items.size else 1
    override suspend fun upsertAll(products: List<ProductEntity>): List<Long> {
        upsertedBatches.add(products)
        items.addAll(products)
        return products.map { it.id.toLong() }
    }
    override suspend fun deleteAll(): Int {
        val size = items.size
        items.clear()
        return size
    }
}

class FakeWishlistDao : WishlistDao {
    override fun getAllWishlistItems(): Flow<List<WishlistEntity>> = flowOf(emptyList())
    override fun getWishlistItemCountFlow(): Flow<Int> = flowOf(0)
    override suspend fun getWishlistItemCount(): Int = 0
    override fun isProductWishlisted(productId: Int): Flow<Boolean> = flowOf(false)
    override suspend fun isWishlisted(productId: Int): Boolean = false
    override suspend fun insertWishlistItem(item: WishlistEntity): Long = 1L
    override suspend fun deleteByProductId(productId: Int): Int = 0
    override suspend fun clearWishlist(): Int = 0
}

class FakeDummyJsonApiService : DummyJsonApiService {
    var categoryBehavior: (category: String) -> DummyProductsResponseDto = { cat ->
        DummyProductsResponseDto(
            products = listOf(
                DummyProductDto(
                    id = cat.hashCode(),
                    title = "Product for $cat",
                    description = "Description",
                    category = cat,
                    price = 99.99,
                    thumbnail = "thumb.png"
                )
            ),
            total = 1,
            skip = 0,
            limit = 5
        )
    }

    override suspend fun login(request: AuthLoginRequestDto): Response<AuthUserDto> {
        throw UnsupportedOperationException()
    }

    override suspend fun getProductsByCategory(category: String, limit: Int): DummyProductsResponseDto {
        return categoryBehavior(category)
    }

    override suspend fun searchProducts(query: String, limit: Int): DummyProductsResponseDto {
        return DummyProductsResponseDto(emptyList(), 0, 0, limit)
    }

    override suspend fun getProductById(id: Int): DummyProductDto {
        throw UnsupportedOperationException()
    }
}
