package com.example.collectiontracker.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** One item in the collection = one row in the "items" table */
@Entity(tableName = "items")
data class CollectionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,   // 0 = let Room generate the ID

    val name: String,

    // e.g. Trading cards, Sneakers, Vinyl, Lego
    val category: String,

    // Value in euro. Column renamed to avoid clashing with SQL keywords
    @ColumnInfo(name = "item_value")
    val value: Double,

    val condition: ItemCondition,

    // Path to the CameraX photo, null = no photo yet
   @ColumnInfo(name = "photo_path")
    val photoPath: String? = null,

    val notes: String = "",

    // Timestamp in milliseconds, works on API 24
    @ColumnInfo(name = "date_added")
    val dateAdded: Long = System.currentTimeMillis()
)