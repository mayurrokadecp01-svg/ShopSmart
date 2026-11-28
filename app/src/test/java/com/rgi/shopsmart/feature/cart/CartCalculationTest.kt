package com.rgi.shopsmart.feature.cart

import com.rgi.shopsmart.domain.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartCalculationTest {

    @Test
    fun `empty cart calculates zero total and zero shipping`() {
        val state = CartUiState(items = emptyList())
        assertEquals(0.0, state.subtotal, 0.001)
        assertEquals(0.0, state.shippingFee, 0.001)
        assertEquals(0.0, state.total, 0.001)
    }

    @Test
    fun `subtotal under 150 includes 15 shipping fee`() {
        val item = CartItem(
            productId = 1,
            title = "Test Item",
            brand = "Test Brand",
            price = 50.0,
            thumbnail = "",
            quantity = 2
        )
        val state = CartUiState(items = listOf(item))
        assertEquals(100.0, state.subtotal, 0.001)
        assertEquals(15.0, state.shippingFee, 0.001)
        assertEquals(115.0, state.total, 0.001)
    }

    @Test
    fun `subtotal over 150 has free shipping`() {
        val item = CartItem(
            productId = 1,
            title = "Expensive Item",
            brand = "Test Brand",
            price = 200.0,
            thumbnail = "",
            quantity = 1
        )
        val state = CartUiState(items = listOf(item))
        assertEquals(200.0, state.subtotal, 0.001)
        assertEquals(0.0, state.shippingFee, 0.001)
        assertEquals(200.0, state.total, 0.001)
    }

    @Test
    fun `voucher discount correctly subtracts from total`() {
        val item = CartItem(
            productId = 1,
            title = "Laptop",
            brand = "Tech",
            price = 1000.0,
            thumbnail = "",
            quantity = 1
        )
        val state = CartUiState(
            items = listOf(item),
            voucherCode = "SPRING25",
            isVoucherApplied = true,
            voucherDiscount = 35.0
        )
        assertEquals(1000.0, state.subtotal, 0.001)
        assertEquals(0.0, state.shippingFee, 0.001)
        assertEquals(35.0, state.voucherDiscount, 0.001)
        assertEquals(965.0, state.total, 0.001)
    }

    @Test
    fun `total does not drop below zero when discount exceeds subtotal`() {
        val item = CartItem(
            productId = 1,
            title = "Small Item",
            brand = "Generic",
            price = 10.0,
            thumbnail = "",
            quantity = 1
        )
        val state = CartUiState(
            items = listOf(item),
            isVoucherApplied = true,
            voucherDiscount = 50.0
        )
        assertTrue(state.total >= 0.0)
    }
}
