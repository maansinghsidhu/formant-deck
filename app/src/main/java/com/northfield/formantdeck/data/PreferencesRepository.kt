package com.northfield.formantdeck.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val debugProPreviewEnabled: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val selectedVowelId: String = "v_i_long",
    val activeDeckTitle: String = "Core Vowel & Contrast Studio",
)

private val Context.formantDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "formant_deck_preferences",
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview_enabled")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val SELECTED_VOWEL_ID = stringPreferencesKey("selected_vowel_id")
        val ACTIVE_DECK_TITLE = stringPreferencesKey("active_deck_title")
    }

    val preferencesFlow: Flow<UserPreferences> = context.formantDataStore.data.map { prefs ->
        mapPreferences(prefs)
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        mapPreferences(context.formantDataStore.data.first())
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.formantDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.formantDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.formantDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        withContext(Dispatchers.IO) {
            context.formantDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.6f, 1.2f) }
        }
    }

    suspend fun setSelectedVowelId(vowelId: String) {
        withContext(Dispatchers.IO) {
            context.formantDataStore.edit { it[Keys.SELECTED_VOWEL_ID] = vowelId }
        }
    }

    suspend fun setActiveDeckTitle(title: String) {
        withContext(Dispatchers.IO) {
            context.formantDataStore.edit { it[Keys.ACTIVE_DECK_TITLE] = title.take(80) }
        }
    }

    private fun mapPreferences(prefs: Preferences): UserPreferences {
        val theme = prefs[Keys.THEME_MODE]?.let { raw ->
            ThemeMode.entries.firstOrNull { it.name == raw }
        } ?: ThemeMode.SYSTEM
        return UserPreferences(
            themeMode = theme,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            debugProPreviewEnabled = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            playbackSpeed = (prefs[Keys.PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.6f, 1.2f),
            selectedVowelId = prefs[Keys.SELECTED_VOWEL_ID] ?: "v_i_long",
            activeDeckTitle = prefs[Keys.ACTIVE_DECK_TITLE] ?: "Core Vowel & Contrast Studio",
        )
    }
}
