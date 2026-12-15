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

/** What the user is typing. value is a String until it's saved */
data class ItemFormState(
    val name: String = "",
    val category: String = "",
    val value: String = "",
    val condition: ItemCondition = ItemCondition.GOOD,
    val photoPath: String? = null,
    val notes: String = ""
)

/** One message per field, null = valid */
data class FormErrors(
    val name: String? = null,
    val category: String? = null,
    val value: String? = null
) {
    val hasErrors: Boolean
        get() = name != null || category != null || value != null
}

/** Parses the value, accepts 25.50 and 25,50 (European style) */
fun String.toValueOrNull(): Double? = trim().replace(',', '.').toDoubleOrNull()

/** Checks every field. Pure function, easy to unit test */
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

/** Form -> database entity. id and dateAdded are kept when editing */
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

/** Database entity -> form. Shows 350 instead of 350.0 */
fun CollectionItem.toFormState(): ItemFormState = ItemFormState(
    name = name,
    category = category,
    value = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString(),
    condition = condition,
    photoPath = photoPath,
    notes = notes
)

/** ViewModel for Add/Edit (CREATE + UPDATE). Form uses mutableStateOf so typing is never delayed */
class AddEditItemViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val itemId: Long =
        savedStateHandle.get<Long>(Screen.AddEditItem.ARG_ITEM_ID) ?: Screen.AddEditItem.NEW_ITEM_ID

    val isNewItem: Boolean = itemId == Screen.AddEditItem.NEW_ITEM_ID

    // private set - the screen can read it but only the ViewModel can change it
    var formState by mutableStateOf(ItemFormState())
        private set

    // Errors hidden until the first Save attempt
    var showErrors by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(!isNewItem)
        private set

    var isSaving by mutableStateOf(false)
        private set

    // The form as it was when opened, used to detect unsaved changes
    private var initialFormState by mutableStateOf(ItemFormState())

    // Original item when editing, keeps its id and dateAdded
    private var originalItem: CollectionItem? = null

    // True once saved, so onCleared doesn't delete the new photo
    private var saved = false

    val errors: FormErrors
        get() = formState.validate()

    // data class == compares every field
    val hasUnsavedChanges: Boolean
        get() = formState != initialFormState

    init {
        // Edit mode - load the item once and fill the form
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
    /** Event - any field changed */
    fun updateForm(newState: ItemFormState) {
        formState = newState
    }
    /** New photo from the camera. Deletes a replaced unsaved photo, the original is kept until Save */
    fun onPhotoTaken(path: String) {
        val previous = formState.photoPath
        if (previous != null && previous != originalItem?.photoPath) {
            PhotoStorage.deletePhoto(previous)
        }
        formState = formState.copy(photoPath = path)
    }
    /** Event - Save pressed. true = saved, false = invalid */
    suspend fun saveItem(): Boolean {
        if (isSaving) return false   // ignore double taps
        if (formState.validate().hasErrors) {
            showErrors = true
            return false
        }

        isSaving = true
        try {
            val original = originalItem
            if (original == null) {
                itemRepository.insertItem(formState.toItem())   // CREATE
            } else {
                // UPDATE
                itemRepository.updateItem(
                    formState.toItem(id = original.id, dateAdded = original.dateAdded)
                )
                // Photo was replaced, old file no longer used
                if (original.photoPath != null && original.photoPath != formState.photoPath) {
                    PhotoStorage.deletePhoto(original.photoPath)
                }
            }
            initialFormState = formState
            saved = true
            return true
        } finally {
            // Runs even if the database throws, so Save never stays disabled
            isSaving = false
        }
    }
    /** Screen left without saving - delete the new photo so no orphan file is left */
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