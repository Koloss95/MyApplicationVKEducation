package com.example.myapplicationvkeducation.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.myapplicationvkeducation.domain.repository.AppsRepository
import com.example.myapplicationvkeducation.presentation.navigation.AppDetailsDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.myapplicationvkeducation.domain.usecase.GetSimilarAppsUseCase
import com.example.myapplicationvkeducation.domain.repository.AppDetailsRepository
import com.example.myapplicationvkeducation.domain.repository.AppDetailsNotFoundException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@HiltViewModel
class AppDetailsViewModel internal constructor(
    private val appId: String,
    private val repository: AppsRepository,
    private val getSimilarAppsUseCase: GetSimilarAppsUseCase,
    private val appDetailsRepository: AppDetailsRepository
) : ViewModel() {
    // Hilt получает id из навигации; обычные JVM-тесты передают id напрямую.
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        repository: AppsRepository,
        getSimilarAppsUseCase: GetSimilarAppsUseCase,
        appDetailsRepository: AppDetailsRepository
    ) : this(
        savedStateHandle.toRoute<AppDetailsDestination>().appId,
        repository,
        getSimilarAppsUseCase,
        appDetailsRepository
    )

    private val _uiState = MutableStateFlow(AppDetailsUiState(isLoading = true))
    val uiState: StateFlow<AppDetailsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var recommendationsJob: Job? = null
    private var observeDetailsJob: Job? = null

    private var installJob: Job? = null

    init {
        retry()
    }

    fun onInstallClick() {
        val state = _uiState.value

        if (state.app == null || state.isLoading || state.errorMessage != null){
            return
        }

        when (state.installState){
            InstallState.NotInstalled -> {
                _uiState.update {
                    it.copy(installState = InstallState.Installing(progress = 0))
                }

                installJob = viewModelScope.launch {
                    emulateInstall()
                }
            }

            is InstallState.Installing -> {
                installJob?.cancel()
                installJob = null

                _uiState.update {
                    it.copy(installState = InstallState.NotInstalled)
                }
            }

            InstallState.Installed -> Unit
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 5..100 step 5) {
            delay(150)

            _uiState.update {
                it.copy(
                    installState = InstallState.Installing(progress = progress)
                )
            }
        }

        _uiState.update {
            it.copy(installState = InstallState.Installed)
        }
    }

    fun retry() {
        if (loadJob?.isActive == true) return

        recommendationsJob?.cancel()
        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }
        if (observeDetailsJob?.isActive != true) {
            observeAppDetails()
        }

        loadJob = viewModelScope.launch {
            try {
                // Успешные данные попадут в uiState только через подписку на Room.
                appDetailsRepository.refreshAppDetails(appId)
                retryRecommendations()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: AppDetailsNotFoundException) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Приложение не найдено")
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Не удалось загрузить приложение. Проверьте подключение и попробуйте ещё раз."
                    )
                }
            }
        }
    }

    fun retryRecommendations() {
        if (_uiState.value.app == null || recommendationsJob?.isActive == true) return
        recommendationsJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isRecommendationsLoading = true, recommendationsError = null)
            }
            try {
                val apps = repository.getApps()
                _uiState.update { state ->
                    state.copy(
                        similarApps = getSimilarAppsUseCase.execute(
                            apps = apps,
                            currentAppId = appId
                        ),
                        showcaseApps = apps,
                        isRecommendationsLoading = false
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isRecommendationsLoading = false,
                        recommendationsError = "Не удалось загрузить подборки приложений."
                    )
                }
            }
        }
    }

    private fun observeAppDetails() {
        observeDetailsJob = appDetailsRepository.observeAppDetails(appId)
            .onEach { app ->
                val isFirstContent = _uiState.value.app == null
                _uiState.update {
                    it.copy(
                        app = app,
                        isInWishlist = app.isInWishlist,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                if (isFirstContent) retryRecommendations()
            }
            .catch {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Не удалось прочитать данные приложения. Попробуйте ещё раз."
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun toggleWishlist() {
        val state = _uiState.value

        if (
            state.app == null ||
            state.isLoading ||
            state.errorMessage != null ||
            state.isWishlistSaving
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isWishlistSaving = true,
                wishlistSaveErrorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                appDetailsRepository.toggleWishlist(appId)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        wishlistSaveErrorMessage = "Не удалось сохранить отметку. Попробуйте ещё раз."
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isWishlistSaving = false)
                }
            }
        }
    }
}
