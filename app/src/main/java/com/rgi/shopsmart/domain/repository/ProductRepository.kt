package com.rgi.shopsmart.domain.repository

import com.rgi.shopsmart.core.common.Resource
import com.rgi.shopsmart.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllProducts(): Flow<List<Product>>
    fun getProductById(productId: Int): Flow<Product?>
    fun getProductsByCategory(category: String): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    fun getFeaturedProducts(): Flow<List<Product>>
    suspend fun refreshProducts(): Resource<Unit>
    suspend fun getProductCount(): Int
    suspend fun clearAndReseed(): Resource<Unit>
}
