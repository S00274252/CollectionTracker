package com.example.collectiontracker.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.collectiontracker.data.ItemRepository
import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.ui.navigation.Screen
import com.example.collectiontracker.data.PhotoStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The only 3 states of the Detail screen, when must handle all of them */
sealed interface ItemDetailUiState {
    data object Loading : ItemDetailUiState
    data class Success(val item: CollectionItem) : ItemDetailUiState
    data object NotFound : ItemDetailUiState
}

/** ViewModel for the Detail screen (READ + DELETE). savedStateHandle holds the navigation arguments */
class ItemDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val itemRepository: ItemRepository
) : ViewModel() {
    // Crash early with a clear message if the route has no ID
    private val itemId: Long = checkNotNull(savedStateHandle.get<Long>(Screen.ItemDetail.ARG_ITEM_ID)) {
        "ItemDetailViewModel needs an itemId argument"
    }
    // Live item from Room, updates by itself after an edit
    val uiState: StateFlow<ItemDetailUiState> =
        itemRepository.getItemStream(itemId)
            .map { item ->
                if (item != null) ItemDetailUiState.Success(item) else ItemDetailUiState.NotFound
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ItemDetailUiState.Loading
            )

    /** DELETE - suspend so the screen waits for it before navigating back */
    suspend fun deleteItem() {
        val current = uiState.value
        // Smart cast - inside this if Kotlin knows current has .item
        if (current is ItemDetailUiState.Success) {
            itemRepository.deleteItem(current.item)
            PhotoStorage.deletePhoto(current.item.photoPath)   // remove the file too
        }
    }
}