package com.rgi.shopsmart.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.rgi.shopsmart.core.database.converter.Converters
import com.rgi.shopsmart.core.database.dao.CartDao
import com.rgi.shopsmart.core.database.dao.OrderDao
import com.rgi.shopsmart.core.database.dao.ProductDao
import com.rgi.shopsmart.core.database.dao.WishlistDao
import com.rgi.shopsmart.core.database.entity.CartEntity
import com.rgi.shopsmart.core.database.entity.OrderEntity
import com.rgi.shopsmart.core.database.entity.ProductEntity
import com.rgi.shopsmart.core.database.entity.WishlistEntity

@Database(
    entities = [
        ProductEntity::class,
        CartEntity::class,
        WishlistEntity::class,
        OrderEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ShopSmartDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun orderDao(): OrderDao
}
