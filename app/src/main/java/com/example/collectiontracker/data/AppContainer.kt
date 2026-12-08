package com.example.collectiontracker.data

import android.content.Context
import com.example.collectiontracker.data.local.AppDatabase

/** Shared objects, created once and reused */
interface AppContainer {
    val itemRepository: ItemRepository
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    override val itemRepository: ItemRepository by lazy {
        OfflineItemRepository(AppDatabase.getDatabase(context).itemDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(context)
    }
}