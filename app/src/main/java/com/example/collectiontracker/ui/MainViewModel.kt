package com.example.collectiontracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.collectiontracker.data.SettingsRepository
import com.example.collectiontracker.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Activity-level ViewModel: app-wide settings that affect every screen */
class MainViewModel(settingsRepository: SettingsRepository) : ViewModel() {
    val settings: StateFlow<UserSettings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        // start reading straight away so the saved theme loads as early as possible
        started = SharingStarted.Eagerly,
        initialValue = UserSettings()
    )
}