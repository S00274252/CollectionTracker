package com.example.collectiontracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** App-wide corner shapes, picked up by Material 3 components */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),   // item cards
    large = RoundedCornerShape(16.dp),   // photos
    extraLarge = RoundedCornerShape(28.dp)   // dialogs and bottom sheets
)