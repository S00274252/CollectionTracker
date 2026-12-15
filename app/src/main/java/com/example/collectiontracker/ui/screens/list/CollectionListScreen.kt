package com.example.collectiontracker.ui.screens.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.collectiontracker.ui.util.isWideLayout
import com.example.collectiontracker.data.local.CollectionItem
import com.example.collectiontracker.data.local.DemoData
import com.example.collectiontracker.ui.AppViewModelProvider
import com.example.collectiontracker.ui.components.AppTopBar
import com.example.collectiontracker.ui.components.ConditionBadge
import com.example.collectiontracker.ui.components.ItemPhoto
import com.example.collectiontracker.ui.theme.CollectionTrackerTheme
import com.example.collectiontracker.ui.theme.ThemeMode
import com.example.collectiontracker.ui.theme.spacing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.collectiontracker.sensors.ShakeEffect
import com.example.collectiontracker.ui.util.displayValue
import androidx.compose.material.icons.outlined.Lock
import com.example.collectiontracker.ui.util.LocalHideValues

/** Stateful - gets the ViewModel and turns its StateFlows into Compose state */
@Composable
fun CollectionListScreen(
    onItemClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: CollectionListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val randomItem by viewModel.randomItem.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    // Accelerometer, only listens when there's something to pick
    ShakeEffect(enabled = uiState.totalCount > 0) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)  // a buzz confirms the shake
        viewModel.showRandomItem()
    }

    CollectionListContent(
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onItemClick = onItemClick,
        onAddClick = onAddClick,
        onSettingsClick = onSettingsClick,
        onLoadDemoItems = viewModel::addDemoItems,
        randomItem = randomItem,
        onShuffleClick = viewModel::showRandomItem,
        onDismissRandomItem = viewModel::dismissRandomItem
    )
}

/** Stateless - draws what it's given and reports events, easy to preview and test */
@Composable
fun CollectionListContent(
    uiState: CollectionListUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onItemClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLoadDemoItems: () -> Unit,
    randomItem: CollectionItem? = null,
    onShuffleClick: () -> Unit = {},
    onDismissRandomItem: () -> Unit = {}
) {
    val spacing = MaterialTheme.spacing
    val wide = isWideLayout()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "My Collection",
                actions = {
                    IconButton(onClick = onShuffleClick, enabled = uiState.totalCount > 0) {
                        Icon(Icons.Filled.Shuffle, contentDescription = "Show a random item")
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Filled.Add, contentDescription = "Add item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = spacing.medium)
        ) {
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SummaryCard(
                        count = uiState.totalCount,
                        totalValue = uiState.totalValue,
                        modifier = Modifier.weight(1f)
                    )
                    SearchField(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                SummaryCard(count = uiState.totalCount, totalValue = uiState.totalValue)
                Spacer(Modifier.height(spacing.small))
                SearchField(query = searchQuery, onQueryChange = onSearchQueryChange)
            }
            Spacer(Modifier.height(spacing.small))

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                uiState.totalCount == 0 -> EmptyCollection(onLoadDemoItems = onLoadDemoItems)
                uiState.items.isEmpty() -> NoSearchResults(query = searchQuery)
                // Grid in landscape, list in portrait
                wide -> ItemGrid(items = uiState.items, onItemClick = onItemClick)
                else -> ItemList(items = uiState.items, onItemClick = onItemClick)
            }
        }
    }

    // Random pick sheet, shown whenever randomItem isn't null
    randomItem?.let { item ->
        RandomItemSheet(
            item = item,
            onShuffleAgain = onShuffleClick,
            onViewItem = {
                onDismissRandomItem()
                onItemClick(item.id)
            },
            onDismiss = onDismissRandomItem
        )
    }
}

/** in portrait one column */
@Composable
private fun ItemList(items: List<CollectionItem>, onItemClick: (Long) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        contentPadding = PaddingValues(bottom = 88.dp)   // room for the FAB
    ) {
        items(items, key = { it.id }) { item ->
            ItemCard(item = item, onClick = { onItemClick(item.id) })
        }
    }
}

/** Shows 2 columns on a landscape phone and 3+ on a tablet automatically */
@Composable
private fun ItemGrid(items: List<CollectionItem>, onItemClick: (Long) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        items(items, key = { it.id }) { item ->
            ItemCard(item = item, onClick = { onItemClick(item.id) })
        }
    }
}
/** Top card - number of items and total value */
@Composable
private fun SummaryCard(count: Int, totalValue: Double,  modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Items", style = MaterialTheme.typography.labelMedium)
                Text("$count", style = MaterialTheme.typography.headlineMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Lock icon tells why the values are hidden
                    if (LocalHideValues.current) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = "Values hidden",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(MaterialTheme.spacing.extraSmall))
                    }
                    Text("Total value", style = MaterialTheme.typography.labelMedium)
                }
                Text(displayValue(totalValue), style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}
