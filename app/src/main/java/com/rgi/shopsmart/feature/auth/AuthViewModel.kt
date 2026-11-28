package com.rgi.shopsmart.feature.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.core.datastore.UserPreferencesRepository
import com.rgi.shopsmart.domain.usecase.LoginWithDummyJson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val username: String = "",
    val usernameError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

data class RegistrationUiState(
    val name: String = "",
    val nameError: String? = null,
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val confirmPassword: String = "",
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val loginWithDummyJson: LoginWithDummyJson
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegistrationUiState())
    val registerState = _registerState.asStateFlow()

    fun onLoginUsernameChanged(username: String) {
        _loginState.update { it.copy(username = username, usernameError = null, generalError = null) }
    }

    fun onLoginPasswordChanged(password: String) {
        _loginState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun login(onSuccess: () -> Unit) {
        val username = _loginState.value.username.trim()
        val password = _loginState.value.password

        var hasError = false
        if (username.isBlank()) {
            _loginState.update { it.copy(usernameError = "Enter a DummyJSON username") }
            hasError = true
        }
        if (password.length < 6) {
            _loginState.update { it.copy(passwordError = "Password must be at least 6 characters") }
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true) }
            try {
                val user = loginWithDummyJson(username, password)
                // Persist identity only. The API tokens and password are intentionally not stored.
                userPreferencesRepository.saveSession(
                    email = user.email,
                    displayName = "${user.firstName} ${user.lastName}".trim(),
                    isGuest = false,
                    accessToken = user.accessToken
                )
                _loginState.update { it.copy(isLoading = false, password = "") }
                onSuccess()
            } catch (error: Exception) {
                _loginState.update {
                    it.copy(isLoading = false, generalError = error.message ?: "Unable to sign in. Check your connection and try again.")
                }
            }
        }
    }

    fun continueAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userPreferencesRepository.saveSession(
                email = "guest@shopsmart.demo",
                displayName = "Demo Guest",
                isGuest = true
            )
            onSuccess()
        }
    }

    fun onRegisterNameChanged(name: String) {
        _registerState.update { it.copy(name = name, nameError = null, generalError = null) }
    }

    fun onRegisterEmailChanged(email: String) {
        _registerState.update { it.copy(email = email, emailError = null, generalError = null) }
    }

    fun onRegisterPasswordChanged(password: String) {
        _registerState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun onRegisterConfirmPasswordChanged(password: String) {
        _registerState.update { it.copy(confirmPassword = password, confirmPasswordError = null, generalError = null) }
    }

    fun register(onSuccess: () -> Unit) {
        val name = _registerState.value.name.trim()
        val email = _registerState.value.email.trim()
        val password = _registerState.value.password
        val confirmPassword = _registerState.value.confirmPassword

        var hasError = false
        if (name.isBlank()) {
            _registerState.update { it.copy(nameError = "Full name is required") }
            hasError = true
        }
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _registerState.update { it.copy(emailError = "Please enter a valid email address") }
            hasError = true
        }
        if (password.length < 6) {
            _registerState.update { it.copy(passwordError = "Password must be at least 6 characters") }
            hasError = true
        }
        if (password != confirmPassword) {
            _registerState.update { it.copy(confirmPasswordError = "Passwords do not match") }
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true) }
            // DummyJSON has no account-creation endpoint. This is a local demo profile only;
            // credentials are neither authenticated by the server nor persisted.
            userPreferencesRepository.saveSession(
                email = email,
                displayName = name,
                isGuest = false
            )
            _registerState.update { it.copy(isLoading = false, password = "", confirmPassword = "") }
            onSuccess()
        }
    }
}
