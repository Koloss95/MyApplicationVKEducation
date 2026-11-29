package com.example.myapplicationvkeducation.presentation.details

import androidx.lifecycle.ViewModelStore
import com.example.myapplicationvkeducation.domain.model.AppInfo
import com.example.myapplicationvkeducation.domain.repository.AppDetailsNotFoundException
import com.example.myapplicationvkeducation.domain.repository.AppDetailsRepository
import com.example.myapplicationvkeducation.domain.repository.AppsRepository
import com.example.myapplicationvkeducation.domain.usecase.GetSimilarAppsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppDetailsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var store: ViewModelStore
    private lateinit var details: FakeDetailsRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        store = ViewModelStore()
        details = FakeDetailsRepository()
    }

    @After
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun successfulRefreshDoesNotSetContentWithoutDatabaseEmission() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()

        assertNull(viewModel.uiState.value.app)
        assertTrue(viewModel.uiState.value.isLoading)

        details.updates.emit(APP.copy(isInWishlist = true))
        runCurrent()

        assertEquals(APP.copy(isInWishlist = true), viewModel.uiState.value.app)
        assertTrue(viewModel.uiState.value.isInWishlist)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun clickChangesIconOnlyAfterDatabaseEmission() = runTest(dispatcher) {
        details.updates.emit(APP)
        val viewModel = createViewModel()
        runCurrent()

        viewModel.toggleWishlist()
        runCurrent()

        assertEquals(1, details.toggleCalls)
        assertFalse(viewModel.uiState.value.isInWishlist)

        details.updates.emit(APP.copy(isInWishlist = true))
        runCurrent()

        assertTrue(viewModel.uiState.value.isInWishlist)
    }

    @Test
    fun failedWriteKeepsPreviousWishlistAndAllowsRetry() = runTest(dispatcher) {
        details.updates.emit(APP)
        details.onToggle = { throw IOException("Disk failure") }
        val viewModel = createViewModel()
        runCurrent()

        viewModel.toggleWishlist()
        runCurrent()

        assertFalse(viewModel.uiState.value.isInWishlist)
        assertFalse(viewModel.uiState.value.isWishlistSaving)
        assertNotNull(viewModel.uiState.value.wishlistSaveErrorMessage)

        details.onToggle = { details.updates.emit(APP.copy(isInWishlist = true)) }
        viewModel.toggleWishlist()
        runCurrent()

        assertTrue(viewModel.uiState.value.isInWishlist)
        assertNull(viewModel.uiState.value.wishlistSaveErrorMessage)
    }

    @Test
    fun repeatedClickIsIgnoredWhileWriteIsRunning() = runTest(dispatcher) {
        val writeFinished = CompletableDeferred<Unit>()
        details.updates.emit(APP)
        details.onToggle = { writeFinished.await() }
        val viewModel = createViewModel()
        runCurrent()

        viewModel.toggleWishlist()
        viewModel.toggleWishlist()
        runCurrent()

        assertEquals(1, details.toggleCalls)
        assertTrue(viewModel.uiState.value.isWishlistSaving)

        writeFinished.complete(Unit)
        runCurrent()
        assertFalse(viewModel.uiState.value.isWishlistSaving)
    }

    @Test
    fun retryRestartsFailedDatabaseObservation() = runTest(dispatcher) {
        details.failObservation = true
        val viewModel = createViewModel()
        runCurrent()
        assertNotNull(viewModel.uiState.value.errorMessage)

        details.failObservation = false
        details.updates.emit(APP.copy(isInWishlist = true))
        viewModel.retry()
        runCurrent()

        assertEquals(2, details.observations)
        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.isInWishlist)
    }

    @Test
    fun missingAppIsReportedInsteadOfEndlessLoading() = runTest(dispatcher) {
        details.onRefresh = { throw AppDetailsNotFoundException() }
        val viewModel = createViewModel()
        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Приложение не найдено", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun clearingViewModelCancelsWriteWithoutShowingSaveError() = runTest(dispatcher) {
        details.updates.emit(APP)
        details.onToggle = { awaitCancellation() }
        val viewModel = createViewModel()
        runCurrent()
        viewModel.toggleWishlist()
        runCurrent()

        store.clear()
        runCurrent()

        assertFalse(viewModel.uiState.value.isWishlistSaving)
        assertNull(viewModel.uiState.value.wishlistSaveErrorMessage)
    }

    private fun createViewModel(): AppDetailsViewModel {
        val catalog = mockk<AppsRepository>()
        coEvery { catalog.getApps() } returns emptyList()
        return AppDetailsViewModel(
            APP.id,
            catalog,
            GetSimilarAppsUseCase(),
            details
        ).also { store.put("details", it) }
    }

    private class FakeDetailsRepository : AppDetailsRepository {
        val updates = MutableSharedFlow<AppInfo>(replay = 1)
        var observations = 0
        var failObservation = false
        var toggleCalls = 0
        var onRefresh: suspend () -> Unit = {}
        var onToggle: suspend () -> Unit = {}

        override fun observeAppDetails(id: String): Flow<AppInfo> {
            observations++
            return if (failObservation) {
                flow { throw IOException("Cannot read database") }
            } else {
                updates
            }
        }

        override suspend fun refreshAppDetails(id: String) = onRefresh()

        override suspend fun toggleWishlist(id: String) {
            toggleCalls++
            onToggle()
        }
    }

    private companion object {
        val APP = AppInfo("notes", "Заметки", "Описание", "Инструменты", "icon")
    }
}
