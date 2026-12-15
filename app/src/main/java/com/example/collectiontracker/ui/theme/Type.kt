package com.example.collectiontracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Start from Material 3 defaults so every text style exists
private val defaultTypography = Typography()

/** App typography, only the styles used for emphasis are changed */
val Typography = Typography(
    // Screen titles
    titleLarge = defaultTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    // Item names on cards
    titleMedium = defaultTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    // Main readable text
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    // Big value numbers
    headlineMedium = defaultTypography.headlineMedium.copy(fontWeight = FontWeight.Bold)
)