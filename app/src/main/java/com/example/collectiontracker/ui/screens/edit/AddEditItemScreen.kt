package com.example.collectiontracker.ui.screens.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.collectiontracker.data.local.ItemCondition
import com.example.collectiontracker.ui.AppViewModelProvider
import com.example.collectiontracker.ui.components.AppTopBar
import com.example.collectiontracker.ui.theme.CollectionTrackerTheme
import com.example.collectiontracker.ui.theme.spacing
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.collectiontracker.ui.components.ItemPhoto

private val CATEGORY_SUGGESTIONS = listOf("Trading cards", "Sneakers", "Vinyl", "Lego")

@Composable
fun AddEditItemScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onTakePhotoClick: () -> Unit,
    photoResult: String? = null,
    onPhotoResultConsumed: () -> Unit = {},
    viewModel: AddEditItemViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val scope = rememberCoroutineScope()

    LaunchedEffect(photoResult) {
        if (photoResult != null) {
            viewModel.onPhotoTaken(photoResult)
            onPhotoResultConsumed()
        }
    }

    AddEditItemContent(
        isNewItem = viewModel.isNewItem,
        formState = viewModel.formState,
        errors = if (viewModel.showErrors) viewModel.errors else FormErrors(),
        isLoading = viewModel.isLoading,
        isSaving = viewModel.isSaving,
        hasUnsavedChanges = viewModel.hasUnsavedChanges,
        onFormChange = viewModel::updateForm,
        onSaveClick = {
            scope.launch {
                if (viewModel.saveItem()) onSaved()
            }
        },
        onCancel = onBack,
        onTakePhotoClick = onTakePhotoClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditItemContent(
    isNewItem: Boolean,
    formState: ItemFormState,
    errors: FormErrors,
    isLoading: Boolean,
    isSaving: Boolean,
    hasUnsavedChanges: Boolean,
    onFormChange: (ItemFormState) -> Unit,
    onSaveClick: () -> Unit,
    onCancel: () -> Unit,
    onTakePhotoClick: () -> Unit
) {
    val spacing = MaterialTheme.spacing
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    val requestExit: () -> Unit = {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onCancel()
        }
    }
    BackHandler(enabled = hasUnsavedChanges) { showDiscardDialog = true }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isNewItem) "Add item" else "Edit item",
                onBack = requestExit
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                OutlinedTextField(
                    value = formState.name,
                    onValueChange = { onFormChange(formState.copy(name = it)) },
                    label = { Text("Name *") },
                    isError = errors.name != null,
                    supportingText = errors.name?.let { message -> { Text(message) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                    OutlinedTextField(
                        value = formState.category,
                        onValueChange = { onFormChange(formState.copy(category = it)) },
                        label = { Text("Category *") },
                        isError = errors.category != null,
                        supportingText = errors.category?.let { message -> { Text(message) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(spacing.small)
                    ) {
                        CATEGORY_SUGGESTIONS.forEach { suggestion ->
                            FilterChip(
                                selected = formState.category == suggestion,
                                onClick = { onFormChange(formState.copy(category = suggestion)) },
                                label = { Text(suggestion) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = formState.value,
                    onValueChange = { onFormChange(formState.copy(value = it)) },
                    label = { Text("Value *") },
                    prefix = { Text("€ ") },
                    isError = errors.value != null,
                    supportingText = errors.value?.let { message -> { Text(message) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                    Text("Condition", style = MaterialTheme.typography.titleSmall)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val conditions = ItemCondition.entries
                        conditions.forEachIndexed { index, condition ->
                            SegmentedButton(
                                selected = formState.condition == condition,
                                onClick = { onFormChange(formState.copy(condition = condition)) },
                                shape = SegmentedButtonDefaults.itemShape(index, conditions.size)
                            ) { Text(condition.label) }
                        }
                    }
                }

                OutlinedTextField(
                    value = formState.notes,
                    onValueChange = { onFormChange(formState.copy(notes = it)) },
                    label = { Text("Notes (optional)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (formState.photoPath != null) {
                    ItemPhoto(
                        photoPath = formState.photoPath,
                        contentDescription = "Item photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(MaterialTheme.shapes.large)
                    )
                }

                OutlinedButton(onClick = onTakePhotoClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(spacing.small))
                    Text(if (formState.photoPath == null) "Add photo" else "Retake photo")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.small)
                ) {
                    OutlinedButton(onClick = requestExit, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = onSaveClick,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isNewItem) "Add item" else "Save changes")
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard changes?") },
            text = { Text("Your unsaved changes will be lost.") },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardDialog = false
                    onCancel()
                }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Keep editing") }
            }
        )
    }
}

@Preview(name = "Add item with errors", showBackground = true)
@Composable
private fun AddEditPreview() {
    CollectionTrackerTheme {
        AddEditItemContent(
            isNewItem = true,
            formState = ItemFormState(value = "abc"),
            errors = ItemFormState(value = "abc").validate(),
            isLoading = false, isSaving = false, hasUnsavedChanges = false,
            onFormChange = {}, onSaveClick = {}, onCancel = {}, onTakePhotoClick = {}
        )
    }
}