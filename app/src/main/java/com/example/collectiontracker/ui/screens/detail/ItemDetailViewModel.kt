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

sealed interface ItemDetailUiState {
    data object Loading : ItemDetailUiState
    data class Success(val item: CollectionItem) : ItemDetailUiState
    data object NotFound : ItemDetailUiState
}

class ItemDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val itemId: Long = checkNotNull(savedStateHandle.get<Long>(Screen.ItemDetail.ARG_ITEM_ID)) {
        "ItemDetailViewModel needs an itemId argument"
    }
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

    suspend fun deleteItem() {
        val current = uiState.value
        if (current is ItemDetailUiState.Success) {
            itemRepository.deleteItem(current.item)
            PhotoStorage.deletePhoto(current.item.photoPath)   // remove the file too
        }
    }
}