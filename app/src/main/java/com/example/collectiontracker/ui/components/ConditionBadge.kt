package com.example.collectiontracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.collectiontracker.ui.theme.spacing
import com.example.collectiontracker.data.local.ItemCondition
import com.example.collectiontracker.ui.theme.conditionColors

/** Small pill-shaped label */
@Composable
fun ConditionBadge(text: String, background: Color, textColor: Color) {
    Text(
        text = text,
        color = textColor,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier
            .background(background, RoundedCornerShape(50))
            .padding(
                horizontal = MaterialTheme.spacing.small,
                vertical = MaterialTheme.spacing.extraSmall
            )
    )
}

/** Badge for an item's condition. Has a text label so colour is never the only signal */
@Composable
fun ConditionBadge(condition: ItemCondition) {
    val colors = MaterialTheme.conditionColors
    // when must cover every enum value
    val background = when (condition) {
        ItemCondition.MINT -> colors.mint
        ItemCondition.GOOD -> colors.good
        ItemCondition.FAIR -> colors.fair
        ItemCondition.POOR -> colors.poor
    }
    ConditionBadge(text = condition.label, background = background, textColor = colors.onBadge)
}
