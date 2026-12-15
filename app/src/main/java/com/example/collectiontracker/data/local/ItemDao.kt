package com.example.collectiontracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Every database operation the app needs. Room generates the implementation at build time */
@Dao
interface ItemDao {
    // READ - Flow emits again whenever the table changes

    /** All items, newest first. Used by the list screen */
    @Query("SELECT * FROM items ORDER BY date_added DESC")
    fun getAllItems(): Flow<List<CollectionItem>>

    /** One item by ID. Null if it was deleted */
    @Query("SELECT * FROM items WHERE id = :id")
    fun getItem(id: Long): Flow<CollectionItem?>

    /** Random item for shake-to-shuffle, skipping the one already shown */
    @Query("SELECT * FROM items WHERE id != :excludeId ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomItem(excludeId: Long): CollectionItem?

    /** Number of items, used by the weekly summary */
    @Query("SELECT COUNT(*) FROM items")
    suspend fun getItemCount(): Int

    /** Total value. COALESCE turns no rows (NULL) into 0 */
    @Query("SELECT COALESCE(SUM(item_value), 0) FROM items")
    suspend fun getTotalValue(): Double

    // CREATE - returns the new row's ID
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: CollectionItem): Long

    // UPDATE - matches the row by id
    @Update
    suspend fun update(item: CollectionItem)

    // DELETE
    @Delete
    suspend fun delete(item: CollectionItem)
}