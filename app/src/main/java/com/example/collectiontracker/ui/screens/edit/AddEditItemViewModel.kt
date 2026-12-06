package com.example.collectiontracker.ui.screens.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.collectiontracker.data.ItemRepository
import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.data.local.ItemCondition
import com.example.collectiontracker.ui.navigation.Screen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.collectiontracker.data.PhotoStorage

data class ItemFormState(
    val name: String = "",
    val category: String = "",
    val value: String = "",
    val condition: ItemCondition = ItemCondition.GOOD,
    val photoPath: String? = null,
    val notes: String = ""
)

data class FormErrors(
    val name: String? = null,
    val category: String? = null,
    val value: String? = null
) {
    val hasErrors: Boolean
        get() = name != null || category != null || value != null
}

fun String.toValueOrNull(): Double? = trim().replace(',', '.').toDoubleOrNull()

fun ItemFormState.validate(): FormErrors {
    val parsedValue = value.toValueOrNull()
    return FormErrors(
        name = if (name.isBlank()) "Name is required" else null,
        category = if (category.isBlank()) "Category is required" else null,
        value = when {
            value.isBlank() -> "Value is required"
            parsedValue == null -> "Enter a number, e.g. 25.50"
            parsedValue < 0 -> "Value can't be negative"
            else -> null
        }
    )
}

fun ItemFormState.toItem(
    id: Long = 0,
    dateAdded: Long = System.currentTimeMillis()
): CollectionItem = CollectionItem(
    id = id,
    name = name.trim(),
    category = category.trim(),
    value = value.toValueOrNull() ?: 0.0,
    condition = condition,
    photoPath = photoPath,
    notes = notes.trim(),
    dateAdded = dateAdded
)

fun CollectionItem.toFormState(): ItemFormState = ItemFormState(
    name = name,
    category = category,
    value = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString(),
    condition = condition,
    photoPath = photoPath,
    notes = notes
)

class AddEditItemViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val itemId: Long =
        savedStateHandle.get<Long>(Screen.AddEditItem.ARG_ITEM_ID) ?: Screen.AddEditItem.NEW_ITEM_ID

    val isNewItem: Boolean = itemId == Screen.AddEditItem.NEW_ITEM_ID

    var formState by mutableStateOf(ItemFormState())
        private set

    var showErrors by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(!isNewItem)
        private set

    var isSaving by mutableStateOf(false)
        private set

    private var initialFormState by mutableStateOf(ItemFormState())

    private var originalItem: CollectionItem? = null

    private var saved = false

    val errors: FormErrors
        get() = formState.validate()

    val hasUnsavedChanges: Boolean
        get() = formState != initialFormState

    init {
        if (!isNewItem) {
            viewModelScope.launch {
                val item = itemRepository.getItemStream(itemId).first()
                if (item != null) {
                    originalItem = item
                    initialFormState = item.toFormState()
                    formState = initialFormState
                }
                isLoading = false
            }
        }
    }
    fun updateForm(newState: ItemFormState) {
        formState = newState
    }
    fun onPhotoTaken(path: String) {
        val previous = formState.photoPath
        if (previous != null && previous != originalItem?.photoPath) {
            PhotoStorage.deletePhoto(previous)
        }
        formState = formState.copy(photoPath = path)
    }
    suspend fun saveItem(): Boolean {
        if (isSaving) return false
        if (formState.validate().hasErrors) {
            showErrors = true
            return false
        }

        isSaving = true
        try {
            val original = originalItem
            if (original == null) {
                itemRepository.insertItem(formState.toItem())
            } else {
                itemRepository.updateItem(
                    formState.toItem(id = original.id, dateAdded = original.dateAdded)
                )
                if (original.photoPath != null && original.photoPath != formState.photoPath) {
                    PhotoStorage.deletePhoto(original.photoPath)
                }
            }
            initialFormState = formState
            saved = true
            return true
        } finally {
            isSaving = false
        }
    }
    override fun onCleared() {
        if (!saved) {
            val newPhoto = formState.photoPath
            if (newPhoto != null && newPhoto != originalItem?.photoPath) {
                PhotoStorage.deletePhoto(newPhoto)
            }
        }
        super.onCleared()
    }
}