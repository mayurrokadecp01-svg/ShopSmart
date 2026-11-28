package com.rgi.shopsmart.di

import com.rgi.shopsmart.core.data.repository.CartRepositoryImpl
import com.rgi.shopsmart.core.data.repository.AuthRepositoryImpl
import com.rgi.shopsmart.core.data.repository.OrderRepositoryImpl
import com.rgi.shopsmart.core.data.repository.ProductRepositoryImpl
import com.rgi.shopsmart.core.data.repository.WishlistRepositoryImpl
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.AuthRepository
import com.rgi.shopsmart.domain.repository.OrderRepository
import com.rgi.shopsmart.domain.repository.ProductRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        impl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        impl: CartRepositoryImpl
    ): CartRepository

    @Binds
    @Singleton
    abstract fun bindWishlistRepository(
        impl: WishlistRepositoryImpl
    ): WishlistRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        impl: OrderRepositoryImpl
    ): OrderRepository
}
