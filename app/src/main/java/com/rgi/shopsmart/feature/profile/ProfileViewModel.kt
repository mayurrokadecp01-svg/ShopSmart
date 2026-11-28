package com.rgi.shopsmart.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.core.datastore.UserPreferencesRepository
import com.rgi.shopsmart.core.datastore.UserSession
import com.rgi.shopsmart.domain.repository.OrderRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val session: UserSession = UserSession(),
    val orderCount: Int = 0,
    val wishlistCount: Int = 0
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val orderRepository: OrderRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            userPreferencesRepository.userSession.collect { session ->
                _uiState.update { it.copy(session = session) }
            }
        }
        viewModelScope.launch {
            orderRepository.getAllOrders().collect { orders ->
                _uiState.update { it.copy(orderCount = orders.size) }
            }
        }
        viewModelScope.launch {
            wishlistRepository.getWishlistItems().collect { wishlist ->
                _uiState.update { it.copy(wishlistCount = wishlist.size) }
            }
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            userPreferencesRepository.clearSession()
            onSignedOut()
        }
    }
}
