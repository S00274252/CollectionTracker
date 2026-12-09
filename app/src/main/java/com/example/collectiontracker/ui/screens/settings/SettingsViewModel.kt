package com.example.collectiontracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.collectiontracker.data.SettingsRepository
import com.example.collectiontracker.data.UserSettings
import com.example.collectiontracker.ui.theme.ThemeMode
import com.example.collectiontracker.work.SummaryScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel for the settings screen, reads and changes the saved settings */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val summaryScheduler: SummaryScheduler
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    /** When WorkManager will next run the weekly summary */
    val nextSummaryTime: StateFlow<Long?> = summaryScheduler.nextRunTime.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setHideValuesWhenCovered(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHideValuesWhenCovered(enabled) }
    }

    /**  the user switches the weekly summary on or off.
     * Saves the choice and schedules or cancels the background work
     **/
    fun setWeeklySummaryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setWeeklySummaryEnabled(enabled)
            if (enabled) summaryScheduler.scheduleWeekly() else summaryScheduler.cancel()
        }
    }

    /** Runs the worker once immediately */
    fun sendSummaryNow() {
        summaryScheduler.runNow()
    }
}