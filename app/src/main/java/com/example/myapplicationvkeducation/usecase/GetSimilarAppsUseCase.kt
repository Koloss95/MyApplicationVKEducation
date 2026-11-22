package com.example.myapplicationvkeducation.domain.usecase

import com.example.myapplicationvkeducation.domain.model.AppInfo
import javax.inject.Inject

class GetSimilarAppsUseCase @Inject constructor() {

    fun execute(
        apps: List<AppInfo>,
        currentAppId: String
    ): List<AppInfo> {
        return apps.filter { app ->
            app.id != currentAppId
        }
    }
}