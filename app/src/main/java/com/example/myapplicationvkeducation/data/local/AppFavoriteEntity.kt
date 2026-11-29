package com.example.myapplicationvkeducation.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Таблица версии 1: нужна только для переноса ранее сохранённых отметок.
@Entity(tableName = "app_favorites")
data class AppFavoriteEntity(
    @PrimaryKey
    val appId: String,
    val isFavorite: Boolean = false
)
