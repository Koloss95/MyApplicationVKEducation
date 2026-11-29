package com.example.myapplicationvkeducation.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_details")
data class AppDetailsEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val iconUrl: String,
    val developer: String? = null,
    val ageRating: Int? = null,
    val sizeMb: Double? = null,
    val screenshotUrls: List<String> = emptyList(),
    val isInWishlist: Boolean = false
)
