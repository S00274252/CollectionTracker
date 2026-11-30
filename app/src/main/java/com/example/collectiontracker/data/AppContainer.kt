package com.example.collectiontracker.data

import android.content.Context
import com.example.collectiontracker.data.local.AppDatabase
interface AppContainer {
    val itemRepository: ItemRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val itemRepository: ItemRepository by lazy {
        OfflineItemRepository(AppDatabase.getDatabase(context).itemDao())
    }
}