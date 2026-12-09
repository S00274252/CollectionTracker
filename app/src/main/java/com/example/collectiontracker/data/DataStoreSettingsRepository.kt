package com.example.collectiontracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.collectiontracker.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** One DataStore file for the whole app ("user_settings.preferences_pb").*/
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

/** Settings saved with Jetpack DataStore.*/
class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    // Typed keys - a key can only ever hold one type of value.
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HIDE_VALUES_WHEN_COVERED = booleanPreferencesKey("hide_values_when_covered")
        val WEEKLY_SUMMARY_ENABLED = booleanPreferencesKey("weekly_summary_enabled")
    }

    override val settings: Flow<UserSettings> = context.settingsDataStore.data
        // If the file can't be read fall back to defaults
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            UserSettings(
                // Enums are saved by name
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { saved -> ThemeMode.entries.firstOrNull { it.name == saved } }
                    ?: ThemeMode.SYSTEM,
                hideValuesWhenCovered = prefs[Keys.HIDE_VALUES_WHEN_COVERED] ?: true,
                weeklySummaryEnabled = prefs[Keys.WEEKLY_SUMMARY_ENABLED] ?: false
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setHideValuesWhenCovered(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.HIDE_VALUES_WHEN_COVERED] = enabled }
    }

    override suspend fun setWeeklySummaryEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.WEEKLY_SUMMARY_ENABLED] = enabled }
    }
}