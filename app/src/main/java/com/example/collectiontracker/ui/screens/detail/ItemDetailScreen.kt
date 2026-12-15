package com.example.collectiontracker.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.data.local.DemoData
import com.example.collectiontracker.ui.AppViewModelProvider
import com.example.collectiontracker.ui.components.AppTopBar
import com.example.collectiontracker.ui.components.ConditionBadge
import com.example.collectiontracker.ui.theme.CollectionTrackerTheme
import com.example.collectiontracker.ui.theme.spacing
import com.example.collectiontracker.ui.util.formatDate
import com.example.collectiontracker.ui.components.ItemPhoto
import com.example.collectiontracker.ui.util.displayValue
import com.example.collectiontracker.ui.util.isWideLayout
import kotlinx.coroutines.launch

/** Stateful - connects the ViewModel to the UI */
@Composable
fun ItemDetailScreen(
    onBack: () -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: ItemDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Coroutine scope tied to this screen, for the suspend deleteItem()
    val scope = rememberCoroutineScope()

    ItemDetailContent(
        uiState = uiState,
        onBack = onBack,
        onEditClick = onEditClick,
        onDeleteConfirmed = {
            scope.launch {
                viewModel.deleteItem()   // wait for the database
                onDeleted()              // then leave the screen
            }
        }
    )
}

/** Stateless - draws the given state */
@Composable
fun ItemDetailContent(
    uiState: ItemDetailUiState,
    onBack: () -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteConfirmed: () -> Unit
) {
    // rememberSaveable keeps the dialog open through rotation
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Item details",
                onBack = onBack,
                actions = {
                    // Edit/Delete only when an item is loaded
                    if (uiState is ItemDetailUiState.Success) {
                        IconButton(onClick = { onEditClick(uiState.item.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit item")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete item")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // All 3 states handled
            when (uiState) {
                is ItemDetailUiState.Loading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is ItemDetailUiState.NotFound ->
                    Text(
                        "This item no longer exists.",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                is ItemDetailUiState.Success -> ItemDetails(item = uiState.item)
            }
        }
    }
    // Confirmation before a destructive action
    if (showDeleteDialog && uiState is ItemDetailUiState.Success) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            title = { Text("Delete item?") },
            text = { Text("\"${uiState.item.name}\" will be permanently removed from your collection.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirmed()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
/** In Portrait photo on top
 * In Landscape photo left, info right. */
@Composable
private fun ItemDetails(item: CollectionItem) {
    val spacing = MaterialTheme.spacing

    if (isWideLayout()) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            ItemPhoto(
                photoPath = item.photoPath,
                contentDescription = "Photo of ${item.name}",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(MaterialTheme.shapes.large)
            )
            // The info side scrolls on its own, the photo stays visible
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.small)
            ) {
                ItemInfo(item)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.small)
        ) {
            ItemPhoto(
                photoPath = item.photoPath,
                contentDescription = "Photo of ${item.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(MaterialTheme.shapes.large)
            )
            ItemInfo(item)
        }
    }
}

/** Name, category, condition, value, date and notes - shared by both layouts. */
@Composable
private fun ItemInfo(item: CollectionItem) {
    val spacing = MaterialTheme.spacing

    Text(item.name, style = MaterialTheme.typography.headlineSmall)

    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            item.category,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ConditionBadge(condition = item.condition)
    }

    Text(
        displayValue(item.value),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.secondary
    )

    Text(
        "Added ${formatDate(item.dateAdded)}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (item.notes.isNotBlank()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(spacing.medium)) {
                Text("Notes", style = MaterialTheme.typography.titleSmall)
                Text(item.notes, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ItemDetailPreview() {
    CollectionTrackerTheme {
        ItemDetailContent(
            uiState = ItemDetailUiState.Success(DemoData.items.first().copy(id = 1)),
            onBack = {}, onEditClick = {}, onDeleteConfirmed = {}
        )
    }
}

@Preview(name = "Detail – landscape", widthDp = 840, heightDp = 400, showBackground = true)
@Composable
private fun ItemDetailLandscapePreview() {
    CollectionTrackerTheme {
        ItemDetailContent(
            uiState = ItemDetailUiState.Success(DemoData.items.first().copy(id = 1)),
            onBack = {}, onEditClick = {}, onDeleteConfirmed = {}
        )
    }
}