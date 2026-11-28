package com.rgi.shopsmart.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val brand: String = "",
    val thumbnail: String = "",
    val images: List<String> = emptyList(),
    val isWishlisted: Boolean = false
) {
    val originalPrice: Double?
        get() = if (discountPercentage > 0) {
            price / (1.0 - (discountPercentage / 100.0))
        } else {
            null
        }
}
