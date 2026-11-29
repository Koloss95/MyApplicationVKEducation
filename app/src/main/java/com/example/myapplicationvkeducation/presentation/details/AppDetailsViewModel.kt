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
import com.example.myapplicationvkeducation.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.first

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AppsRepository,
    private val getSimilarAppsUseCase: GetSimilarAppsUseCase,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {
    private val appId = savedStateHandle.toRoute<AppDetailsDestination>().appId
    private val _uiState = MutableStateFlow(AppDetailsUiState(isLoading = true))
    val uiState: StateFlow<AppDetailsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var recommendationsJob: Job? = null

    private var installJob: Job? = null

    init {
        observeFavorite()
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

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val app = repository.getAppById(appId)

                _uiState.update {
                    it.copy(
                        app = app,
                        isLoading = false,
                        errorMessage = null
                    )
                }

                if (app != null) retryRecommendations()
            } catch (exception: CancellationException) {
                throw exception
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

    private fun observeFavorite() {
        favoritesRepository.observeFavorite(appId)
            .onEach { isFavorite ->
                _uiState.update {
                    it.copy(
                        isFavorite = isFavorite,
                        isFavoriteLoading = false,
                        favoriteErrorMessage = null
                    )
                }
            }
            .catch {
                _uiState.update {
                    it.copy(
                        isFavoriteLoading = false,
                        favoriteErrorMessage = "Не удалось загрузить отметку «Понравилось»."
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun onFavoriteClick() {
        val state = _uiState.value

        if (
            state.app == null ||
            state.isLoading ||
            state.errorMessage != null ||
            state.isFavoriteLoading ||
            state.isFavoriteSaving ||
            state.favoriteErrorMessage != null
        ) {
            return
        }

        val newValue = !state.isFavorite

        _uiState.update {
            it.copy(
                isFavoriteSaving = true,
                favoriteSaveErrorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                favoritesRepository.setFavorite(
                    appId = appId,
                    isFavorite = newValue
                )

                uiState.first {
                    it.isFavorite == newValue ||
                            it.favoriteErrorMessage != null
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        favoriteSaveErrorMessage = "Не удалось сохранить отметку. Попробуйте ещё раз."
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isFavoriteSaving = false)
                }
            }
        }
    }
}
