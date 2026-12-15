package com.example.collectiontracker.data

import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.data.local.ItemDao
import kotlinx.coroutines.flow.Flow

/** Repository backed by the local Room database. Each function delegates to the DAO */
class OfflineItemRepository(private val itemDao: ItemDao) : ItemRepository {

    override fun getAllItemsStream(): Flow<List<CollectionItem>> = itemDao.getAllItems()

    override fun getItemStream(id: Long): Flow<CollectionItem?> = itemDao.getItem(id)

    override suspend fun getRandomItem(excludeId: Long): CollectionItem? = itemDao.getRandomItem(excludeId)

    override suspend fun getItemCount(): Int = itemDao.getItemCount()

    override suspend fun getTotalValue(): Double = itemDao.getTotalValue()

    override suspend fun insertItem(item: CollectionItem): Long = itemDao.insert(item)

    override suspend fun updateItem(item: CollectionItem) = itemDao.update(item)

    override suspend fun deleteItem(item: CollectionItem) = itemDao.delete(item)
}