package com.example.myapplicationvkeducation.data.mapper

import com.example.myapplicationvkeducation.data.local.AppDetailsEntity
import com.example.myapplicationvkeducation.domain.model.AppInfo
import javax.inject.Inject

class AppDetailsEntityMapper @Inject constructor() {

    fun toDomain(entity: AppDetailsEntity): AppInfo {
        return AppInfo(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            category = entity.category,
            iconUrl = entity.iconUrl,
            developer = entity.developer,
            ageRating = entity.ageRating,
            sizeMb = entity.sizeMb,
            screenshotUrls = entity.screenshotUrls,
            isInWishlist = entity.isInWishlist
        )
    }

    fun toEntity(app: AppInfo): AppDetailsEntity {
        return AppDetailsEntity(
            id = app.id,
            name = app.name,
            description = app.description,
            category = app.category,
            iconUrl = app.iconUrl,
            developer = app.developer,
            ageRating = app.ageRating,
            sizeMb = app.sizeMb,
            screenshotUrls = app.screenshotUrls,
            isInWishlist = app.isInWishlist
        )
    }
}
