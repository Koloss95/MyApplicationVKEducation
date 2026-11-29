package com.example.myapplicationvkeducation.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AppDetailsDao {

    @Query("SELECT * FROM app_details WHERE id = :id")
    abstract fun getAppDetails(id: String): Flow<AppDetailsEntity?>

    @Query("SELECT * FROM app_details WHERE id = :id")
    abstract suspend fun findAppDetails(id: String): AppDetailsEntity?

    @Query("UPDATE app_details SET isInWishlist = :isInWishlist WHERE id = :id")
    abstract suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean)

    @Upsert
    protected abstract suspend fun upsertDetails(entity: AppDetailsEntity)

    @Query("SELECT isFavorite FROM app_favorites WHERE appId = :id")
    protected abstract suspend fun findLegacyWishlist(id: String): Boolean?

    @Query("DELETE FROM app_favorites WHERE appId = :id")
    protected abstract suspend fun deleteLegacyWishlist(id: String)

    @Transaction
    open suspend fun saveDetails(entity: AppDetailsEntity) {
        // Данные сервера не должны сбрасывать локальную отметку пользователя.
        val isInWishlist = findAppDetails(entity.id)?.isInWishlist
            ?: findLegacyWishlist(entity.id)
            ?: entity.isInWishlist

        upsertDetails(entity.copy(isInWishlist = isInWishlist))
        // Старую отметку удаляем только после успешного переноса в полную карточку.
        deleteLegacyWishlist(entity.id)
    }

    @Transaction
    open suspend fun toggleWishlist(id: String) {
        val current = findAppDetails(id) ?: return
        updateWishlistStatus(id, !current.isInWishlist)
    }
}
