package com.example.collectiontracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY date_added DESC")
    fun getAllItems(): Flow<List<CollectionItem>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun getItem(id: Long): Flow<CollectionItem?>

    @Query("SELECT * FROM items WHERE id != :excludeId ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomItem(excludeId: Long): CollectionItem?

    @Query("SELECT COUNT(*) FROM items")
    suspend fun getItemCount(): Int

    @Query("SELECT COALESCE(SUM(item_value), 0) FROM items")
    suspend fun getTotalValue(): Double

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: CollectionItem): Long

    @Update
    suspend fun update(item: CollectionItem)

    @Delete
    suspend fun delete(item: CollectionItem)
}