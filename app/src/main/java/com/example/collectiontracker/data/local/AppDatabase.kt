package com.example.collectiontracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** The Room database. Lists every entity (table) and gives access to the DAOs */
@Database(
    entities = [CollectionItem::class],
    version = 1,   // bump when the entity changes
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun itemDao(): ItemDao

    companion object {
        // @Volatile - every thread always sees the latest value
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Singleton - only one database instance for the whole app. synchronized stops two threads creating it */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,   // app context, never an Activity (avoids memory leaks)
                    AppDatabase::class.java,
                    "collection_tracker.db"
                )
                    // During development - if the version changes, wipe and recreate
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}