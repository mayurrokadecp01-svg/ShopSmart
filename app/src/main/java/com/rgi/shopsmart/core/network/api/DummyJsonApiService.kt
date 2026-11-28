package com.rgi.shopsmart.core.network.api

import com.rgi.shopsmart.core.network.model.DummyProductDto
import com.rgi.shopsmart.core.network.model.DummyProductsResponseDto
import com.rgi.shopsmart.core.network.model.AuthLoginRequestDto
import com.rgi.shopsmart.core.network.model.AuthUserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DummyJsonApiService {
    @retrofit2.http.POST("auth/login")
    suspend fun login(@Body request: AuthLoginRequestDto): Response<AuthUserDto>
    @GET("products/category/{category}")
    suspend fun getProductsByCategory(
        @Path("category") category: String,
        @Query("limit") limit: Int = 5
    ): DummyProductsResponseDto

    @GET("products/search")
    suspend fun searchProducts(
        @Query("q") query: String,
        @Query("limit") limit: Int = 10
    ): DummyProductsResponseDto

    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") id: Int
    ): DummyProductDto
}
