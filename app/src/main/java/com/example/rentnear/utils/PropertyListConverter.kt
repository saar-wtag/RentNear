package com.example.rentnear.utils

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PropertyListConverter {
    @TypeConverter
    fun encodeFromListString(values: List<String>): String? =
        values?.let {
            Json.encodeToString(values)
        }

    @TypeConverter
    fun decodeFromListString(value: String): List<String>? =
        value?.let {
            Json.decodeFromString<List<String>>(value)
        }
}
