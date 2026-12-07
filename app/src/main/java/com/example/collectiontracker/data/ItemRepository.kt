package com.example.collectiontracker.data

import com.example.collectiontracker.data.local.CollectionItem
import kotlinx.coroutines.flow.Flow

interface ItemRepository {
    fun getAllItemsStream(): Flow<List<CollectionItem>>
    fun getItemStream(id: Long): Flow<CollectionItem?>
    suspend fun getRandomItem(excludeId: Long = -1L): CollectionItem?
    suspend fun getItemCount(): Int
    suspend fun getTotalValue(): Double
    suspend fun insertItem(item: CollectionItem): Long
    suspend fun updateItem(item: CollectionItem)
    suspend fun deleteItem(item: CollectionItem)
}