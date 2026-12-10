package com.example.collectiontracker.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/**  At or above this width covers phones in landscape and tablets */
private const val WIDE_LAYOUT_MIN_WIDTH_DP = 600

/** True when the screen is wide enough for a two-pane layout */
@Composable
fun isWideLayout(): Boolean =
    LocalConfiguration.current.screenWidthDp >= WIDE_LAYOUT_MIN_WIDTH_DP