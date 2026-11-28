package com.rgi.shopsmart.feature.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rgi.shopsmart.core.designsystem.component.EmptyStateView
import com.rgi.shopsmart.core.designsystem.component.ProductGridCard
import com.rgi.shopsmart.core.designsystem.component.ShopSmartDetailTopAppBar
import com.rgi.shopsmart.core.designsystem.component.ShopSmartFilterChip
import kotlinx.coroutines.launch

@Composable
fun ProductListingScreen(
    onNavigateBack: () -> Unit,
    onNavigateToProduct: (Int) -> Unit,
    viewModel: ProductListingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            ShopSmartDetailTopAppBar(
                title = state.categoryName,
                onBackClick = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ProductSortOption.entries) { sortOption ->
                    ShopSmartFilterChip(
                        selected = state.selectedSort == sortOption,
                        onClick = { viewModel.onSortSelected(sortOption) },
                        label = sortOption.label
                    )
                }
            }

            if (state.products.isEmpty() && !state.isLoading) {
                EmptyStateView(
                    title = "No Products Found",
                    message = "We couldn't find any products in this category right now.",
                    actionText = "Go Back",
                    onActionClick = onNavigateBack
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.products, key = { it.id }) { product ->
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
