package com.example.myapplicationvkeducation.data.mapper

import com.example.myapplicationvkeducation.data.dto.AppDto
import com.example.myapplicationvkeducation.domain.model.AppInfo
import org.junit.Assert.assertEquals
import org.junit.Test
import com.example.myapplicationvkeducation.data.dto.AppDetailsDto
import org.junit.Assert.assertNull

class AppMapperTest {

    @Test
    fun `catalog DTO is converted to domain model`() {

        val mapper = AppMapper()

        val dto = AppDto(
            id = "app-1",
            name = "Заметки",
            description = "Сохраняйте свои идеи",
            category = "Инструменты",
            iconUrl = "https://example.org/notes.png"
        )

        val expected = AppInfo(
            id = "app-1",
            name = "Заметки",
            description = "Сохраняйте свои идеи",
            category = "Инструменты",
            iconUrl = "https://example.org/notes.png"
        )


        val actual = mapper.toDomain(dto)


        assertEquals(expected, actual)
    }

    @Test
    fun `details DTO is converted with all fields`() {

        val mapper = AppMapper()

        val dto = AppDetailsDto(
            id = "app-2",
            name = "Календарь",
            description = "Планируйте свои дела",
            category = "Продуктивность",
            iconUrl = "https://example.org/calendar.png",
            developer = "Calendar Studio",
            ageRating = 3,
            size = 24.5,
            screenshotUrlList = listOf(
                "https://example.org/screen-1.png",
                "https://example.org/screen-2.png"
            )
        )

        val expected = AppInfo(
            id = "app-2",
            name = "Календарь",
            description = "Планируйте свои дела",
            category = "Продуктивность",
            iconUrl = "https://example.org/calendar.png",
            developer = "Calendar Studio",
            ageRating = 3,
            sizeMb = 24.5,
            screenshotUrls = listOf(
                "https://example.org/screen-1.png",
                "https://example.org/screen-2.png"
            )
        )

        val actual = mapper.toDomain(dto)

        assertEquals(expected, actual)
    }
    @Test
    fun `missing developer stays null`() {
        //карточка без имени разработчика
        val mapper = AppMapper()

        val dto = AppDetailsDto(
            id = "app-3",
            name = "Таймер",
            description = "Отсчитывайте время",
            category = "Инструменты",
            iconUrl = "https://example.org/timer.png",
            developer = null
        )

        //преобразуем карточку
        val actual = mapper.toDomain(dto)

        // Проверка: разработчик по-прежнему отсутствует
        assertNull(actual.developer)
    }
    @Test
    fun `missing size stays null`() {
        // Подготовка: размер приложения неизвестен
        val mapper = AppMapper()

        val dto = AppDetailsDto(
            id = "app-4",
            name = "Погода",
            description = "Прогноз на каждый день",
            category = "Погода",
            iconUrl = "https://example.org/weather.png",
            size = null
        )

        // Действие
        val actual = mapper.toDomain(dto)

        // Проверка: неизвестный размер остался неизвестным
        assertNull(actual.sizeMb)
    }
    @Test
    fun `empty screenshots stay empty`() {
        // Подготовка: карточка без скриншотов
        val mapper = AppMapper()

        val dto = AppDetailsDto(
            id = "app-5",
            name = "Калькулятор",
            description = "Простые вычисления",
            category = "Инструменты",
            iconUrl = "https://example.org/calculator.png",
            screenshotUrlList = emptyList()
        )

        // Действие
        val actual = mapper.toDomain(dto)

        // Проверка: список скриншотов остался пустым
        assertEquals(emptyList<String>(), actual.screenshotUrls)
    }
}

