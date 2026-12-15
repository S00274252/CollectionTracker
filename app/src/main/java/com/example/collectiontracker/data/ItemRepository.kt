package com.example.collectiontracker.data

import com.example.collectiontracker.data.local.CollectionItem
import kotlinx.coroutines.flow.Flow

/** Single source of truth for item data. ViewModels depend on this interface, so tests can use a fake */
interface ItemRepository {
    fun getAllItemsStream(): Flow<List<CollectionItem>>
    fun getItemStream(id: Long): Flow<CollectionItem?>
    // -1 = exclude nothing
    suspend fun getRandomItem(excludeId: Long = -1L): CollectionItem?
    suspend fun getItemCount(): Int
    suspend fun getTotalValue(): Double
    suspend fun insertItem(item: CollectionItem): Long
    suspend fun updateItem(item: CollectionItem)
    suspend fun deleteItem(item: CollectionItem)
}