/** Search bar, filters by name or category */
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Search by name or category") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            // Clear button only when there is text
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true
    )
}
/** One row - thumbnail, name, category, condition and value */
@Composable
private fun ItemCard(item: CollectionItem, onClick: () -> Unit) {
    val spacing = MaterialTheme.spacing

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                ItemPhoto(
                    photoPath = item.photoPath,
                    contentDescription = null,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(MaterialTheme.shapes.small),
                    maxSizePx = 200
                )
            }

            Spacer(Modifier.width(spacing.medium))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    item.category,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(spacing.extraSmall))
                ConditionBadge(condition = item.condition)
            }

            Spacer(Modifier.width(spacing.small))

            Text(
                displayValue(item.value),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
/** Shown when the database has no items */
@Composable
private fun EmptyCollection(onLoadDemoItems: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.Inventory2,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text("Your collection is empty", style = MaterialTheme.typography.titleLarge)
        Text(
            "Tap + to add your first item, or load some demo items to try the app.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onLoadDemoItems) { Text("Load demo items") }
    }
}
/** Shown when items exist but none match the search */
@Composable
private fun NoSearchResults(query: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.large),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "No items match \"$query\"",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Bottom sheet with the randomly picked item */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RandomItemSheet(
    item: CollectionItem,
    onShuffleAgain: () -> Unit,
    onViewItem: () -> Unit,
    onDismiss: () -> Unit
) {
    val spacing = MaterialTheme.spacing
    val wide = isWideLayout()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        if (wide) {
            // In landscape photo left, info right, so it fits the short screen height
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.medium)
                    .padding(bottom = spacing.large),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                ItemPhoto(
                    photoPath = item.photoPath,
                    contentDescription = "Photo of ${item.name}",
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.large)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(spacing.small)
                ) {
                    RandomItemInfo(item, onShuffleAgain, onViewItem)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.medium)
                    .padding(bottom = spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ItemPhoto(
                    photoPath = item.photoPath,
                    contentDescription = "Photo of ${item.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.large)
                )
                RandomItemInfo(item, onShuffleAgain, onViewItem)
            }
        }
    }
}

/** Text and buttons of the sheet, shared by both layouts */
@Composable
private fun RandomItemInfo(
    item: CollectionItem,
    onShuffleAgain: () -> Unit,
    onViewItem: () -> Unit
) {
    val spacing = MaterialTheme.spacing

    Text(
        "Your random pick",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )
    Text(item.name, style = MaterialTheme.typography.headlineSmall)
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            item.category,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ConditionBadge(condition = item.condition)
    }
    Text(
        displayValue(item.value),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.secondary
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        OutlinedButton(onClick = onShuffleAgain, modifier = Modifier.weight(1f)) {
            Icon(Icons.Filled.Shuffle, contentDescription = null)
            Spacer(Modifier.width(spacing.small))
            Text("Shuffle again")
        }
        Button(onClick = onViewItem, modifier = Modifier.weight(1f)) {
            Text("View item")
        }
    }
}
// Previews

// Unique IDs - LazyColumn keys must be unique or the preview crashes
private val previewItems = DemoData.items.mapIndexed { index, item -> item.copy(id = index + 1L) }

@Preview(name = "List – light", showBackground = true)
@Composable
private fun CollectionListPreview() {
    CollectionTrackerTheme(themeMode = ThemeMode.LIGHT) {
        CollectionListContent(
            uiState = CollectionListUiState(
                items = previewItems,
                totalCount = previewItems.size,
                totalValue = previewItems.sumOf { it.value },
                isLoading = false
            ),
            searchQuery = "",
            onSearchQueryChange = {}, onItemClick = {}, onAddClick = {},
            onSettingsClick = {}, onLoadDemoItems = {}
        )
    }
}

@Preview(name = "List – dark", showBackground = true)
@Composable
private fun CollectionListDarkPreview() {
    CollectionTrackerTheme(themeMode = ThemeMode.DARK) {
        CollectionListContent(
            uiState = CollectionListUiState(
                items = previewItems,
                totalCount = previewItems.size,
                totalValue = previewItems.sumOf { it.value },
                isLoading = false
            ),
            searchQuery = "",
            onSearchQueryChange = {}, onItemClick = {}, onAddClick = {},
            onSettingsClick = {}, onLoadDemoItems = {}
        )
    }
}

@Preview(name = "List – empty", showBackground = true)
@Composable
private fun CollectionListEmptyPreview() {
    CollectionTrackerTheme {
        CollectionListContent(
            uiState = CollectionListUiState(isLoading = false),
            searchQuery = "",
            onSearchQueryChange = {}, onItemClick = {}, onAddClick = {},
            onSettingsClick = {}, onLoadDemoItems = {}
        )
    }
}

@Preview(name = "List – landscape", widthDp = 840, heightDp = 400, showBackground = true)
@Composable
private fun CollectionListLandscapePreview() {
    CollectionTrackerTheme(themeMode = ThemeMode.LIGHT) {
        CollectionListContent(
            uiState = CollectionListUiState(
                items = previewItems,
                totalCount = previewItems.size,
                totalValue = previewItems.sumOf { it.value },
                isLoading = false
            ),
            searchQuery = "",
            onSearchQueryChange = {}, onItemClick = {}, onAddClick = {},
            onSettingsClick = {}, onLoadDemoItems = {}
        )
    }
}