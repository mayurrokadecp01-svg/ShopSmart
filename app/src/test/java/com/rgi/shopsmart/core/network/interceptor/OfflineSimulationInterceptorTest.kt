package com.rgi.shopsmart.core.network.interceptor

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineSimulationInterceptorTest {

    @Test
    fun `offline simulation is disabled by default`() {
        val interceptor = OfflineSimulationInterceptor()
        assertFalse(interceptor.isOfflineSimulated())
    }

    @Test
    fun `toggling offline simulation changes state correctly`() {
        val interceptor = OfflineSimulationInterceptor()
        interceptor.setOfflineSimulated(true)
        assertTrue(interceptor.isOfflineSimulated())

        interceptor.setOfflineSimulated(false)
        assertFalse(interceptor.isOfflineSimulated())
    }
}
