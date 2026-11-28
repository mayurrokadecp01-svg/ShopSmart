package com.rgi.shopsmart.core.data.seed

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rgi.shopsmart.core.database.dao.ProductDao
import com.rgi.shopsmart.core.database.entity.ProductEntity
import com.rgi.shopsmart.core.network.model.DummyProductDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeedDataLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val productDao: ProductDao,
    private val gson: Gson
) {
    suspend fun seedIfNeeded(): Boolean = withContext(Dispatchers.IO) {
        val count = productDao.getProductCount()
        if (count == 0) {
            forceSeed()
            true
        } else {
            false
        }
    }

    suspend fun forceSeed(): Unit = withContext(Dispatchers.IO) {
        val json = context.assets.open("seed_products.json").bufferedReader().use { it.readText() }
        val listType = object : TypeToken<List<DummyProductDto>>() {}.type
        val dtos: List<DummyProductDto> = gson.fromJson(json, listType) ?: emptyList()
        val entities = dtos.map { dto ->
            ProductEntity(
                id = dto.id,
                title = dto.title,
                description = dto.description,
                category = dto.category,
                price = dto.price,
                discountPercentage = dto.discountPercentage,
                rating = dto.rating,
                stock = dto.stock,
                brand = dto.brand ?: "Generic",
                thumbnail = dto.thumbnail,
                images = dto.images ?: listOf(dto.thumbnail)
            )
        }
        productDao.upsertAll(entities)
    }
}
