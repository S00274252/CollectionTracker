package com.example.collectiontracker.ui.screens.edit

import androidx.lifecycle.SavedStateHandle
import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.data.local.ItemCondition
import com.example.collectiontracker.testutil.FakeItemRepository
import com.example.collectiontracker.testutil.MainDispatcherRule
import com.example.collectiontracker.ui.navigation.Screen
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Tests create and update through the ViewModel, using a fake repository. */
class AddEditItemViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeItemRepository

    @Before
    fun setUp() {
        repository = FakeItemRepository()
    }

    /** Builds the ViewModel the same way Navigation would: the ID in a SavedStateHandle */
    private fun createViewModel(itemId: Long = Screen.AddEditItem.NEW_ITEM_ID) =
        AddEditItemViewModel(
            SavedStateHandle(mapOf(Screen.AddEditItem.ARG_ITEM_ID to itemId)),
            repository
        )

    @Test
    fun saveEmptyForm_failsAndShowsErrors() = runTest {
        val viewModel = createViewModel()

        val saved = viewModel.saveItem()

        assertFalse(saved)
        assertTrue(viewModel.showErrors)
        assertTrue(viewModel.errors.hasErrors)
        assertTrue(repository.items.value.isEmpty())   // nothing written
    }

    @Test
    fun saveValidNewItem_insertsIt() = runTest {
        val viewModel = createViewModel()
        viewModel.updateForm(
            ItemFormState(name = "Pikachu", category = "Trading cards", value = "12,50", condition = ItemCondition.MINT)
        )

        val saved = viewModel.saveItem()

        assertTrue(saved)
        val stored = repository.items.value.single()
        assertEquals("Pikachu", stored.name)
        assertEquals(12.5, stored.value, 0.0001)
        assertEquals(ItemCondition.MINT, stored.condition)
    }

    @Test
    fun editMode_loadsExistingItemIntoForm() = runTest {
        val id = repository.insertItem(
            CollectionItem(name = "Old LP", category = "Vinyl", value = 10.0, condition = ItemCondition.FAIR)
        )

        val viewModel = createViewModel(itemId = id)

        assertFalse(viewModel.isNewItem)
        assertFalse(viewModel.isLoading)
        assertEquals("Old LP", viewModel.formState.name)
        assertEquals("10", viewModel.formState.value)
        assertEquals(ItemCondition.FAIR, viewModel.formState.condition)
    }

    @Test
    fun saveEdit_keepsIdAndDateAdded() = runTest {
        val id = repository.insertItem(
            CollectionItem(name = "Old LP", category = "Vinyl", value = 10.0, condition = ItemCondition.FAIR, dateAdded = 1000L)
        )
        val viewModel = createViewModel(itemId = id)

        viewModel.updateForm(viewModel.formState.copy(name = "New LP"))
        val saved = viewModel.saveItem()

        assertTrue(saved)
        val stored = repository.items.value.single()   // updated, NOT a second item
        assertEquals(id, stored.id)
        assertEquals("New LP", stored.name)
        assertEquals(1000L, stored.dateAdded)
    }

    @Test
    fun hasUnsavedChanges_onlyAfterEditing() {
        val viewModel = createViewModel()
        assertFalse(viewModel.hasUnsavedChanges)

        viewModel.updateForm(viewModel.formState.copy(name = "x"))
        assertTrue(viewModel.hasUnsavedChanges)
    }
}