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
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.collectiontracker.ui.util.formatDateTime
import com.example.collectiontracker.work.SummaryNotification

/** Connects SettingsViewModel to the UI */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nextSummaryTime by viewModel.nextSummaryTime.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // device doesn't gain or lose sensors while running it checked once
    val hasProximity = remember { context.hasProximitySensor() }

    // Re-checked every time the screen resume
    var canPostNotifications by remember { mutableStateOf(SummaryNotification.canPost(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canPostNotifications = SummaryNotification.canPost(context)
    }

    // Permission dialog. Only enable the feature if granted.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        canPostNotifications = granted
        if (granted) viewModel.setWeeklySummaryEnabled(true)
    }

    SettingsContent(
        settings = settings,
        hasProximitySensor = hasProximity,
        onThemeModeChange = viewModel::setThemeMode,
        onHideValuesChange = viewModel::setHideValuesWhenCovered,
        onBack = onBack,
        nextSummaryTime = nextSummaryTime,
        notificationsBlocked = !canPostNotifications,
        onWeeklySummaryChange = { enabled ->
            // Turning on without permission: ask first
            if (enabled && !canPostNotifications) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.setWeeklySummaryEnabled(enabled)
            }
        },
        onSendSummaryNow = viewModel::sendSummaryNow,
        onOpenAppSettings = {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
            )
        }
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
    onBack: () -> Unit,
    nextSummaryTime: Long? = null,
    notificationsBlocked: Boolean = false,
    onWeeklySummaryChange: (Boolean) -> Unit = {},
    onSendSummaryNow: () -> Unit = {},
    onOpenAppSettings: () -> Unit = {}
) {
    val spacing = MaterialTheme.spacing
    val valuesHiddenNow = LocalHideValues.current

    Scaffold(
        topBar = { AppTopBar(title = "Settings", onBack = onBack) }
    ) { innerPadding ->
        // Box only centres the settings on wide screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            // Column puts every setting under the previous one
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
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

                HorizontalDivider(modifier = Modifier.padding(vertical = spacing.medium))

                // Notifications
                SectionHeader("Notifications")
                ListItem(
                    leadingContent = { Icon(Icons.Outlined.NotificationsActive, contentDescription = null) },
                    headlineContent = { Text("Weekly summary") },
                    supportingContent = { Text("Every Sunday at 18:00: how many items you have and their total value.") },
                    trailingContent = {
                        Switch(
                            checked = settings.weeklySummaryEnabled,
                            onCheckedChange = onWeeklySummaryChange
                        )
                    }
                )

                if (settings.weeklySummaryEnabled) {
                    ListItem(
                        leadingContent = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
                        headlineContent = { Text("Next summary") },
                        supportingContent = {
                            Text(nextSummaryTime?.let { formatDateTime(it) } ?: "Scheduling…")
                        }
                    )
                }

                if (notificationsBlocked) {
                    ListItem(
                        leadingContent = {
                            Icon(
                                Icons.Outlined.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        headlineContent = { Text("Notifications are blocked") },
                        supportingContent = { Text("Allow notifications for Collection Tracker in system settings.") },
                        trailingContent = {
                            TextButton(onClick = onOpenAppSettings) { Text("Open") }
                        }
                    )
                }

                OutlinedButton(
                    onClick = onSendSummaryNow,
                    enabled = !notificationsBlocked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.medium)
                ) {
                    Text("Send summary now")
                }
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