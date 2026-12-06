package com.example.rentnear.utils

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class PropertyListConverter {

    @TypeConverter
    fun encodeFromListString(values: List<String>): String? {
        return values?.let {
            Json.encodeToString(values )}
    }

    @TypeConverter
    fun decodeFromListString(value: String): List<String>? {
        return value?.let {
            Json.decodeFromString<List<String>>(value)
        }
    }
}