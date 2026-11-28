package com.rgi.shopsmart.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.core.datastore.ThemeMode
import com.rgi.shopsmart.core.datastore.UserPreferencesRepository
import com.rgi.shopsmart.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val cachedProductCount: Int = 0,
    val isClearingCache: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeTheme()
        loadProductCount()
    }

    private fun observeTheme() {
        viewModelScope.launch {
            userPreferencesRepository.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
    }

    private fun loadProductCount() {
        viewModelScope.launch {
            val count = productRepository.getProductCount()
            _uiState.update { it.copy(cachedProductCount = count) }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeMode(mode)
        }
    }

    fun clearCachedData(onCompleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isClearingCache = true) }
            productRepository.clearAndReseed()
            val newCount = productRepository.getProductCount()
            _uiState.update {
                it.copy(
                    isClearingCache = false,
                    cachedProductCount = newCount,
                    message = "Catalogue re-seeded from local snapshot"
                )
            }
            onCompleted()
        }
    }
}
