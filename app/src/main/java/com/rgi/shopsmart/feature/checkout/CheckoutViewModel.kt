package com.rgi.shopsmart.feature.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.core.designsystem.component.CheckoutStep
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadCartItems()
    }

    private fun loadCartItems() {
        viewModelScope.launch {
            cartRepository.getCartItems().collect { items ->
                _uiState.update { it.copy(cartItems = items) }
            }
        }
    }

    fun onFullNameChanged(name: String) {
        _uiState.update { it.copy(fullName = name) }
    }

    fun onAddressChanged(address: String) {
        _uiState.update { it.copy(addressLine = address) }
    }

    fun onCityChanged(city: String) {
        _uiState.update { it.copy(city = city) }
    }

    fun onPostalCodeChanged(code: String) {
        _uiState.update { it.copy(postalCode = code) }
    }

    fun onNextStep() {
        val next = when (_uiState.value.currentStep) {
            CheckoutStep.SHIPPING -> CheckoutStep.PAYMENT
            CheckoutStep.PAYMENT -> CheckoutStep.REVIEW
            CheckoutStep.REVIEW -> CheckoutStep.REVIEW
        }
        _uiState.update { it.copy(currentStep = next) }
    }

    fun onPreviousStep(): Boolean {
        return when (_uiState.value.currentStep) {
            CheckoutStep.SHIPPING -> false
            CheckoutStep.PAYMENT -> {
                _uiState.update { it.copy(currentStep = CheckoutStep.SHIPPING) }
                true
            }
            CheckoutStep.REVIEW -> {
                _uiState.update { it.copy(currentStep = CheckoutStep.PAYMENT) }
                true
            }
        }
    }

    fun placeOrder(onSuccess: (String) -> Unit) {
        val state = _uiState.value
        if (state.cartItems.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPlacingOrder = true, error = null) }
            val result = orderRepository.placeOrder(
                cartItems = state.cartItems,
                subtotal = state.subtotal,
                discountAmount = 0.0,
                shippingFee = state.shippingFee,
                totalAmount = state.totalAmount,
                shippingAddress = state.formattedAddress
            )
            _uiState.update { it.copy(isPlacingOrder = false) }

            result.onSuccess { order ->
                onSuccess(order.orderId)
            }.onFailure { err ->
                _uiState.update { it.copy(error = err.localizedMessage ?: "Failed to place order") }
            }
        }
    }
}
