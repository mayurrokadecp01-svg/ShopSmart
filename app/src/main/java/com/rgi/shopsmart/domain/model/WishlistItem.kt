package com.rgi.shopsmart.domain.model

data class WishlistItem(
    val id: Long = 0,
    val productId: Int,
    val title: String,
    val brand: String,
    val price: Double,
    val thumbnail: String,
    val addedAt: Long = System.currentTimeMillis()
)
