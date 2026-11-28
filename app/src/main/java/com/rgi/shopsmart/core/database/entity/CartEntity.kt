package com.rgi.shopsmart.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Int,
    val title: String,
    val brand: String,
    val price: Double,
    val thumbnail: String,
    val quantity: Int,
    val selectedVariant: String = "Default",
    val addedAt: Long = System.currentTimeMillis()
)
