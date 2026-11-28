package com.rgi.shopsmart.feature.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rgi.shopsmart.core.designsystem.component.EmptyStateView
import com.rgi.shopsmart.core.designsystem.component.ProductListCard
import com.rgi.shopsmart.core.designsystem.component.ShopSmartPrimaryButton
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onNavigateToProduct: (Int) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToCheckout: () -> Unit,
    viewModel: CartViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Cart (${state.items.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            if (state.items.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total Amount",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = String.format(Locale.US, "$%.2f", state.total),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            ShopSmartPrimaryButton(
                                text = "Checkout",
                                onClick = onNavigateToCheckout,
                                modifier = Modifier.width(160.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (state.items.isEmpty() && !state.isLoading) {
            EmptyStateView(
                title = "Your Cart is Empty",
                message = "Looks like you haven't added any products to your cart yet.",
                icon = Icons.Default.ShoppingBag,
                actionText = "Start Shopping",
                onActionClick = onNavigateToHome,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cart Items
                items(state.items, key = { it.id }) { item ->
                    ProductListCard(
                        title = item.title,
                        brand = item.brand,
                        price = item.price,
                        thumbnailUrl = item.thumbnail,
                        variant = item.selectedVariant,
                        quantity = item.quantity,
                        onQuantityChange = { newQty -> viewModel.onQuantityChanged(item.id, newQty) },
                        onRemoveClick = { viewModel.onRemoveItem(item.id) },
                        onClick = { onNavigateToProduct(item.productId) }
                    )
                }

                // Voucher Promo Code Input
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Discount Voucher",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = state.voucherCode,
                                    onValueChange = viewModel::onVoucherCodeChanged,
                                    placeholder = { Text("Enter 'SPRING25'") },
                                    singleLine = true,
                                    enabled = !state.isVoucherApplied,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    isError = state.voucherError != null,
                                    supportingText = {
                                        state.voucherError?.let {
                                            Text(it, color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                if (state.isVoucherApplied) {
                                    TextButton(onClick = viewModel::removeVoucher) {
                                        Text("Remove", color = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    ShopSmartPrimaryButton(
                                        text = "Apply",
                                        onClick = viewModel::applyVoucher
                                    )
                                }
                            }
                            if (state.isVoucherApplied) {
                                Text(
                                    text = "✓ 'SPRING25' applied ($35.00 discount)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Order Cost Summary
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Order Summary",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            SummaryRow(
                                label = "Subtotal",
                                value = String.format(Locale.US, "$%.2f", state.subtotal)
                            )
                            if (state.voucherDiscount > 0) {
                                SummaryRow(
                                    label = "Voucher Discount (SPRING25)",
                                    value = String.format(Locale.US, "-$%.2f", state.voucherDiscount),
                                    isDiscount = true
                                )
                            }
                            SummaryRow(
                                label = "Estimated Shipping",
                                value = if (state.shippingFee == 0.0) "FREE" else String.format(Locale.US, "$%.2f", state.shippingFee)
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            SummaryRow(
                                label = "Estimated Total",
                                value = String.format(Locale.US, "$%.2f", state.total),
                                isTotal = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isDiscount: Boolean = false,
    isTotal: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
            color = if (isDiscount) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Medium,
            color = if (isDiscount) MaterialTheme.colorScheme.primary else if (isTotal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
