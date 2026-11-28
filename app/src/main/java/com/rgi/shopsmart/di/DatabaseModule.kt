package com.rgi.shopsmart.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.rgi.shopsmart.core.database.ShopSmartDatabase
import com.rgi.shopsmart.core.database.dao.CartDao
import com.rgi.shopsmart.core.database.dao.OrderDao
import com.rgi.shopsmart.core.database.dao.ProductDao
import com.rgi.shopsmart.core.database.dao.WishlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideShopSmartDatabase(
        @ApplicationContext context: Context
    ): ShopSmartDatabase {
        return Room.databaseBuilder(
            context,
            ShopSmartDatabase::class.java,
            "shopsmart_database.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideProductDao(database: ShopSmartDatabase): ProductDao = database.productDao()

    @Provides
    fun provideCartDao(database: ShopSmartDatabase): CartDao = database.cartDao()

    @Provides
    fun provideWishlistDao(database: ShopSmartDatabase): WishlistDao = database.wishlistDao()

    @Provides
    fun provideOrderDao(database: ShopSmartDatabase): OrderDao = database.orderDao()
}
