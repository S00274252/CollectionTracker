package com.example.collectiontracker.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.collectiontracker.CollectionTrackerApp
import com.example.collectiontracker.ui.screens.detail.ItemDetailViewModel
import com.example.collectiontracker.ui.screens.edit.AddEditItemViewModel
import com.example.collectiontracker.ui.screens.list.CollectionListViewModel
import com.example.collectiontracker.ui.screens.camera.CameraViewModel
import com.example.collectiontracker.ui.screens.settings.SettingsViewModel

/** Builds every ViewModel with its dependencies (manual dependency injection) */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            CollectionListViewModel(collectionTrackerApp().container.itemRepository)
        }
        initializer {
            // createSavedStateHandle gives the ViewModel the navigation arguments (itemId)
            ItemDetailViewModel(
                createSavedStateHandle(),
                collectionTrackerApp().container.itemRepository
            )
        }
        initializer {
            AddEditItemViewModel(
                createSavedStateHandle(),
                collectionTrackerApp().container.itemRepository
            )
        }
        initializer {
            CameraViewModel(collectionTrackerApp())
        }
        initializer {
            MainViewModel(collectionTrackerApp().container.settingsRepository)
        }
        initializer {
            SettingsViewModel(
                collectionTrackerApp().container.settingsRepository,
                collectionTrackerApp().container.summaryScheduler
            )
        }
    }
}

/** Gets the Application so each initializer can reach the AppContainer */
fun CreationExtras.collectionTrackerApp(): CollectionTrackerApp =
    this[AndroidViewModelFactory.APPLICATION_KEY] as CollectionTrackerApp