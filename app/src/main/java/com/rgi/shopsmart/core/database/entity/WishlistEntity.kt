package com.rgi.shopsmart.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wishlist_items",
    indices = [Index(value = ["productId"], unique = true)]
)
data class WishlistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Int,
    val title: String,
    val brand: String,
    val price: Double,
    val thumbnail: String,
    val addedAt: Long = System.currentTimeMillis()
)
