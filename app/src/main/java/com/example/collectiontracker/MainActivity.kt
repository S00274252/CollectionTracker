package com.example.collectiontracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.collectiontracker.sensors.rememberProximityCovered
import com.example.collectiontracker.ui.AppViewModelProvider
import com.example.collectiontracker.ui.MainViewModel
import com.example.collectiontracker.ui.navigation.AppNavHost
import com.example.collectiontracker.ui.theme.CollectionTrackerTheme
import com.example.collectiontracker.ui.util.LocalHideValues
import kotlinx.coroutines.delay

/** Values stay hidden this long after the sensor is uncovered, so they don't flash back instantly. */
private const val REVEAL_DELAY_MS = 3_000L

/** Single activity, every screen is a composable inside the NavHost */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()

            // proximity sensor, only listens if the user turned the feature on.
            val isCovered = rememberProximityCovered(enabled = settings.hideValuesWhenCovered)

            // Hide straight away when covered, reveal only after a short delay
            // LaunchedEffect restarts whenever isCovered changes, cancelling a pending reveal
            var hideValues by remember { mutableStateOf(false) }
            LaunchedEffect(isCovered) {
                if (isCovered) {
                    hideValues = true
                } else {
                    delay(REVEAL_DELAY_MS)
                    hideValues = false
                }
            }

            CollectionTrackerTheme(themeMode = settings.themeMode) {
                // Makes hide values available to every screen
                CompositionLocalProvider(LocalHideValues provides hideValues) {
                    // Theme background behind every screen
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        // In landscape keep content out of the camera cutout on the left/right edge
                        Box(
                            modifier = Modifier.windowInsetsPadding(
                                WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                            )
                        ) {
                            val navController = rememberNavController()
                            AppNavHost(navController = navController)
                        }
                    }
                }
            }
        }
    }
}