package com.example.myapplicationvkeducation.data.repository

import com.example.myapplicationvkeducation.data.dto.AppDetailsDto
import com.example.myapplicationvkeducation.data.local.AppDetailsDao
import com.example.myapplicationvkeducation.data.local.AppDetailsEntity
import com.example.myapplicationvkeducation.data.mapper.AppDetailsEntityMapper
import com.example.myapplicationvkeducation.data.mapper.AppMapper
import com.example.myapplicationvkeducation.data.source.RemoteAppsDataSource
import com.example.myapplicationvkeducation.domain.repository.AppDetailsNotFoundException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import java.io.IOException
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class AppDetailsRepositoryImplTest {
    private val source = mockk<RemoteAppsDataSource>()
    private val dao = mockk<AppDetailsDao>()
    private val repository = AppDetailsRepositoryImpl(
        source, AppMapper(), AppDetailsEntityMapper(), dao
    )

    @Test
    fun observationSkipsMissingRowAndEmitsFullWishlistCard() = runTest {
        every { dao.getAppDetails("notes") } returns flowOf(null, ENTITY)

        val values = repository.observeAppDetails("notes").toList()

        assertEquals(1, values.size)
        assertEquals("Заметки", values.single().name)
        assertEquals(ENTITY.screenshotUrls, values.single().screenshotUrls)
        assertTrue(values.single().isInWishlist)
        coVerify(exactly = 0) { source.getAppById(any()) }
    }

    @Test
    fun refreshSavesRemoteDetailsThroughDao() = runTest {
        val saved = slot<AppDetailsEntity>()
        coEvery { source.getAppById("notes") } returns AppDetailsDto(
            "notes", "Новое имя", "Описание", "Инструменты", "icon",
            screenshotUrlList = listOf("screen")
        )
        coEvery { dao.saveDetails(capture(saved)) } returns Unit

        repository.refreshAppDetails("notes")

        assertEquals("notes", saved.captured.id)
        assertEquals("Новое имя", saved.captured.name)
        assertEquals(listOf("screen"), saved.captured.screenshotUrls)
    }

    @Test
    fun missingRemoteCardDoesNotOverwriteDatabase() = runTest {
        coEvery { source.getAppById("notes") } returns null

        try {
            repository.refreshAppDetails("notes")
            fail("Expected AppDetailsNotFoundException")
        } catch (_: AppDetailsNotFoundException) {
            coVerify(exactly = 0) { dao.saveDetails(any()) }
        }
    }

    @Test
    fun networkFailureDoesNotOverwriteDatabase() = runTest {
        coEvery { source.getAppById("notes") } throws IOException("Offline")

        try {
            repository.refreshAppDetails("notes")
            fail("Expected IOException")
        } catch (_: IOException) {
            coVerify(exactly = 0) { dao.saveDetails(any()) }
        }
    }

    @Test
    fun toggleUsesTransactionalDaoOperation() = runTest {
        coEvery { dao.toggleWishlist("notes") } returns Unit

        repository.toggleWishlist("notes")

        coVerify(exactly = 1) { dao.toggleWishlist("notes") }
    }

    private companion object {
        val ENTITY = AppDetailsEntity(
            "notes", "Заметки", "Описание", "Инструменты", "icon",
            screenshotUrls = listOf("screen"),
            isInWishlist = true
        )
    }
}
