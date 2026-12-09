package com.example.collectiontracker.data

import com.example.collectiontracker.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow

/** All user settings in one immutable object */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hideValuesWhenCovered: Boolean = true,
    /** Off by default */
    val weeklySummaryEnabled: Boolean = false
)
/** Reads and writes user settings */
interface SettingsRepository {
    // Emits the current settings
    val settings: Flow<UserSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setHideValuesWhenCovered(enabled: Boolean)
    suspend fun setWeeklySummaryEnabled(enabled: Boolean)
}