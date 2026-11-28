package com.rgi.shopsmart.feature.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rgi.shopsmart.core.designsystem.component.EmptyStateView
import com.rgi.shopsmart.core.designsystem.component.ProductGridCard
import com.rgi.shopsmart.core.designsystem.component.ShopSmartSearchBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onNavigateBack: () -> Unit,
    onNavigateToProduct: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    ShopSmartSearchBar(
                        query = state.query,
                        onQueryChange = {
                            viewModel.onQueryChanged(it)
                            viewModel.onSearchSubmitted(it)
                        },
                        placeholderText = "Search electronics, shirts, watches...",
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.query.isBlank()) {
                // Show Recent Searches
                if (state.recentSearches.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Searches",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = viewModel::clearRecentSearches) {
                                Text("Clear all")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.recentSearches.forEach { term ->
                                AssistChip(
                                    onClick = {
                                        viewModel.onQueryChanged(term)
                                        viewModel.onSearchSubmitted(term)
                                    },
                                    label = { Text(term) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }
                } else {
                    EmptyStateView(
                        title = "Search ShopSmart",
                        message = "Type a product title, category, or brand to find what you are looking for.",
                        icon = Icons.Default.Search
                    )
                }
            } else if (state.searchResults.isEmpty() && !state.isSearching) {
                EmptyStateView(
                    title = "No Results Found",
                    message = "We couldn't find matches for \"${state.query}\". Try a different search term.",
                    icon = Icons.Default.Search
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.searchResults, key = { it.id }) { product ->
                        ProductGridCard(
                            title = product.title,
                            brand = product.brand,
                            price = product.price,
                            originalPrice = product.originalPrice,
                            discountPercentage = product.discountPercentage,
                            rating = product.rating,
                            thumbnailUrl = product.thumbnail,
                            isWishlisted = product.isWishlisted,
                            onCardClick = { onNavigateToProduct(product.id) },
                            onWishlistClick = {
                                viewModel.toggleWishlist(product)
                                scope.launch {
                                    val msg = if (!product.isWishlisted) "Added to Wishlist" else "Removed from Wishlist"
                                    snackbarHostState.showSnackbar(msg)
                                }
                            },
                            onAddToCartClick = {
                                viewModel.addToCart(product)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Added '${product.title}' to cart")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
