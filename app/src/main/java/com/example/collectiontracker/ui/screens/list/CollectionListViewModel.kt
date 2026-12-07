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

data class CollectionListUiState(
    val items: List<CollectionItem> = emptyList(),   // after search filtering
    val totalCount: Int = 0,                          // whole collection, not filtered
    val totalValue: Double = 0.0,
    val isLoading: Boolean = true
)

class CollectionListViewModel(
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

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
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CollectionListUiState()   // isLoading = true until Room answers
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private val _randomItem = MutableStateFlow<CollectionItem?>(null)

    val randomItem: StateFlow<CollectionItem?> = _randomItem.asStateFlow()

    fun showRandomItem() {
        viewModelScope.launch {
            val current = _randomItem.value
            val next = itemRepository.getRandomItem(excludeId = current?.id ?: -1L)
            _randomItem.value = next ?: current
        }
    }

    fun dismissRandomItem() {
        _randomItem.value = null
    }

    fun addDemoItems() {
        viewModelScope.launch {
            DemoData.items.forEach { itemRepository.insertItem(it) }
        }
    }
}