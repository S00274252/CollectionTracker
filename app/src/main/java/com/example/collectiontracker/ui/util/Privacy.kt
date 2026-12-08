package com.example.collectiontracker.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

/** What every hidden price looks like. */
const val HIDDEN_VALUE = "€ •••"

/** True while privacy mode is active */
val LocalHideValues = compositionLocalOf { false }

/** Returns "€ •••" while privacy mode is active. */
@Composable
fun displayValue(value: Double): String =
    if (LocalHideValues.current) HIDDEN_VALUE else formatValue(value)