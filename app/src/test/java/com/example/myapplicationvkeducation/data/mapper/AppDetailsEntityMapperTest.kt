package com.example.myapplicationvkeducation.data.mapper

import com.example.myapplicationvkeducation.domain.model.AppInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class AppDetailsEntityMapperTest {
    private val mapper = AppDetailsEntityMapper()

    @Test
    fun fullCardIncludingWishlistSurvivesEntityRoundTrip() {
        val app = AppInfo(
            id = "notes",
            name = "Заметки",
            description = "Идеи",
            category = "Инструменты",
            iconUrl = "https://example.org/icon.png",
            developer = "Developer",
            ageRating = 12,
            sizeMb = 42.5,
            screenshotUrls = listOf("https://example.org/one.png", "https://example.org/two.png"),
            isInWishlist = true
        )

        assertEquals(app, mapper.toDomain(mapper.toEntity(app)))
    }

    @Test
    fun entityWishlistIsExposedInDomainModel() {
        val entity = mapper.toEntity(
            AppInfo("notes", "Заметки", "Идеи", "Инструменты", "")
        ).copy(isInWishlist = true)

        assertEquals(true, mapper.toDomain(entity).isInWishlist)
    }
}
