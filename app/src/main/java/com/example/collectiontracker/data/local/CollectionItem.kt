package com.example.collectiontracker.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class CollectionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val category: String,

    @ColumnInfo(name = "item_value")
    val value: Double,

    val condition: ItemCondition,

   @ColumnInfo(name = "photo_path")
    val photoPath: String? = null,

    val notes: String = "",

    @ColumnInfo(name = "date_added")
    val dateAdded: Long = System.currentTimeMillis()
)