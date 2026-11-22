package com.example.myapplicationvkeducation.data.repository

import com.example.myapplicationvkeducation.data.mapper.AppMapper
import com.example.myapplicationvkeducation.data.source.FakeRatingsDataSource
import com.example.myapplicationvkeducation.data.source.RemoteAppsDataSource
import com.example.myapplicationvkeducation.domain.model.AppInfo
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.Assert.assertNull
import com.example.myapplicationvkeducation.data.dto.AppDto
import io.mockk.every
import com.example.myapplicationvkeducation.data.dto.AppDetailsDto
import java.io.IOException

class AppsRepositoryImplTest {

    @Test
    fun `empty catalog returns empty list`() = runTest {

        val dataSource = mockk<RemoteAppsDataSource>()
        val mapper = mockk<AppMapper>()
        val ratingsDataSource = mockk<FakeRatingsDataSource>()

        coEvery { dataSource.getApps() } returns emptyList()

        val repository = AppsRepositoryImpl(
            dataSource = dataSource,
            mapper = mapper,
            ratingsDataSource = ratingsDataSource
        )


        val actual = repository.getApps()


        assertEquals(emptyList<AppInfo>(), actual)
    }

    @Test
    fun `missing app returns null`() = runTest {

        val dataSource = mockk<RemoteAppsDataSource>()
        val mapper = mockk<AppMapper>()
        val ratingsDataSource = mockk<FakeRatingsDataSource>()

        coEvery {
            dataSource.getAppById("missing-app")
        } returns null

        val repository = AppsRepositoryImpl(
            dataSource = dataSource,
            mapper = mapper,
            ratingsDataSource = ratingsDataSource
        )

        val actual = repository.getAppById("missing-app")

        assertNull(actual)
    }

    @Test
    fun `catalog returns mapped apps`() = runTest {

        val dataSource = mockk<RemoteAppsDataSource>()
        val mapper = mockk<AppMapper>()
        val ratingsDataSource = mockk<FakeRatingsDataSource>()

        val dto = AppDto(
            id = "app-1",
            name = "Заметки",
            description = "Сохраняйте идеи",
            category = "Инструменты",
            iconUrl = "https://example.org/notes.png"
        )

        val app = AppInfo(
            id = "app-1",
            name = "Заметки",
            description = "Сохраняйте идеи",
            category = "Инструменты",
            iconUrl = "https://example.org/notes.png"
        )

        coEvery { dataSource.getApps() } returns listOf(dto)
        every { mapper.toDomain(dto) } returns app

        val repository = AppsRepositoryImpl(
            dataSource = dataSource,
            mapper = mapper,
            ratingsDataSource = ratingsDataSource
        )

        val actual = repository.getApps()

        assertEquals(listOf(app), actual)
    }

    @Test
    fun `found app returns mapped details`() = runTest {

        val dataSource = mockk<RemoteAppsDataSource>()
        val mapper = mockk<AppMapper>()
        val ratingsDataSource = mockk<FakeRatingsDataSource>()

        val dto = AppDetailsDto(
            id = "app-2",
            name = "Календарь",
            description = "Планируйте дела",
            category = "Продуктивность",
            iconUrl = "https://example.org/calendar.png"
        )

        val app = AppInfo(
            id = "app-2",
            name = "Календарь",
            description = "Планируйте дела",
            category = "Продуктивность",
            iconUrl = "https://example.org/calendar.png"
        )

        coEvery {
            dataSource.getAppById("app-2")
        } returns dto

        every { mapper.toDomain(dto) } returns app

        val repository = AppsRepositoryImpl(
            dataSource = dataSource,
            mapper = mapper,
            ratingsDataSource = ratingsDataSource
        )

        val actual = repository.getAppById("app-2")

        assertEquals(app, actual)
    }

    @Test(expected = IOException::class)
    fun `catalog loading error is propagated`() = runTest {

        val dataSource = mockk<RemoteAppsDataSource>()
        val mapper = mockk<AppMapper>()
        val ratingsDataSource = mockk<FakeRatingsDataSource>()

        coEvery {
            dataSource.getApps()
        } throws IOException("Нет соединения")

        val repository = AppsRepositoryImpl(
            dataSource = dataSource,
            mapper = mapper,
            ratingsDataSource = ratingsDataSource
        )

        //ожидаем, что ошибка выйдет из репозитория
        repository.getApps()
    }
}