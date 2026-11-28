package com.rgi.shopsmart.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineSimulationInterceptor @Inject constructor() : Interceptor {
    private val isOfflineSimulated = AtomicBoolean(false)

    fun setOfflineSimulated(enabled: Boolean) {
        isOfflineSimulated.set(enabled)
    }

    fun isOfflineSimulated(): Boolean = isOfflineSimulated.get()

    override fun intercept(chain: Interceptor.Chain): Response {
        if (isOfflineSimulated.get()) {
            throw IOException("Offline simulation active (application-level network bypass)")
        }
        return chain.proceed(chain.request())
    }
}
