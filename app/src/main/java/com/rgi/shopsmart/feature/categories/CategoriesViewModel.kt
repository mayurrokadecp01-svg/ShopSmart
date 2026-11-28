package com.rgi.shopsmart.feature.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rgi.shopsmart.domain.repository.ProductRepository
import com.rgi.shopsmart.feature.home.canonicalCategories
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryItemUi(
    val name: String,
    val slug: String,
    val imageUrl: String,
    val itemCount: Int = 0
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<List<CategoryItemUi>>(emptyList())
    val categories = _categories.asStateFlow()

    init {
        loadCategoriesWithCounts()
    }

    private fun loadCategoriesWithCounts() {
        viewModelScope.launch {
            productRepository.getAllProducts().collect { products ->
                val counts = products.groupBy { it.category }
                val uiList = canonicalCategories.map { cat ->
                    CategoryItemUi(
                        name = cat.name,
                        slug = cat.slug,
                        imageUrl = cat.imageUrl,
                        itemCount = counts[cat.slug]?.size ?: 0
                    )
                }
                _categories.value = uiList
            }
        }
    }
}
