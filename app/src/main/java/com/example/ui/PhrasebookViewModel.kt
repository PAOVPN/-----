package com.example.ui

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ads.InterstitialAdController
import com.example.data.PhraseRepository
import com.example.data.UserPreferencesRepository
import com.example.data.model.CategoryId
import com.example.data.model.PhraseCategory
import com.example.data.model.PhraseItem
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class AppDestination {
    data object Home : AppDestination()
    data class CategoryPhrases(val categoryId: CategoryId) : AppDestination()
    data object Search : AppDestination()
    data object Favorites : AppDestination()
}

data class PhrasebookUiState(
    val currentDestination: AppDestination = AppDestination.Home,
    val categories: List<PhraseCategory> = PhraseRepository.categories,
    val allPhrases: List<PhraseItem> = PhraseRepository.allPhrases,
    val favoriteIds: Set<String> = emptySet(),
    val isSlowSpeed: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val globalSearchQuery: String = "",
    val selectedSearchCategory: CategoryId? = null,
    val categorySearchQuery: String = "",
    val categoryClickCount: Int = 0,
) {
    val favoritePhrases: List<PhraseItem>
        get() = allPhrases.filter { it.id in favoriteIds }

    val totalPhraseCount: Int
        get() = allPhrases.size
}

class PhrasebookViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val interstitialController: InterstitialAdController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhrasebookUiState())
    val uiState: StateFlow<PhrasebookUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        favoriteIds = prefs.favoriteIds,
                        isSlowSpeed = prefs.isSlowSpeed,
                        themeMode = prefs.themeMode,
                    )
                }
            }
        }
    }

    fun selectTab(destination: AppDestination) {
        _uiState.update { state ->
            state.copy(
                currentDestination = destination,
                categorySearchQuery = if (destination !is AppDestination.CategoryPhrases) {
                    ""
                } else {
                    state.categorySearchQuery
                },
            )
        }
    }

    fun openCategory(categoryId: CategoryId, activity: Activity?) {
        val nextClickCount = _uiState.value.categoryClickCount + 1
        _uiState.update { it.copy(categoryClickCount = nextClickCount) }

        val navigateAction = {
            _uiState.update {
                it.copy(
                    currentDestination = AppDestination.CategoryPhrases(categoryId),
                    categorySearchQuery = "",
                )
            }
        }

        // Show interstitial ad on every 3rd category click (3, 6, 9, ...)
        if (nextClickCount % INTERSTITIAL_INTERVAL == 0) {
            interstitialController.showIfReady(activity) {
                navigateAction()
            }
        } else {
            navigateAction()
        }
    }

    fun navigateBackToHome() {
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.Home,
                categorySearchQuery = "",
            )
        }
    }

    fun toggleFavorite(phraseId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavorite(phraseId)
        }
    }

    fun toggleSlowSpeed() {
        val next = !_uiState.value.isSlowSpeed
        viewModelScope.launch {
            preferencesRepository.setSlowSpeed(next)
        }
    }

    fun toggleThemeMode(currentlyDark: Boolean) {
        val nextMode = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        viewModelScope.launch {
            preferencesRepository.setThemeMode(nextMode)
        }
    }

    fun updateGlobalSearchQuery(query: String) {
        _uiState.update { it.copy(globalSearchQuery = query) }
    }

    fun selectSearchCategoryFilter(categoryId: CategoryId?) {
        _uiState.update { it.copy(selectedSearchCategory = categoryId) }
    }

    fun updateCategorySearchQuery(query: String) {
        _uiState.update { it.copy(categorySearchQuery = query) }
    }

    fun filterPhrases(
        phrases: List<PhraseItem>,
        query: String,
        categoryFilter: CategoryId? = null,
    ): List<PhraseItem> {
        val trimmed = query.trim()
        return phrases.filter { item ->
            val matchesCategory = categoryFilter == null || item.categoryId == categoryFilter
            if (!matchesCategory) return@filter false
            if (trimmed.isEmpty()) return@filter true
            item.burmese.contains(trimmed, ignoreCase = true) ||
                item.thai.contains(trimmed, ignoreCase = true) ||
                item.phoneticMy.contains(trimmed, ignoreCase = true) ||
                item.english.contains(trimmed, ignoreCase = true)
        }
    }

    class Factory(
        private val preferencesRepository: UserPreferencesRepository,
        private val interstitialController: InterstitialAdController,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PhrasebookViewModel(preferencesRepository, interstitialController) as T
        }
    }

    companion object {
        const val INTERSTITIAL_INTERVAL = 3
    }
}
