package com.rgi.shopsmart.feature.diagnostics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.core.common.Resource
import com.rgi.shopsmart.core.network.interceptor.OfflineSimulationInterceptor
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.OrderRepository
import com.rgi.shopsmart.domain.repository.ProductRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiagnosticsUiState(
    val productCount: Int = 0,
    val cartCount: Int = 0,
    val wishlistCount: Int = 0,
    val orderCount: Int = 0,
    val isOfflineSimulationEnabled: Boolean = false,
    val isSyncing: Boolean = false,
    val isResetting: Boolean = false,
    val lastSyncStatus: String = "Idle",
    val databaseVersion: Int = 1,
    val databaseName: String = "shopsmart_database.db"
)

@HiltViewModel
class DiagnosticsViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository,
    private val orderRepository: OrderRepository,
    private val offlineSimulationInterceptor: OfflineSimulationInterceptor
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DiagnosticsUiState(isOfflineSimulationEnabled = offlineSimulationInterceptor.isOfflineSimulated())
    )
    val uiState = _uiState.asStateFlow()

    init {
        refreshCounts()
    }

    fun refreshCounts() {
        viewModelScope.launch {
            val pCount = productRepository.getProductCount()
            val cCount = cartRepository.getCartCount()
            val wCount = wishlistRepository.getWishlistCount()
            val oCount = orderRepository.getOrderCount()

            _uiState.update {
                it.copy(
                    productCount = pCount,
                    cartCount = cCount,
                    wishlistCount = wCount,
                    orderCount = oCount,
                    isOfflineSimulationEnabled = offlineSimulationInterceptor.isOfflineSimulated()
                )
            }
        }
    }

    fun toggleOfflineSimulation(enabled: Boolean) {
        offlineSimulationInterceptor.setOfflineSimulated(enabled)
        _uiState.update { it.copy(isOfflineSimulationEnabled = enabled) }
    }

    fun syncNow(onResult: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, lastSyncStatus = "Syncing with DummyJSON...") }
            val res = productRepository.refreshProducts()
            refreshCounts()
            val status = when (res) {
                is Resource.Success -> "Success • Data updated from DummyJSON"
                is Resource.Error -> "Offline / Error • ${res.message}"
                is Resource.Loading -> "Loading"
            }
            _uiState.update { it.copy(isSyncing = false, lastSyncStatus = status) }
            onResult(status)
        }
    }

    fun resetDemoData(onCompleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isResetting = true) }
            productRepository.clearAndReseed()
            cartRepository.clearCart()
            wishlistRepository.clearWishlist()
            refreshCounts()
            _uiState.update { it.copy(isResetting = false, lastSyncStatus = "Reset Complete • Seed reloaded") }
            onCompleted()
        }
    }
}
