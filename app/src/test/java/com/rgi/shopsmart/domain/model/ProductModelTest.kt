package com.rgi.shopsmart.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ProductModelTest {

    @Test
    fun `product with discount calculates correct original price`() {
        val product = Product(
            id = 1,
            title = "Test Phone",
            description = "Description",
            category = "smartphones",
            price = 80.0,
            discountPercentage = 20.0
        )
        assertNotNull(product.originalPrice)
        assertEquals(100.0, product.originalPrice!!, 0.01)
    }

    @Test
    fun `product without discount returns null original price`() {
        val product = Product(
            id = 2,
            title = "Standard Watch",
            description = "Description",
            category = "mens-watches",
            price = 250.0,
            discountPercentage = 0.0
        )
        assertNull(product.originalPrice)
    }

    @Test
    fun `cart item computes total price from quantity and unit price`() {
        val cartItem = CartItem(
            productId = 10,
            title = "Shirt",
            brand = "Style",
            price = 45.0,
            thumbnail = "",
            quantity = 3
        )
        assertEquals(135.0, cartItem.totalPrice, 0.001)
    }
}
