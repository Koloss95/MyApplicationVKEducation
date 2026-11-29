package com.example.myapplicationvkeducation.domain.repository

import com.example.myapplicationvkeducation.domain.model.AppInfo
import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<AppInfo>

    suspend fun refreshAppDetails(id: String)

    suspend fun toggleWishlist(id: String)
}

class AppDetailsNotFoundException : Exception("Приложение не найдено")
