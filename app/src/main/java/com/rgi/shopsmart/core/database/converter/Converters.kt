package com.rgi.shopsmart.core.database.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rgi.shopsmart.domain.model.OrderItem

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return gson.toJson(value ?: emptyList<String>())
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }

    @TypeConverter
    fun fromOrderItemList(value: List<OrderItem>?): String {
        return gson.toJson(value ?: emptyList<OrderItem>())
    }

    @TypeConverter
    fun toOrderItemList(value: String?): List<OrderItem> {
        if (value.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<OrderItem>>() {}.type
        return gson.fromJson(value, listType) ?: emptyList()
    }
}
