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
                    val navController = rememberNavController()
                    AppNavHost(navController = navController)
                }
            }
        }
    }
}