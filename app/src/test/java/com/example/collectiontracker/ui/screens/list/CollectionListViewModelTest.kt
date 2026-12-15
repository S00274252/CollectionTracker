package com.example.collectiontracker.ui.screens.list

import com.example.collectiontracker.data.local.DemoData
import com.example.collectiontracker.testutil.FakeItemRepository
import com.example.collectiontracker.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
/** Tests the List ViewModel (search, totals, shuffle) with a fake repository */
class CollectionListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeItemRepository
    private lateinit var viewModel: CollectionListViewModel

    @Before
    fun setUp() {
        repository = FakeItemRepository()
        viewModel = CollectionListViewModel(repository)
    }

    /** uiState uses WhileSubscribed: it only updates while someone collects it */
    private fun TestScope.startCollectingUiState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    @Test
    fun initialState_isLoading() {
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun addDemoItems_updatesCountAndTotal() = runTest {
        startCollectingUiState()

        viewModel.addDemoItems()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(DemoData.items.size, state.totalCount)
        assertEquals(DemoData.items.sumOf { it.value }, state.totalValue, 0.001)
    }

    @Test
    fun search_filtersCaseInsensitive_keepsTotal() = runTest {
        startCollectingUiState()
        viewModel.addDemoItems()

        viewModel.onSearchQueryChange("LEGO")   // uppercase on purpose

        val state = viewModel.uiState.value
        assertEquals(1, state.items.size)
        assertTrue(state.items.first().name.contains("Millennium"))
        assertEquals(DemoData.items.size, state.totalCount)   // summary still shows the whole collection
    }

    @Test
    fun showRandomItem_neverRepeatsCurrentItem() {
        viewModel.addDemoItems()

        // Shuffle many times: each new pick must differ from the one before
        repeat(20) {
            val before = viewModel.randomItem.value
            viewModel.showRandomItem()
            val after = viewModel.randomItem.value

            assertNotNull(after)
            if (before != null) assertNotEquals(before.id, after!!.id)
        }
    }

    @Test
    fun dismissRandomItem_closesSheet() {
        viewModel.addDemoItems()
        viewModel.showRandomItem()

        viewModel.dismissRandomItem()

        assertNull(viewModel.randomItem.value)
    }
}