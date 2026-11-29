package com.example.myapplicationvkeducation.presentation.details

import com.example.myapplicationvkeducation.domain.model.AppInfo

data class AppDetailsUiState(
    val app: AppInfo? = null,
    val similarApps: List<AppInfo> = emptyList(),
    val showcaseApps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRecommendationsLoading: Boolean = false,
    val recommendationsError: String? = null,
    val installState: InstallState = InstallState.NotInstalled,
    val isFavorite: Boolean = false,
    val isFavoriteLoading: Boolean = true,
    val favoriteErrorMessage: String? = null,
    val isFavoriteSaving: Boolean = false,
    val favoriteSaveErrorMessage: String? = null
)
