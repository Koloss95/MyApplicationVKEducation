package com.example.myapplicationvkeducation.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {

    fun observeFavorite(appId: String): Flow<Boolean>

    suspend fun setFavorite(
        appId: String,
        isFavorite: Boolean
    )
}