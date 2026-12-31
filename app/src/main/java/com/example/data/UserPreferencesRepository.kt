package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.phrasebookDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "phrasebook_prefs",
)

data class UserPreferences(
    val favoriteIds: Set<String> = emptySet(),
    val isSlowSpeed: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        val SLOW_SPEED = booleanPreferencesKey("slow_speed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val preferencesFlow: Flow<UserPreferences> = context.phrasebookDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val mode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM)
            UserPreferences(
                favoriteIds = prefs[Keys.FAVORITE_IDS] ?: emptySet(),
                isSlowSpeed = prefs[Keys.SLOW_SPEED] ?: false,
                themeMode = mode,
            )
        }

    suspend fun toggleFavorite(phraseId: String) {
        context.phrasebookDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(phraseId)) {
                current.remove(phraseId)
            }
            prefs[Keys.FAVORITE_IDS] = current
        }
    }

    suspend fun setSlowSpeed(enabled: Boolean) {
        context.phrasebookDataStore.edit { prefs ->
            prefs[Keys.SLOW_SPEED] = enabled
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.phrasebookDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
