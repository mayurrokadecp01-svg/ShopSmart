package com.rgi.shopsmart.feature.home

import com.rgi.shopsmart.domain.model.Product

data class HomeCategory(
    val name: String,
    val slug: String,
    val imageUrl: String
)

data class HomeUiState(
    val featuredProducts: List<Product> = emptyList(),
    val popularProducts: List<Product> = emptyList(),
    val categories: List<HomeCategory> = emptyList(),
    val isLoading: Boolean = false,
    val isSynced: Boolean = true,
    val errorMessage: String? = null
)
