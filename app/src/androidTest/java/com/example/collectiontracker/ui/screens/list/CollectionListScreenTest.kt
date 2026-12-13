package com.example.collectiontracker.ui.screens.list

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.collectiontracker.data.local.DemoData
import com.example.collectiontracker.ui.theme.CollectionTrackerTheme
import com.example.collectiontracker.ui.util.HIDDEN_VALUE
import com.example.collectiontracker.ui.util.LocalHideValues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** UI tests for the List screen */
class CollectionListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val items = DemoData.items.mapIndexed { index, item -> item.copy(id = index + 1L) }

    private val loadedState = CollectionListUiState(
        items = items,
        totalCount = items.size,
        totalValue = items.sumOf { it.value },
        isLoading = false
    )

    /** Shortcut - show the list with a given state and callbacks. */
    private fun showList(
        state: CollectionListUiState = loadedState,
        searchQuery: String = "",
        onItemClick: (Long) -> Unit = {},
        onLoadDemoItems: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            CollectionTrackerTheme {
                CollectionListContent(
                    uiState = state,
                    searchQuery = searchQuery,
                    onSearchQueryChange = {},
                    onItemClick = onItemClick,
                    onAddClick = {},
                    onSettingsClick = {},
                    onLoadDemoItems = onLoadDemoItems
                )
            }
        }
    }

    @Test
    fun loadedList_showsItems() {
        showList()
        composeTestRule.onNodeWithText("Charizard Holo 1st Edition").assertIsDisplayed()
        composeTestRule.onNodeWithText("Air Jordan 1 Chicago").assertIsDisplayed()
    }

    @Test
    fun clickingItem_reportsItsId() {
        var clickedId: Long? = null
        showList(onItemClick = { clickedId = it })

        composeTestRule.onNodeWithText("Charizard Holo 1st Edition").performClick()

        assertEquals(1L, clickedId)
    }

    @Test
    fun emptyCollection_loadDemoButtonWorks() {
        var loadClicked = false
        showList(
            state = CollectionListUiState(isLoading = false),
            onLoadDemoItems = { loadClicked = true }
        )

        composeTestRule.onNodeWithText("Your collection is empty").assertIsDisplayed()
        composeTestRule.onNodeWithText("Load demo items").performClick()

        assertTrue(loadClicked)
    }

    @Test
    fun searchWithNoMatches_showsMessage() {
        showList(
            state = loadedState.copy(items = emptyList()),
            searchQuery = "xyz"
        )
        composeTestRule.onNodeWithText("No items match \"xyz\"").assertIsDisplayed()
    }

    @Test
    fun privacyMode_masksAllValues() {
        // Simulate the proximity sensor being covered
        composeTestRule.setContent {
            CollectionTrackerTheme {
                CompositionLocalProvider(LocalHideValues provides true) {
                    CollectionListContent(
                        uiState = loadedState, searchQuery = "",
                        onSearchQueryChange = {}, onItemClick = {}, onAddClick = {},
                        onSettingsClick = {}, onLoadDemoItems = {}
                    )
                }
            }
        }

        composeTestRule.onAllNodesWithText(HIDDEN_VALUE).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Values hidden").assertIsDisplayed()   // lock icon
    }
}