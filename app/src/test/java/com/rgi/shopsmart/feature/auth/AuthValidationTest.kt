package com.rgi.shopsmart.feature.auth

import com.rgi.shopsmart.core.designsystem.component.PasswordStrength
import com.rgi.shopsmart.core.designsystem.component.calculatePasswordStrength
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `empty password returns EMPTY strength`() {
        assertEquals(PasswordStrength.EMPTY, calculatePasswordStrength(""))
    }

    @Test
    fun `short simple password returns WEAK strength`() {
        assertEquals(PasswordStrength.WEAK, calculatePasswordStrength("abc"))
    }

    @Test
    fun `password with mixed case and min length returns MEDIUM or STRONG`() {
        val result = calculatePasswordStrength("Abcdefgh")
        assertEquals(PasswordStrength.MEDIUM, result)
    }

    @Test
    fun `password with mixed case digits and special chars returns STRONG`() {
        val result = calculatePasswordStrength("SecureP@ss123")
        assertEquals(PasswordStrength.STRONG, result)
    }
}
