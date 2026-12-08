package com.example.collectiontracker.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.collectiontracker.data.UserSettings
import com.example.collectiontracker.sensors.hasProximitySensor
import com.example.collectiontracker.ui.AppViewModelProvider
import com.example.collectiontracker.ui.components.AppTopBar
import com.example.collectiontracker.ui.theme.CollectionTrackerTheme
import com.example.collectiontracker.ui.theme.ThemeMode
import com.example.collectiontracker.ui.theme.spacing
import com.example.collectiontracker.ui.util.LocalHideValues

/** Connects SettingsViewModel to the UI */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // device doesn't gain or lose sensors while running it checked once
    val hasProximity = remember { context.hasProximitySensor() }

    SettingsContent(
        settings = settings,
        hasProximitySensor = hasProximity,
        onThemeModeChange = viewModel::setThemeMode,
        onHideValuesChange = viewModel::setHideValuesWhenCovered,
        onBack = onBack
    )
}

/** Settings UI */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    settings: UserSettings,
    hasProximitySensor: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onHideValuesChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val spacing = MaterialTheme.spacing
    val valuesHiddenNow = LocalHideValues.current

    Scaffold(
        topBar = { AppTopBar(title = "Settings", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = spacing.medium)
        ) {
            // Appearance
            SectionHeader("Appearance")
            Column(modifier = Modifier.padding(horizontal = spacing.medium)) {
                Text("Theme", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(spacing.small))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = ThemeMode.entries
                    modes.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = mode == settings.themeMode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index, modes.size)
                        ) { Text(mode.label) }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = spacing.medium))

            // Privacy
            SectionHeader("Privacy")
            ListItem(
                leadingContent = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null) },
                headlineContent = { Text("Hide values when covered") },
                supportingContent = {
                    Text(
                        if (hasProximitySensor) {
                            "Cover the top of the phone or place it face-down to hide all prices."
                        } else {
                            "Not available: this device has no proximity sensor."
                        }
                    )
                },
                trailingContent = {
                    Switch(
                        checked = settings.hideValuesWhenCovered && hasProximitySensor,
                        onCheckedChange = onHideValuesChange,
                        enabled = hasProximitySensor
                    )
                }
            )

            // shows the sensor working
            if (hasProximitySensor && settings.hideValuesWhenCovered) {
                ListItem(
                    leadingContent = {
                        Icon(
                            if (valuesHiddenNow) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = null
                        )
                    },
                    headlineContent = { Text("Values right now") },
                    supportingContent = { Text(if (valuesHiddenNow) "Hidden" else "Visible") }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            horizontal = MaterialTheme.spacing.medium,
            vertical = MaterialTheme.spacing.small
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    CollectionTrackerTheme {
        SettingsContent(
            settings = UserSettings(),
            hasProximitySensor = true,
            onThemeModeChange = {}, onHideValuesChange = {}, onBack = {}
        )
    }
}