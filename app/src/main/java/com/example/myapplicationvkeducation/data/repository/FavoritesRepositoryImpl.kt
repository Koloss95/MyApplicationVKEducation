package com.example.myapplicationvkeducation.data.repository

import com.example.myapplicationvkeducation.data.local.AppFavoriteDao
import com.example.myapplicationvkeducation.data.local.AppFavoriteEntity
import com.example.myapplicationvkeducation.domain.repository.FavoritesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepositoryImpl @Inject constructor(
    private val dao: AppFavoriteDao
) : FavoritesRepository {

    override fun observeFavorite(appId: String): Flow<Boolean> {
        return dao.observeFavorite(appId).map { entity ->
            entity?.isFavorite ?: false
        }
    }

    override suspend fun setFavorite(
        appId: String,
        isFavorite: Boolean
    ) {
        val entity = AppFavoriteEntity(
            appId = appId,
            isFavorite = isFavorite
        )

        dao.saveFavorite(entity)
    }
}