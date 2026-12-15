package com.example.collectiontracker.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Tests the real Room DAO and SQL queries on the device */
@RunWith(AndroidJUnit4::class)
class ItemDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: ItemDao

    private val card = CollectionItem(
        name = "Charizard", category = "Trading cards", value = 350.0,
        condition = ItemCondition.GOOD, dateAdded = 1_000L
    )
    private val lego = CollectionItem(
        name = "Falcon", category = "Lego", value = 800.0,
        condition = ItemCondition.MINT, dateAdded = 2_000L
    )

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // In-memory database - empty for every test, never touches the real collection
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()   // fine in tests only
            .build()
        dao = database.itemDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndGetAll_newestFirst() = runTest {
        dao.insert(card)
        dao.insert(lego)

        val all = dao.getAllItems().first()

        assertEquals(listOf("Falcon", "Charizard"), all.map { it.name })   // ORDER BY date_added DESC
    }

    @Test
    fun insert_generatesId_storesEnum() = runTest {
        val id = dao.insert(card)

        val loaded = dao.getItem(id).first()

        assertEquals("Charizard", loaded?.name)
        assertEquals(ItemCondition.GOOD, loaded?.condition)   // enum saved and read back
    }

    @Test
    fun update_overwritesRow() = runTest {
        val id = dao.insert(card)

        dao.update(card.copy(id = id, value = 400.0))

        assertEquals(400.0, dao.getItem(id).first()!!.value, 0.001)
    }

    @Test
    fun delete_removesRow() = runTest {
        val id = dao.insert(card)

        dao.delete(card.copy(id = id))

        assertNull(dao.getItem(id).first())
    }

    @Test
    fun countAndTotal_emptyAndFilled() = runTest {
        assertEquals(0, dao.getItemCount())
        assertEquals(0.0, dao.getTotalValue(), 0.001)   // COALESCE turns NULL into 0

        dao.insert(card)
        dao.insert(lego)

        assertEquals(2, dao.getItemCount())
        assertEquals(1_150.0, dao.getTotalValue(), 0.001)
    }

    @Test
    fun getRandomItem_excludesGivenId() = runTest {
        val cardId = dao.insert(card)
        val legoId = dao.insert(lego)

        // Excluding the card must always return the Lego
        repeat(10) {
            assertEquals(legoId, dao.getRandomItem(excludeId = cardId)?.id)
        }

        // Only one item left and it's excluded - nothing to return
        dao.delete(lego.copy(id = legoId))
        assertNull(dao.getRandomItem(excludeId = cardId))
    }
}