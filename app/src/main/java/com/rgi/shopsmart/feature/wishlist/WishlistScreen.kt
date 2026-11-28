package com.rgi.shopsmart.feature.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rgi.shopsmart.core.designsystem.component.EmptyStateView
import com.rgi.shopsmart.core.designsystem.component.ProductListCard
import com.rgi.shopsmart.core.designsystem.component.ShopSmartTonalButton
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    onNavigateToProduct: (Int) -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: WishlistViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Wishlist (${state.items.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (state.items.isEmpty() && !state.isLoading) {
            EmptyStateView(
                title = "Your Wishlist is Empty",
                message = "Save your favorite products to browse and purchase them whenever you are ready.",
                icon = Icons.Default.FavoriteBorder,
                actionText = "Explore Catalogue",
                onActionClick = onNavigateToHome,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    Column {
                        ProductListCard(
                            title = item.title,
                            brand = item.brand,
                            price = item.price,
                            thumbnailUrl = item.thumbnail,
                            onRemoveClick = { viewModel.removeItem(item.productId) },
                            onClick = { onNavigateToProduct(item.productId) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            ShopSmartTonalButton(
                                text = "Move to Cart",
                                onClick = {
                                    viewModel.moveToCart(item)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Moved '${item.title}' to Cart")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
