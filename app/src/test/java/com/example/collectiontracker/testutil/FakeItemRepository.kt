package com.example.collectiontracker.testutil

import com.example.collectiontracker.data.ItemRepository
import com.example.collectiontracker.data.local.CollectionItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory stand-in for the Room repository, so ViewModel tests need no database */
class FakeItemRepository : ItemRepository {

    /** Public so tests can check exactly what was saved. */
    val items = MutableStateFlow<List<CollectionItem>>(emptyList())
    private var nextId = 1L

    override fun getAllItemsStream(): Flow<List<CollectionItem>> =
        items.map { list -> list.sortedByDescending { it.dateAdded } }

    override fun getItemStream(id: Long): Flow<CollectionItem?> =
        items.map { list -> list.find { it.id == id } }

    override suspend fun getRandomItem(excludeId: Long): CollectionItem? =
        items.value.filter { it.id != excludeId }.randomOrNull()

    override suspend fun getItemCount(): Int = items.value.size

    override suspend fun getTotalValue(): Double = items.value.sumOf { it.value }

    override suspend fun insertItem(item: CollectionItem): Long {
        val id = if (item.id == 0L) nextId++ else item.id   // like autoGenerate
        items.value = items.value + item.copy(id = id)
        return id
    }

    override suspend fun updateItem(item: CollectionItem) {
        items.value = items.value.map { if (it.id == item.id) item else it }
    }

    override suspend fun deleteItem(item: CollectionItem) {
        items.value = items.value.filterNot { it.id == item.id }
    }
}