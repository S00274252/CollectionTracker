package com.example.collectiontracker.data

import android.content.Context
import com.example.collectiontracker.data.local.AppDatabase
import com.example.collectiontracker.work.SummaryScheduler
import com.example.collectiontracker.work.WorkManagerSummaryScheduler

/** Shared objects, created once and reused */
interface AppContainer {
    val itemRepository: ItemRepository
    val settingsRepository: SettingsRepository
    val summaryScheduler: SummaryScheduler
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    override val itemRepository: ItemRepository by lazy {
        OfflineItemRepository(AppDatabase.getDatabase(context).itemDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(context)
    }

    override val summaryScheduler: SummaryScheduler by lazy {
        WorkManagerSummaryScheduler(context)
    }
}