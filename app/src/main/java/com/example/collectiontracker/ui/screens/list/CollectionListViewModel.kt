package com.example.collectiontracker.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.collectiontracker.data.ItemRepository
import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.data.local.DemoData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Everything the List screen needs to draw itself, in one immutable object */
data class CollectionListUiState(
    val items: List<CollectionItem> = emptyList(),   // after search filtering
    val totalCount: Int = 0,                          // whole collection, not filtered
    val totalValue: Double = 0.0,
    val isLoading: Boolean = true
)

/** ViewModel for the List screen. Survives rotation so the list and search text are kept */
class CollectionListViewModel(
    private val itemRepository: ItemRepository
) : ViewModel() {
    // Private + mutable inside, public + read-only outside
    private val _searchQuery = MutableStateFlow("")

    // Exposed separately so the text field updates instantly (no cursor jumps)
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // combine - runs again whenever the Room items OR the search text change
    val uiState: StateFlow<CollectionListUiState> =
        combine(itemRepository.getAllItemsStream(), _searchQuery) { allItems, query ->
            val filtered = if (query.isBlank()) {
                allItems
            } else {
                allItems.filter { item ->
                    item.name.contains(query, ignoreCase = true) ||
                            item.category.contains(query, ignoreCase = true)
                }
            }
            CollectionListUiState(
                items = filtered,
                totalCount = allItems.size,
                totalValue = allItems.sumOf { it.value },
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            // Keep listening 5 s after the screen stops watching, enough to survive a rotation
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CollectionListUiState()   // isLoading = true until Room answers
        )

    /** Event - the user typed in the search bar */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    // Shake to shuffle

    private val _randomItem = MutableStateFlow<CollectionItem?>(null)

    // Item shown in the random pick sheet, null = sheet closed
    val randomItem: StateFlow<CollectionItem?> = _randomItem.asStateFlow()

    /** Event - phone shaken or shuffle tapped. Never shows the same item twice in a row */
    fun showRandomItem() {
        viewModelScope.launch {
            val current = _randomItem.value
            val next = itemRepository.getRandomItem(excludeId = current?.id ?: -1L)
            _randomItem.value = next ?: current   // only one item - keep showing it
        }
    }

    /** Event - sheet closed */
    fun dismissRandomItem() {
        _randomItem.value = null
    }

    /** Event - insert the demo items (CREATE). The list updates itself through the Flow */
    fun addDemoItems() {
        viewModelScope.launch {
            DemoData.items.forEach { itemRepository.insertItem(it) }
        }
    }
}