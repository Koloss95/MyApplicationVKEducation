package com.example.myapplicationvkeducation.domain.usecase

import com.example.myapplicationvkeducation.domain.model.AppInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class GetSimilarAppsUseCaseTest {

    @Test
    fun `current app is excluded from recommendations`() {
        // Подготовка
        val useCase = GetSimilarAppsUseCase()

        val currentApp = AppInfo(
            id = "app-1",
            name = "Заметки",
            description = "Сохраняйте идеи",
            category = "Инструменты",
            iconUrl = ""
        )

        val otherApp = AppInfo(
            id = "app-2",
            name = "Календарь",
            description = "Планируйте дела",
            category = "Продуктивность",
            iconUrl = ""
        )

        // Действие
        val actual = useCase.execute(
            apps = listOf(currentApp, otherApp),
            currentAppId = "app-1"
        )

        // Проверка
        assertEquals(listOf(otherApp), actual)
    }

    @Test
    fun `empty catalog returns empty recommendations`() {
        // Подготовка
        val useCase = GetSimilarAppsUseCase()

        // Действие
        val actual = useCase.execute(
            apps = emptyList(),
            currentAppId = "app-1"
        )

        // Проверка
        assertEquals(emptyList<AppInfo>(), actual)
    }

    @Test
    fun `catalog with only current app returns empty recommendations`() {
        // Подготовка
        val useCase = GetSimilarAppsUseCase()

        val currentApp = AppInfo(
            id = "app-1",
            name = "Заметки",
            description = "Сохраняйте идеи",
            category = "Инструменты",
            iconUrl = ""
        )

        // Действие
        val actual = useCase.execute(
            apps = listOf(currentApp),
            currentAppId = "app-1"
        )

        // Проверка
        assertEquals(emptyList<AppInfo>(), actual)
    }

    @Test
    fun `catalog without current app keeps all recommendations`() {
        // Подготовка
        val useCase = GetSimilarAppsUseCase()

        val firstApp = AppInfo(
            id = "app-2",
            name = "Календарь",
            description = "Планируйте дела",
            category = "Продуктивность",
            iconUrl = ""
        )

        val secondApp = AppInfo(
            id = "app-3",
            name = "Таймер",
            description = "Отсчитывайте время",
            category = "Инструменты",
            iconUrl = ""
        )

        // Действие
        val actual = useCase.execute(
            apps = listOf(firstApp, secondApp),
            currentAppId = "app-1"
        )

        // Проверка
        assertEquals(listOf(firstApp, secondApp), actual)
    }

    @Test
    fun `app with same name but different id stays in recommendations`() {
        // Подготовка
        val useCase = GetSimilarAppsUseCase()

        val currentApp = AppInfo(
            id = "app-1",
            name = "Заметки",
            description = "Первое приложение",
            category = "Инструменты",
            iconUrl = ""
        )

        val otherApp = AppInfo(
            id = "app-2",
            name = "Заметки",
            description = "Другое приложение",
            category = "Инструменты",
            iconUrl = ""
        )

        // Действие
        val actual = useCase.execute(
            apps = listOf(currentApp, otherApp),
            currentAppId = "app-1"
        )

        // Проверка
        assertEquals(listOf(otherApp), actual)
    }
}