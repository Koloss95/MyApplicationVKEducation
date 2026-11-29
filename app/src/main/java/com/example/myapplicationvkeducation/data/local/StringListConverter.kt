package com.example.myapplicationvkeducation.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class StringListConverter {

    @TypeConverter
    fun toJson(value: List<String>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun fromJson(value: String): List<String> {
        return Json.decodeFromString<List<String>>(value)
    }
}
