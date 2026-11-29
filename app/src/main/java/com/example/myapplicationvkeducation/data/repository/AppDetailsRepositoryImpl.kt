package com.example.myapplicationvkeducation.data.repository

import com.example.myapplicationvkeducation.data.local.AppDetailsDao
import com.example.myapplicationvkeducation.data.mapper.AppDetailsEntityMapper
import com.example.myapplicationvkeducation.data.mapper.AppMapper
import com.example.myapplicationvkeducation.data.source.RemoteAppsDataSource
import com.example.myapplicationvkeducation.domain.model.AppInfo
import com.example.myapplicationvkeducation.domain.repository.AppDetailsNotFoundException
import com.example.myapplicationvkeducation.domain.repository.AppDetailsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

class AppDetailsRepositoryImpl @Inject constructor(
    private val dataSource: RemoteAppsDataSource,
    private val dtoMapper: AppMapper,
    private val entityMapper: AppDetailsEntityMapper,
    private val dao: AppDetailsDao
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppInfo> =
        dao.getAppDetails(id)
            .filterNotNull()
            .map { entity -> entityMapper.toDomain(entity) }

    override suspend fun refreshAppDetails(id: String) {
        val dto = dataSource.getAppById(id) ?: throw AppDetailsNotFoundException()
        val app = dtoMapper.toDomain(dto)
        dao.saveDetails(entityMapper.toEntity(app))
    }

    override suspend fun toggleWishlist(id: String) {
        // Чтение текущего значения и UPDATE выполняются в одной транзакции DAO.
        dao.toggleWishlist(id)
    }
}
