package com.example.myapplicationvkeducation.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AppFavoriteDao {

    @Query("SELECT * FROM app_favorites WHERE appId = :appId")
    fun observeFavorite(appId: String): Flow<AppFavoriteEntity?>

    @Upsert
    suspend fun saveFavorite(entity: AppFavoriteEntity)
}