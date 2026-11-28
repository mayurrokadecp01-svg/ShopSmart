package com.rgi.shopsmart.core.network.api

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ProductApiTest {

    private lateinit var server: MockWebServer
    private lateinit var apiService: DummyJsonApiService

    @Before
    fun setUp() {
        server = MockWebServer().also { it.start() }
        apiService = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DummyJsonApiService::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `getProductsByCategory requests correct path and parses response`() = runBlocking {
        val mockJson = """
            {
                "products": [
                    {
                        "id": 121,
                        "title": "iPhone 5s",
                        "description": "Classic smartphone",
                        "category": "smartphones",
                        "price": 199.99,
                        "discountPercentage": 12.91,
                        "rating": 2.83,
                        "stock": 25,
                        "brand": "Apple",
                        "thumbnail": "https://cdn.dummyjson.com/thumb.webp",
                        "images": ["https://cdn.dummyjson.com/img1.webp"]
                    }
                ],
                "total": 1,
                "skip": 0,
                "limit": 5
            }
        """.trimIndent()

        server.enqueue(MockResponse().setResponseCode(200).setBody(mockJson))

        val response = apiService.getProductsByCategory("smartphones", limit = 5)

        val recordedRequest = server.takeRequest()
        assertEquals("GET", recordedRequest.method)
        assertEquals("/products/category/smartphones?limit=5", recordedRequest.path)

        assertEquals(1, response.products.size)
        val product = response.products[0]
        assertEquals(121, product.id)
        assertEquals("iPhone 5s", product.title)
        assertEquals("smartphones", product.category)
        assertEquals(199.99, product.price, 0.001)
        assertEquals("Apple", product.brand)
        assertEquals(1, response.total)
    }

    @Test
    fun `searchProducts requests query and limit parameters`() = runBlocking {
        val mockJson = """
            {
                "products": [
                    {
                        "id": 1,
                        "title": "iPhone 15",
                        "description": "Latest iPhone",
                        "category": "smartphones",
                        "price": 999.0,
                        "discountPercentage": 5.0,
                        "rating": 4.9,
                        "stock": 10,
                        "brand": "Apple",
                        "thumbnail": "https://cdn.dummyjson.com/thumb.webp"
                    }
                ],
                "total": 1,
                "skip": 0,
                "limit": 10
            }
        """.trimIndent()

        server.enqueue(MockResponse().setResponseCode(200).setBody(mockJson))

        val response = apiService.searchProducts("iPhone", limit = 10)

        val recordedRequest = server.takeRequest()
        assertEquals("GET", recordedRequest.method)
        assertEquals("/products/search?q=iPhone&limit=10", recordedRequest.path)

        assertEquals(1, response.products.size)
        assertEquals("iPhone 15", response.products[0].title)
    }

    @Test
    fun `getProductById returns single product details`() = runBlocking {
        val mockJson = """
            {
                "id": 10,
                "title": "MacBook Pro 14",
                "description": "Powerful laptop",
                "category": "laptops",
                "price": 1999.99,
                "discountPercentage": 10.0,
                "rating": 4.8,
                "stock": 15,
                "brand": "Apple",
                "thumbnail": "https://cdn.dummyjson.com/macbook.webp",
                "images": ["https://cdn.dummyjson.com/macbook1.webp"]
            }
        """.trimIndent()

        server.enqueue(MockResponse().setResponseCode(200).setBody(mockJson))

        val product = apiService.getProductById(10)

        val recordedRequest = server.takeRequest()
        assertEquals("GET", recordedRequest.method)
        assertEquals("/products/10", recordedRequest.path)

        assertEquals(10, product.id)
        assertEquals("MacBook Pro 14", product.title)
        assertEquals("laptops", product.category)
        assertEquals(1999.99, product.price, 0.001)
        assertNotNull(product.images)
        assertEquals(1, product.images?.size)
    }

    @Test
    fun `getProductById handles 404 not found error`() {
        server.enqueue(MockResponse().setResponseCode(404).setBody("""{"message":"Product with id '9999' not found"}"""))

        val result = runCatching {
            runBlocking { apiService.getProductById(9999) }
        }

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue(exception is HttpException)
        assertEquals(404, (exception as HttpException).code())
    }
}
