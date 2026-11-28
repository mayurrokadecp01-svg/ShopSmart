package com.rgi.shopsmart.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.core.datastore.UserPreferencesRepository
import com.rgi.shopsmart.domain.model.Product
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.ProductRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val searchResults: List<Product> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val isSearching: Boolean = false
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeRecentSearches()
        observeQuery()
    }

    private fun observeRecentSearches() {
        viewModelScope.launch {
            userPreferencesRepository.recentSearches.collect { recents ->
                _uiState.update { it.copy(recentSearches = recents) }
            }
        }
    }

    private fun observeQuery() {
        viewModelScope.launch {
            _uiState
                .debounce(300)
                .distinctUntilChanged { old, new -> old.query == new.query }
                .flatMapLatest { state ->
                    val q = state.query.trim()
                    if (q.isBlank()) {
                        flowOf(emptyList())
                    } else {
                        productRepository.searchProducts(q)
                    }
                }
                .collect { results ->
                    _uiState.update { it.copy(searchResults = results, isSearching = false) }
                }
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query, isSearching = query.isNotBlank()) }
    }

    fun onSearchSubmitted(query: String) {
        val q = query.trim()
        if (q.isNotBlank()) {
            viewModelScope.launch {
                userPreferencesRepository.addRecentSearch(q)
            }
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            userPreferencesRepository.clearRecentSearches()
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            cartRepository.addToCart(
                productId = product.id,
                title = product.title,
                brand = product.brand,
                price = product.price,
                thumbnail = product.thumbnail
            )
        }
    }

    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            wishlistRepository.toggleWishlist(
                productId = product.id,
                title = product.title,
                brand = product.brand,
                price = product.price,
                thumbnail = product.thumbnail
            )
        }
    }
}
